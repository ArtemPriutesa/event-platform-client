package ua.education.eventplatform.data.local.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import ua.education.eventplatform.data.local.database.dao.EventTagDao
import ua.education.eventplatform.data.local.database.dao.EventVenueDao
import ua.education.eventplatform.data.local.database.dao.ReservationDao
import ua.education.eventplatform.data.local.database.entity.EventTagEntity
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity
import ua.education.eventplatform.data.local.database.entity.ReservationEntity

@Database(
    entities = [
        ReservationEntity::class,
        EventVenueEntity::class,
        EventTagEntity::class
    ],
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
@ConstructedBy(EventPlatformDatabaseConstructor::class)
abstract class EventPlatformDatabase : RoomDatabase() {
    abstract fun reservationDao(): ReservationDao
    abstract fun eventVenueDao(): EventVenueDao
    abstract fun eventTagDao(): EventTagDao
}

@Suppress("KotlinNoActualForExpect")
expect object EventPlatformDatabaseConstructor : RoomDatabaseConstructor<EventPlatformDatabase> {
    override fun initialize(): EventPlatformDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<EventPlatformDatabase>
): EventPlatformDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
