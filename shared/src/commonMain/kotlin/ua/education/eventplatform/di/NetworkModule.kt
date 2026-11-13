package ua.education.eventplatform.di

import io.ktor.client.HttpClient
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
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.remote.datasource.AuthRemoteDataSource
import ua.education.eventplatform.data.remote.datasource.KtorAuthRemoteDataSource

val networkModule = module {
    single<HttpClient> {
        val engine: HttpClientEngine = get()
        val secureKeyStorage: SecureKeyStorage = get()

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
                }
            }

            defaultRequest {
                url("https://api.eventplatform.education.ua/")
                contentType(ContentType.Application.Json)
            }
        }
    }

    singleOf(::KtorAuthRemoteDataSource) bind AuthRemoteDataSource::class
}
