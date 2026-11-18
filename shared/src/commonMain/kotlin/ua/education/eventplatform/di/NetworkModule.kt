package ua.education.eventplatform.di

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.auth.service.AuthService
import ua.education.eventplatform.data.auth.service.KtorAuthService
import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.data.auth.model.RefreshTokenRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.AuthTokens

val networkModule = module {
    single<HttpClient> {
        val secureKeyStorage: SecureKeyStorage = get()
        val engine: HttpClientEngine = get()

        HttpClient(engine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                    }
                )
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.INFO
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val tokens = secureKeyStorage.getAuthTokens()
                        tokens?.let {
                            BearerTokens(
                                accessToken = it.accessToken,
                                refreshToken = it.refreshToken.orEmpty()
                            )
                        }
                    }

                    refreshTokens {
                        val currentRefreshToken = oldTokens?.refreshToken ?: return@refreshTokens null

                        val refreshResult: Result<AuthResponseDto> = try {
                            val refreshClient = HttpClient(engine) {
                                install(ContentNegotiation) {
                                    json(Json { ignoreUnknownKeys = true })
                                }
                            }

                            val response = refreshClient.post("https://api.eventplatform.education.ua/api/v1/auth/refresh") {
                                setBody(RefreshTokenRequestDto(refreshToken = currentRefreshToken))
                                contentType(ContentType.Application.Json)
                            }

                            if (response.status.isSuccess()) {
                                Result.Success(response.body<AuthResponseDto>())
                            } else {
                                Result.Failure("Token refresh failed with status: ${response.status}")
                            }
                        } catch (e: Exception) {
                            Result.Failure(e.message ?: "Unknown network error during refresh")
                        }

                        var bearerTokens: BearerTokens? = null

                        refreshResult
                            .onSuccess { newTokens ->
                                secureKeyStorage.saveAuthTokens(
                                    AuthTokens(
                                        accessToken = newTokens.accessToken,
                                        refreshToken = newTokens.refreshToken
                                    )
                                )
                                bearerTokens = BearerTokens(
                                    accessToken = newTokens.accessToken,
                                    refreshToken = newTokens.refreshToken.orEmpty()
                                )
                            }
                            .onFailure {
                                secureKeyStorage.clearAuthTokens()
                            }

                        bearerTokens
                    }
                }
            }

            defaultRequest {
                url("https://api.eventplatform.education.ua/")
                contentType(ContentType.Application.Json)
            }
        }
    }

    singleOf(::KtorAuthService) bind AuthService::class
}
