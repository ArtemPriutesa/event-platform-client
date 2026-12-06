package ua.education.eventplatform

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ua.education.eventplatform.data.local.database.EventPlatformDatabase
import ua.education.eventplatform.data.local.database.RoomSavedTicketRepository
import ua.education.eventplatform.data.local.database.getRoomDatabase
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class RoomMigrationTest {

    @Test
    fun migrate3To4_transformsVenueDataPreservesIdsAndRelations() = runBlocking {
        val tempDir = Files.createTempDirectory("room-mig-3-4").toFile()
        val dbFile = File(tempDir, "mig_3_4.db")

        try {
            seedVersion3Database(dbFile)

            val db = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath)
            )
            val rows = db.reservationDao().observeReservationsWithDetails().first()
            assertEquals(2, rows.size)

            val largeRow = rows.first { it.reservation.eventId == 301L }
            assertEquals("Rock Festival", largeRow.reservation.title)
            assertEquals("VIP", largeRow.reservation.ticketTier)
            assertEquals("Front Row", largeRow.reservation.seatSection)
            assertNotNull(largeRow.venue)
            assertEquals(301L, largeRow.venue.eventId)
            assertEquals("Khreshchatyk St", largeRow.venue.street)
            assertEquals("22", largeRow.venue.building)
            assertEquals("Kyiv", largeRow.venue.city)
            assertEquals("Ukraine", largeRow.venue.country)
            assertEquals(800, largeRow.venue.capacity)
            assertEquals("Large", largeRow.venue.capacityTier)
            assertEquals(listOf("Rock", "Outdoor"), largeRow.tags.map { it.tagName })

            val smallRow = rows.first { it.reservation.eventId == 302L }
            assertEquals(302L, smallRow.reservation.eventId)
            assertNotNull(smallRow.venue)
            assertEquals(302L, smallRow.venue.eventId)
            assertEquals("Central Plaza", smallRow.venue.street)
            assertEquals("", smallRow.venue.building)
            assertEquals("Lviv", smallRow.venue.city)
            assertEquals("Ukraine", smallRow.venue.country)
            assertEquals(90, smallRow.venue.capacity)
            assertEquals("Small", smallRow.venue.capacityTier)
            assertEquals(listOf("Meetup"), smallRow.tags.map { it.tagName })

            db.close()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun migrate2To4_preservesRenamedTicketTierAndTransformsVenue() = runBlocking {
        val tempDir = Files.createTempDirectory("room-mig-2-4").toFile()
        val dbFile = File(tempDir, "mig_2_4.db")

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
            assertEquals("Volodymyrska St", row.venue?.street)
            assertEquals("50", row.venue?.building)
            assertEquals("Ukraine", row.venue?.country)
            assertEquals("Large", row.venue?.capacityTier)
            assertEquals(listOf("Opera"), row.tags.map { it.tagName })
            db.close()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun migrate1To4_endToEndPreservesAllVersion1Data() = runBlocking {
        val tempDir = Files.createTempDirectory("room-mig-1-4").toFile()
        val dbFile = File(tempDir, "mig_1_4.db")

        try {
            seedVersion1Database(dbFile)

            val db = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath)
            )
            val repository = RoomSavedTicketRepository(db)

            // Verify raw 1:1 and 1:N @Transaction queries on migrated DB
            val withVenue = db.reservationDao().observeReservationsWithVenue().first()
            assertEquals(1, withVenue.size)
            val venue = assertNotNull(withVenue.first().venue)
            assertEquals(101L, venue.eventId)
            assertEquals("National Philharmonic", venue.name)
            assertEquals("Volodymyrskyi Descent", venue.street)
            assertEquals("2", venue.building)
            assertEquals("Kyiv", venue.city)
            assertEquals("Ukraine", venue.country)
            assertEquals(600, venue.capacity)
            assertEquals("Large", venue.capacityTier)

            val withTags = db.reservationDao().observeReservationsWithTags().first()
            assertEquals(1, withTags.size)
            assertEquals(listOf("Classic", "Live"), withTags.first().tags.map { it.tagName })

            // Verify domain repository output as consumed by the v4 app
            val tickets = repository.observeSavedTickets().first()
            assertEquals(1, tickets.size)
            val ticket = tickets.first()
            assertEquals(101L, ticket.eventId)
            assertEquals("Symphony Night", ticket.title)
            assertEquals("Standard", ticket.ticketTypeName)
            assertEquals("General", ticket.seatSection)
            assertEquals("Volodymyrskyi Descent, 2", ticket.venue?.address)
            assertEquals("Ukraine", ticket.venue?.country)
            assertEquals("Large", ticket.venue?.capacityTier)
            assertEquals(listOf("Classic", "Live"), ticket.tags)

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

    private fun seedVersion3Database(dbFile: File) {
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
                    "`ticketTier` TEXT NOT NULL, " +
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
            conn.execSQL("INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, 'c952b69821c758ec1ef8d3335eb1022b')")

            conn.execSQL(
                "INSERT INTO reservations " +
                    "(eventId, eventPublicId, organizerId, organizerName, categoryId, categoryName, title, description, startsAt, endsAt, status, ticketCode, ticketTier, savedAtEpochMillis, legacyReservationFlag, seatSection) " +
                    "VALUES (301, 'pub-301', 11, 'Fest Org', 1, 'Festivals', 'Rock Festival', 'Open air rock', '2026-12-28T17:00:00+02:00', '2026-12-28T23:00:00+02:00', 'Published', 'TKT-301-PUB301', 'VIP', 1700000002000, NULL, 'Front Row')"
            )
            conn.execSQL(
                "INSERT INTO reservations " +
                    "(eventId, eventPublicId, organizerId, organizerName, categoryId, categoryName, title, description, startsAt, endsAt, status, ticketCode, ticketTier, savedAtEpochMillis, legacyReservationFlag, seatSection) " +
                    "VALUES (302, 'pub-302', 12, 'Dev Club', 4, 'Tech', 'Kotlin Meetup', 'KMP talks', '2026-12-29T18:30:00+02:00', '2026-12-29T21:00:00+02:00', 'Published', 'TKT-302-PUB302', 'Standard', 1700000003000, NULL, 'General')"
            )
            conn.execSQL(
                "INSERT INTO event_venues (eventId, name, address, city, capacity) " +
                    "VALUES (301, 'Main Arena', 'Khreshchatyk St, 22', 'Kyiv', 800)"
            )
            conn.execSQL(
                "INSERT INTO event_venues (eventId, name, address, city, capacity) " +
                    "VALUES (302, 'Tech Hub', 'Central Plaza', 'Lviv', 90)"
            )
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (301, 'Rock')")
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (301, 'Outdoor')")
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (302, 'Meetup')")
            conn.execSQL("PRAGMA user_version = 3")
        } finally {
            conn.close()
        }
    }
}
