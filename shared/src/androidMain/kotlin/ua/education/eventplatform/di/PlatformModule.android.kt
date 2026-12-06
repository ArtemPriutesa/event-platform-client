package ua.education.eventplatform.di

import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import ua.education.eventplatform.data.local.database.EventPlatformDatabase
import ua.education.eventplatform.data.local.database.RoomSavedTicketRepository
import ua.education.eventplatform.data.local.database.getDatabaseBuilder
import ua.education.eventplatform.data.local.database.getRoomDatabase
import ua.education.eventplatform.domain.repository.SavedTicketRepository

actual val platformModule: Module = module {
    single<HttpClientEngine> { Android.create() }
    single { KSafe(androidContext()) }
    single<EventPlatformDatabase> { getRoomDatabase(getDatabaseBuilder(androidContext())) }
    single<SavedTicketRepository> { RoomSavedTicketRepository(get()) }
}

actual val platformApiBaseUrl: String = "http://192.168.31.236:5000/"
