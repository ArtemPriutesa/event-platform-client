package ua.education.eventplatform

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ua.education.eventplatform.data.local.database.EventPlatformDatabase
import ua.education.eventplatform.data.local.database.getRoomDatabase
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class RoomMigrationTest {

    @Test
    fun migrate1To3_assignsDefaultSeatSectionAndRenamesTicketTier() = runBlocking {
        val tempDir = Files.createTempDirectory("room-mig-1-3").toFile()
        val dbFile = File(tempDir, "mig_1_3.db")

        try {
            seedVersion1Database(dbFile)

            val db = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath)
            )
            val rows = db.reservationDao().observeReservationsWithDetails().first()
            assertEquals(1, rows.size)
            val row = rows.first()
            assertEquals(101L, row.reservation.eventId)
            assertEquals("Symphony Night", row.reservation.title)
            assertEquals("Standard", row.reservation.ticketTier)
            assertEquals("General", row.reservation.seatSection)
            assertEquals("National Philharmonic", row.venue?.name)
            assertEquals(listOf("Classic", "Live"), row.tags.map { it.tagName })
            db.close()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun migrate2To3_preservesDataInRenamedTicketTierColumn() = runBlocking {
        val tempDir = Files.createTempDirectory("room-mig-2-3").toFile()
        val dbFile = File(tempDir, "mig_2_3.db")

        try {
            seedVersion2Database(dbFile)

            val db = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath)
            )
            val rows = db.reservationDao().observeReservationsWithDetails().first()
            assertEquals(1, rows.size)
            val row = rows.first()
            assertEquals(202L, row.reservation.eventId)
            assertEquals("VIP", row.reservation.ticketTier)
            assertEquals("Balcony A", row.reservation.seatSection)
            assertEquals("Opera House", row.venue?.name)
            db.close()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun seedVersion1Database(dbFile: File) {
        val conn = BundledSQLiteDriver().open(dbFile.absolutePath)
        try {
            conn.execSQL("PRAGMA foreign_keys = ON")
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `reservations` (" +
                    "`eventId` INTEGER NOT NULL, " +
                    "`eventPublicId` TEXT NOT NULL, " +
                    "`organizerId` INTEGER NOT NULL, " +
                    "`organizerName` TEXT NOT NULL, " +
                    "`categoryId` INTEGER NOT NULL, " +
                    "`categoryName` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT, " +
                    "`startsAt` TEXT NOT NULL, " +
                    "`endsAt` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`ticketCode` TEXT NOT NULL, " +
                    "`ticketTypeName` TEXT NOT NULL, " +
                    "`savedAtEpochMillis` INTEGER NOT NULL, " +
                    "`legacyReservationFlag` TEXT, " +
                    "PRIMARY KEY(`eventId`))"
            )
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `event_venues` (" +
                    "`eventId` INTEGER NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`address` TEXT NOT NULL, " +
                    "`city` TEXT NOT NULL, " +
                    "`capacity` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`eventId`), " +
                    "FOREIGN KEY(`eventId`) REFERENCES `reservations`(`eventId`) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `event_tags` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`eventId` INTEGER NOT NULL, " +
                    "`tagName` TEXT NOT NULL, " +
                    "FOREIGN KEY(`eventId`) REFERENCES `reservations`(`eventId`) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            conn.execSQL("CREATE INDEX IF NOT EXISTS `index_event_tags_eventId` ON `event_tags` (`eventId`)")
            conn.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
            conn.execSQL("INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, '1fcc49e0058ffcacac3a1afe3cb49dc7')")

            conn.execSQL(
                "INSERT INTO reservations " +
                    "(eventId, eventPublicId, organizerId, organizerName, categoryId, categoryName, title, description, startsAt, endsAt, status, ticketCode, ticketTypeName, savedAtEpochMillis, legacyReservationFlag) " +
                    "VALUES (101, 'pub-101', 7, 'Kyiv Live', 2, 'Concerts', 'Symphony Night', 'Orchestra concert', '2026-12-20T19:00:00+02:00', '2026-12-20T21:30:00+02:00', 'Published', 'TKT-101-PUB101', 'Standard', 1700000000000, NULL)"
            )
            conn.execSQL(
                "INSERT INTO event_venues (eventId, name, address, city, capacity) " +
                    "VALUES (101, 'National Philharmonic', 'Volodymyrskyi Descent, 2', 'Kyiv', 600)"
            )
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (101, 'Classic')")
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (101, 'Live')")
            conn.execSQL("PRAGMA user_version = 1")
        } finally {
            conn.close()
        }
    }

    private fun seedVersion2Database(dbFile: File) {
        val conn = BundledSQLiteDriver().open(dbFile.absolutePath)
        try {
            conn.execSQL("PRAGMA foreign_keys = ON")
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `reservations` (" +
                    "`eventId` INTEGER NOT NULL, " +
                    "`eventPublicId` TEXT NOT NULL, " +
                    "`organizerId` INTEGER NOT NULL, " +
                    "`organizerName` TEXT NOT NULL, " +
                    "`categoryId` INTEGER NOT NULL, " +
                    "`categoryName` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT, " +
                    "`startsAt` TEXT NOT NULL, " +
                    "`endsAt` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`ticketCode` TEXT NOT NULL, " +
                    "`ticketTypeName` TEXT NOT NULL, " +
                    "`savedAtEpochMillis` INTEGER NOT NULL, " +
                    "`legacyReservationFlag` TEXT, " +
                    "`seatSection` TEXT NOT NULL DEFAULT 'General', " +
                    "PRIMARY KEY(`eventId`))"
            )
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `event_venues` (" +
                    "`eventId` INTEGER NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`address` TEXT NOT NULL, " +
                    "`city` TEXT NOT NULL, " +
                    "`capacity` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`eventId`), " +
                    "FOREIGN KEY(`eventId`) REFERENCES `reservations`(`eventId`) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            conn.execSQL(
                "CREATE TABLE IF NOT EXISTS `event_tags` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`eventId` INTEGER NOT NULL, " +
                    "`tagName` TEXT NOT NULL, " +
                    "FOREIGN KEY(`eventId`) REFERENCES `reservations`(`eventId`) ON UPDATE NO ACTION ON DELETE CASCADE)"
            )
            conn.execSQL("CREATE INDEX IF NOT EXISTS `index_event_tags_eventId` ON `event_tags` (`eventId`)")
            conn.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
            conn.execSQL("INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, '0c9d45ff52abbde9c731adf549e39ea1')")

            conn.execSQL(
                "INSERT INTO reservations " +
                    "(eventId, eventPublicId, organizerId, organizerName, categoryId, categoryName, title, description, startsAt, endsAt, status, ticketCode, ticketTypeName, savedAtEpochMillis, legacyReservationFlag, seatSection) " +
                    "VALUES (202, 'pub-202', 9, 'Opera Guild', 3, 'Theatre', 'Gala Night', 'Opera gala', '2026-12-25T18:00:00+02:00', '2026-12-25T20:30:00+02:00', 'Published', 'TKT-202-PUB202', 'VIP', 1700000001000, NULL, 'Balcony A')"
            )
            conn.execSQL(
                "INSERT INTO event_venues (eventId, name, address, city, capacity) " +
                    "VALUES (202, 'Opera House', 'Volodymyrska St, 50', 'Kyiv', 1200)"
            )
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (202, 'Opera')")
            conn.execSQL("PRAGMA user_version = 2")
        } finally {
            conn.close()
        }
    }
}
