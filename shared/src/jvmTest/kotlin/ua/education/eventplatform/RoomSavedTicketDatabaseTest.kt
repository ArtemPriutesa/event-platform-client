package ua.education.eventplatform

import androidx.room.Room
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ua.education.eventplatform.data.local.database.EventPlatformDatabase
import ua.education.eventplatform.data.local.database.RoomSavedTicketRepository
import ua.education.eventplatform.data.local.database.getRoomDatabase
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RoomSavedTicketDatabaseTest {

    @Test
    fun saveObservePersistAcrossRestartAndCascadeDelete() = runBlocking {
        val tempDir = Files.createTempDirectory("room-ticket-test").toFile()
        val dbFile = File(tempDir, "test_event_platform.db")

        val sampleEvent = CatalogEvent(
            id = 101L,
            publicId = "abc12345-6789-4000-8000-000000000101",
            organizerId = 7L,
            organizerName = "Kyiv Live",
            categoryId = 2L,
            categoryName = "Concerts",
            title = "Symphony Night",
            description = "Evening symphony orchestra concert.",
            startsAt = "2026-12-20T19:00:00+02:00",
            endsAt = "2026-12-20T21:30:00+02:00",
            status = "Published",
            venue = EventVenue(
                name = "National Philharmonic",
                address = "Volodymyrskyi Descent 2",
                city = "Kyiv",
                country = "Ukraine",
                capacity = 600
            ),
            tags = listOf("Classic", "Live", "Orchestra")
        )

        try {
            val authenticatedAuthRepo = object : AuthRepository {
                private val profile = MutableStateFlow(UserAccessProfile(userId = "test-user", isAuthenticated = true))
                override suspend fun login(email: String, password: String): Result<AuthSession> = Result.Failure("Unused")
                override suspend fun register(name: String, email: String, password: String): Result<String> = Result.Failure("Unused")
                override suspend fun logout(): Result<Unit> = Result.Success(Unit)
                override fun isUserAuthenticated(): Boolean = true
                override fun getSavedTokens(): AuthTokens? = null
                override fun observeAccessProfile(): StateFlow<UserAccessProfile> = profile
                override fun currentAccessProfile(): UserAccessProfile = profile.value
            }

            val db1 = getRoomDatabase(Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath))
            val repo1 = RoomSavedTicketRepository(db1)
            val toggleUseCase1 = ToggleSavedTicketUseCase(repo1, authenticatedAuthRepo)

            // Save via toggle
            val savedNow = toggleUseCase1(sampleEvent)
            assertTrue(savedNow)

            // Verify 1:1 relation query
            val withVenue = db1.reservationDao().observeReservationsWithVenue().first()
            assertEquals(1, withVenue.size)
            assertEquals("National Philharmonic", withVenue.first().venue?.name)
            assertEquals("Kyiv", withVenue.first().venue?.city)

            // Verify 1:N relation query
            val withTags = db1.reservationDao().observeReservationsWithTags().first()
            assertEquals(1, withTags.size)
            assertEquals(listOf("Classic", "Live", "Orchestra"), withTags.first().tags.map { it.tagName })

            // Verify repository domain output
            val savedTickets = repo1.observeSavedTickets().first()
            assertEquals(1, savedTickets.size)
            assertEquals(setOf(101L), repo1.observeSavedEventIds().first())
            val ticketCode = savedTickets.first().ticketCode
            assertNotNull(repo1.getSavedTicketByCode(ticketCode))

            db1.close()

            // Reopen database to verify persistence after app restart
            val db2 = getRoomDatabase(Room.databaseBuilder<EventPlatformDatabase>(name = dbFile.absolutePath))
            val repo2 = RoomSavedTicketRepository(db2)
            val persisted = repo2.observeSavedTickets().first()
            assertEquals(1, persisted.size)
            assertEquals("Symphony Night", persisted.first().title)
            assertEquals("National Philharmonic", persisted.first().venue?.name)
            assertEquals(listOf("Classic", "Live", "Orchestra"), persisted.first().tags)

            // Toggle again -> deletes reservation and cascades to venue & tags
            val savedAfterSecondToggle = ToggleSavedTicketUseCase(repo2, authenticatedAuthRepo)(sampleEvent)
            assertFalse(savedAfterSecondToggle)
            assertTrue(repo2.observeSavedTickets().first().isEmpty())
            assertTrue(db2.eventVenueDao().observeAll().first().isEmpty())
            assertTrue(db2.eventTagDao().observeAll().first().isEmpty())

            db2.close()
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
