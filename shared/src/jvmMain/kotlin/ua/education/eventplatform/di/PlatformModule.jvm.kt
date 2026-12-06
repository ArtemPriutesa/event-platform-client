package ua.education.eventplatform.di

import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import org.koin.core.module.Module
import org.koin.dsl.module
import ua.education.eventplatform.data.local.database.EventPlatformDatabase
import ua.education.eventplatform.data.local.database.RoomSavedTicketRepository
import ua.education.eventplatform.data.local.database.getDatabaseBuilder
import ua.education.eventplatform.data.local.database.getRoomDatabase
import ua.education.eventplatform.domain.repository.SavedTicketRepository

actual val platformModule: Module = module {
    single<HttpClientEngine> { CIO.create() }
    single { KSafe() }
    single<EventPlatformDatabase> { getRoomDatabase(getDatabaseBuilder()) }
    single<SavedTicketRepository> { RoomSavedTicketRepository(get()) }
}

actual val platformApiBaseUrl: String = "http://localhost:5000/"
