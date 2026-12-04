package ua.education.eventplatform.di

import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js
import org.koin.core.module.Module
import org.koin.dsl.module

@OptIn(ExperimentalWasmJsInterop::class)
actual val platformModule: Module = module {
    single<HttpClientEngine> {
        Js.create {
            configureRequest {
                credentials = "include".toJsString()
            }
        }
    }
    single { KSafe() }
}

actual val platformApiBaseUrl: String = "http://localhost:5000/"
