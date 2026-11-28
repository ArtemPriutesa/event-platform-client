package ua.education.eventplatform.di

import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HttpClientEngine> { CIO.create() }
    single { KSafe() }
}

actual val platformApiBaseUrl: String = "http://localhost:5000/"
