package ua.education.eventplatform.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.education.eventplatform.data.local.database.entity.EventTagEntity
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity
import ua.education.eventplatform.data.local.database.entity.ReservationEntity
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventVenue
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class EventPlatformDatabaseInstrumentedTest {

    private lateinit var context: Context
    private lateinit var database: EventPlatformDatabase

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        database = getRoomDatabase(
            Room.inMemoryDatabaseBuilder<EventPlatformDatabase>(context = context)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun reservationDao_crudOperationsAndDescendingOrder() = runTest {
        val dao = database.reservationDao()

        val older = sampleReservationEntity(eventId = 1L, title = "Earlier Event", savedAt = 1_000L)
        val newer = sampleReservationEntity(eventId = 2L, title = "Latest Event", savedAt = 2_000L)

        dao.insert(older)
        dao.insert(newer)

        assertTrue(dao.existsById(1L))
        assertTrue(dao.existsById(2L))
        assertFalse(dao.existsById(999L))

        val ordered = dao.observeAll().first()
        assertEquals(listOf(2L, 1L), ordered.map { it.eventId })
        assertEquals(setOf(1L, 2L), dao.observeSavedEventIds().first().toSet())

        val updated = older.copy(title = "Updated Earlier Event", seatSection = "Balcony")
        dao.update(updated)
        val afterUpdate = dao.observeAll().first().first { it.eventId == 1L }
        assertEquals("Updated Earlier Event", afterUpdate.title)
        assertEquals("Balcony", afterUpdate.seatSection)

        dao.delete(newer)
        assertFalse(dao.existsById(2L))
        assertEquals(listOf(1L), dao.observeAll().first().map { it.eventId })

        dao.deleteById(1L)
        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun venueAndTagRelations_queryJoinedRecordsAndCascadeDelete() = runTest {
        val reservationDao = database.reservationDao()
        val venueDao = database.eventVenueDao()
        val tagDao = database.eventTagDao()

        val reservation = sampleReservationEntity(
            eventId = 10L,
            title = "Symphony Night",
            ticketCode = "TKT-10-SYMPHO"
        )
        reservationDao.insert(reservation)

        val venue = EventVenueEntity(
            eventId = 10L,
            name = "National Philharmonic",
            street = "Volodymyrskyi Descent",
            building = "2",
            city = "Kyiv",
            country = "Ukraine",
            capacity = 600,
            capacityTier = "Large"
        )
        venueDao.insert(venue)
        venueDao.update(venue.copy(capacity = 650))

        tagDao.insertAll(
            listOf(
                EventTagEntity(eventId = 10L, tagName = "Classic"),
                EventTagEntity(eventId = 10L, tagName = "Live")
            )
        )
        tagDao.insert(EventTagEntity(eventId = 10L, tagName = "Orchestra"))

        val withVenue = reservationDao.observeReservationsWithVenue().first()
        assertEquals(1, withVenue.size)
        assertEquals("National Philharmonic", withVenue.first().venue?.name)
        assertEquals(650, withVenue.first().venue?.capacity)

        val withTags = reservationDao.observeReservationsWithTags().first()
        assertEquals(1, withTags.size)
        assertEquals(listOf("Classic", "Live", "Orchestra"), withTags.first().tags.map { it.tagName })

        val byCode = reservationDao.getReservationWithDetailsByCode("TKT-10-SYMPHO")
        assertNotNull(byCode)
        assertEquals("Symphony Night", byCode.reservation.title)
        assertEquals("Kyiv", byCode.venue?.city)
        assertEquals(3, byCode.tags.size)
        assertNull(reservationDao.getReservationWithDetailsByCode("NON-EXISTENT"))

        // Foreign key ON DELETE CASCADE must clear both child tables
        reservationDao.deleteById(10L)
        assertTrue(reservationDao.observeReservationsWithDetails().first().isEmpty())
        assertTrue(venueDao.observeAll().first().isEmpty())
        assertTrue(tagDao.observeAll().first().isEmpty())
    }

    @Test
    fun roomSavedTicketRepository_savesUpdatesTogglesAndComputesVenueFields() = runTest {
        val repository = RoomSavedTicketRepository(database)
        val eventWithVenue = CatalogEvent(
            id = 50L,
            publicId = "abcd1234-5678-4000-8000-000000000050",
            organizerId = 3L,
            organizerName = "Kyiv Live",
            categoryId = 1L,
            categoryName = "Concerts",
            title = "Indie Fest",
            description = "Open-air concert",
            startsAt = "2026-12-20T18:00:00Z",
            endsAt = "2026-12-20T22:00:00Z",
            status = "Published",
            venue = EventVenue(
                name = "Art Zavod Platforma",
                address = "Bilomorska St, 1",
                city = "Kyiv",
                country = "",
                capacity = 300
            ),
            tags = listOf("Indie", "Outdoor")
        )

        assertTrue(repository.toggleSavedTicket(eventWithVenue))
        assertEquals(setOf(50L), repository.observeSavedEventIds().first())

        val saved = repository.observeSavedTickets().first().single()
        assertEquals("TKT-50-ABCD12", saved.ticketCode)
        assertEquals("Bilomorska St, 1", saved.venue?.address)
        assertEquals("Ukraine", saved.venue?.country)
        assertEquals("Medium", saved.venue?.capacityTier)
        assertEquals(listOf("Indie", "Outdoor"), saved.tags)
        assertNotNull(repository.getSavedTicketByCode(saved.ticketCode))

        // Re-saving without venue and with updated tags replaces child records
        val updatedEvent = eventWithVenue.copy(venue = null, tags = listOf("Acoustic"))
        repository.saveEventAsTicket(updatedEvent)

        val reloaded = repository.observeSavedTickets().first().single()
        assertNull(reloaded.venue)
        assertEquals(listOf("Acoustic"), reloaded.tags)
        assertTrue(database.eventVenueDao().observeAll().first().isEmpty())

        // Second toggle removes the saved ticket
        assertFalse(repository.toggleSavedTicket(updatedEvent))
        assertTrue(repository.observeSavedTickets().first().isEmpty())
        assertTrue(database.eventTagDao().observeAll().first().isEmpty())
    }

    @Test
    fun fileBackedDatabase_persistsDataAcrossCloseAndReopen() = runTest {
        val dbName = "instrumented_persistence_test.db"
        val dbFile = context.getDatabasePath(dbName)
        deleteDatabaseFiles(dbFile)

        try {
            val db1 = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(
                    context = context,
                    name = dbFile.absolutePath
                )
            )
            val repo1 = RoomSavedTicketRepository(db1)
            repo1.saveEventAsTicket(
                CatalogEvent(
                    id = 77L,
                    publicId = "77777777-1111-2222-3333-444444444444",
                    organizerId = 4L,
                    organizerName = "Tech Club",
                    categoryId = 2L,
                    categoryName = "Tech",
                    title = "Android Dev Summit",
                    description = "Instrumentation workshop",
                    startsAt = "2026-12-21T10:00:00Z",
                    endsAt = "2026-12-21T17:00:00Z",
                    status = "Published",
                    venue = EventVenue("Hub 4.0", "Yaroslavskyi Ln, 1/3", "Kyiv", "Ukraine", 120),
                    tags = listOf("Android", "Room")
                )
            )
            db1.close()

            val db2 = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(
                    context = context,
                    name = dbFile.absolutePath
                )
            )
            try {
                val repo2 = RoomSavedTicketRepository(db2)
                val persisted = repo2.observeSavedTickets().first()
                assertEquals(1, persisted.size)
                assertEquals("Android Dev Summit", persisted.first().title)
                assertEquals("Hub 4.0", persisted.first().venue?.name)
                assertEquals("Small", persisted.first().venue?.capacityTier)
                assertEquals(listOf("Android", "Room"), persisted.first().tags)
            } finally {
                db2.close()
            }
        } finally {
            deleteDatabaseFiles(dbFile)
        }
    }

    @Test
    fun migrationFrom3To4_transformsVenueSchemaAndPreservesRelationsOnAndroid() = runTest {
        val dbName = "instrumented_migration_3_4_test.db"
        val dbFile = context.getDatabasePath(dbName)
        deleteDatabaseFiles(dbFile)
        dbFile.parentFile?.mkdirs()

        try {
            seedVersion3Database(dbFile)

            val migratedDb = getRoomDatabase(
                Room.databaseBuilder<EventPlatformDatabase>(
                    context = context,
                    name = dbFile.absolutePath
                )
            )
            try {
                val details = migratedDb.reservationDao().observeReservationsWithDetails().first()
                assertEquals(1, details.size)
                val row = details.first()
                assertEquals(301L, row.reservation.eventId)
                assertEquals("VIP", row.reservation.ticketTier)
                assertEquals("Front Row", row.reservation.seatSection)
                assertNotNull(row.venue)
                assertEquals("Khreshchatyk St", row.venue.street)
                assertEquals("22", row.venue.building)
                assertEquals("Ukraine", row.venue.country)
                assertEquals("Large", row.venue.capacityTier)
                assertEquals(listOf("Rock", "Live"), row.tags.map { it.tagName })
            } finally {
                migratedDb.close()
            }
        } finally {
            deleteDatabaseFiles(dbFile)
        }
    }

    private fun sampleReservationEntity(
        eventId: Long,
        title: String,
        ticketCode: String = "TKT-$eventId",
        savedAt: Long = 1_700_000_000_000L
    ): ReservationEntity = ReservationEntity(
        eventId = eventId,
        eventPublicId = "pub-$eventId",
        organizerId = 1L,
        organizerName = "Organizer",
        categoryId = 2L,
        categoryName = "Concerts",
        title = title,
        description = "Test description",
        startsAt = "2026-12-20T18:00:00Z",
        endsAt = "2026-12-20T21:00:00Z",
        status = "Published",
        ticketCode = ticketCode,
        ticketTier = "Standard",
        savedAtEpochMillis = savedAt
    )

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
                    "VALUES (301, 'pub-301', 11, 'Fest Org', 1, 'Festivals', 'Rock Festival', 'Open air rock', '2026-12-28T17:00:00Z', '2026-12-28T23:00:00Z', 'Published', 'TKT-301-PUB301', 'VIP', 1700000002000, NULL, 'Front Row')"
            )
            conn.execSQL(
                "INSERT INTO event_venues (eventId, name, address, city, capacity) " +
                    "VALUES (301, 'Main Arena', 'Khreshchatyk St, 22', 'Kyiv', 800)"
            )
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (301, 'Rock')")
            conn.execSQL("INSERT INTO event_tags (eventId, tagName) VALUES (301, 'Live')")
            conn.execSQL("PRAGMA user_version = 3")
        } finally {
            conn.close()
        }
    }

    private fun deleteDatabaseFiles(dbFile: File) {
        dbFile.delete()
        File("${dbFile.absolutePath}-wal").delete()
        File("${dbFile.absolutePath}-shm").delete()
    }
}
