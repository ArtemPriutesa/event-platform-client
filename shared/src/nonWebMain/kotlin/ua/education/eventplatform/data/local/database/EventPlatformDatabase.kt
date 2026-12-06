package ua.education.eventplatform.data.local.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RenameColumn
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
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
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class)
    ]
)
@ConstructedBy(EventPlatformDatabaseConstructor::class)
abstract class EventPlatformDatabase : RoomDatabase() {
    abstract fun reservationDao(): ReservationDao
    abstract fun eventVenueDao(): EventVenueDao
    abstract fun eventTagDao(): EventTagDao
}

@RenameColumn(
    tableName = "reservations",
    fromColumnName = "ticketTypeName",
    toColumnName = "ticketTier"
)
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `event_venues_new` (
                `eventId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `street` TEXT NOT NULL,
                `building` TEXT NOT NULL,
                `city` TEXT NOT NULL,
                `country` TEXT NOT NULL,
                `capacity` INTEGER NOT NULL,
                `capacityTier` TEXT NOT NULL,
                PRIMARY KEY(`eventId`),
                FOREIGN KEY(`eventId`) REFERENCES `reservations`(`eventId`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `event_venues_new` (
                `eventId`, `name`, `street`, `building`, `city`, `country`, `capacity`, `capacityTier`
            )
            SELECT
                `eventId`,
                `name`,
                CASE
                    WHEN INSTR(`address`, ',') > 0 THEN TRIM(SUBSTR(`address`, 1, INSTR(`address`, ',') - 1))
                    ELSE TRIM(`address`)
                END,
                CASE
                    WHEN INSTR(`address`, ',') > 0 THEN TRIM(SUBSTR(`address`, INSTR(`address`, ',') + 1))
                    ELSE ''
                END,
                `city`,
                'Ukraine',
                `capacity`,
                CASE
                    WHEN `capacity` >= 500 THEN 'Large'
                    WHEN `capacity` >= 150 THEN 'Medium'
                    ELSE 'Small'
                END
            FROM `event_venues`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `event_venues`")
        connection.execSQL("ALTER TABLE `event_venues_new` RENAME TO `event_venues`")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_event_venues_city` ON `event_venues` (`city`)"
        )
    }
}

@Suppress("KotlinNoActualForExpect")
expect object EventPlatformDatabaseConstructor : RoomDatabaseConstructor<EventPlatformDatabase> {
    override fun initialize(): EventPlatformDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<EventPlatformDatabase>
): EventPlatformDatabase {
    return builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
