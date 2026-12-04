package ua.education.eventplatform.data.utils

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

private val errorJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

@PublishedApi
internal fun formatApiError(statusCode: Int, errorBody: String): String {
    val parsed = runCatching {
        val obj = errorJson.parseToJsonElement(errorBody).jsonObject
        val detail = (obj["detail"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
        val title = (obj["title"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
        val errorsObj = obj["errors"] as? JsonObject
        val validationMessages = errorsObj?.values
            ?.flatMap { element ->
                when (element) {
                    is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    is JsonPrimitive -> listOfNotNull(element.contentOrNull)
                    else -> emptyList()
                }
            }
            ?.filter { it.isNotBlank() }
            .orEmpty()

        when {
            validationMessages.isNotEmpty() -> validationMessages.joinToString("\n")
            detail != null -> detail
            title != null -> title
            else -> null
        }
    }.getOrNull()

    return parsed ?: if (errorBody.isNotBlank()) "Error $statusCode: $errorBody" else "Error $statusCode"
}

sealed class Result<out T>  {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure(val errorMessage: String) : Result<Nothing>()
}

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) {
        action(data)
    }
    return this
}

inline fun <T> Result<T>.onFailure(action: (String) -> Unit): Result<T> {
    if (this is Result.Failure) {
        action(errorMessage)
    }
    return this
}

inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> {
    return when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Failure -> Result.Failure(errorMessage)
    }
}
suspend inline fun <reified T> HttpResponse.handleResponse(): Result<T> {
    return when (status.value) {
        in 200..299 -> {
            try {
                val result = if (T::class == Unit::class) Unit as T else body<T>()
                Result.Success(result)
            } catch (e: SerializationException) {
                Result.Failure("Serialization error: ${e.message}")
            }
        }
        else -> {
            val errorBody = bodyAsText()
            Result.Failure(formatApiError(status.value, errorBody))
        }
    }
}

suspend inline fun <reified T> HttpClient.safeRequest(
    crossinline block: suspend HttpClient.() -> HttpResponse
): Result<T> {
    return try {
        val response = block()
        response.handleResponse<T>()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Failure("Network error: ${e.message}")
    }
}
