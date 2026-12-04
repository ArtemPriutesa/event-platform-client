package ua.education.eventplatform.di

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import ua.education.eventplatform.data.auth.UserSessionManager
import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.AuthTokens

private val publicAuthPaths = setOf(
    "/auth/login",
    "/auth/register",
    "/auth/refresh-token",
    "/auth/verify-email",
    "/auth/resend-verification",
    "/auth/forgot-password",
    "/auth/reset-password"
)

val networkModule = module {
    single { AcceptAllCookiesStorage() }

    single<HttpClient> {
        val secureKeyStorage: SecureKeyStorage = get()
        val userSessionManager: UserSessionManager = get()
        val engine: HttpClientEngine = get()
        val cookiesStorage: AcceptAllCookiesStorage = get()

        HttpClient(engine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        isLenient = true
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    }
                )
            }

            install(HttpCookies) {
                storage = cookiesStorage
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
                    sendWithoutRequest { request ->
                        request.url.encodedPath !in publicAuthPaths
                    }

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
                        if (oldTokens == null) return@refreshTokens null
                        if (response.request.url.encodedPath in publicAuthPaths) return@refreshTokens null

                        val refreshResult: Result<AuthResponseDto> = try {
                            val refreshResponse = client.post("auth/refresh-token") {
                                markAsRefreshTokenRequest()
                            }

                            if (refreshResponse.status.isSuccess()) {
                                Result.Success(refreshResponse.body<AuthResponseDto>())
                            } else {
                                Result.Failure("Token refresh failed with status: ${refreshResponse.status}")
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
                                userSessionManager.updateFromAccessToken(newTokens.accessToken)
                                bearerTokens = BearerTokens(
                                    accessToken = newTokens.accessToken,
                                    refreshToken = newTokens.refreshToken.orEmpty()
                                )
                            }
                            .onFailure {
                                secureKeyStorage.clearAuthTokens()
                                userSessionManager.clear()
                            }

                        bearerTokens
                    }
                }
            }

            defaultRequest {
                url(platformApiBaseUrl)
                contentType(ContentType.Application.Json)
            }
        }
    }
}
