package ua.education.eventplatform.presentation

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.education.eventplatform.domain.model.AppPermission
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.GetSavedTicketByCodeUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.navigation.MainTab
import ua.education.eventplatform.presentation.screen.allowedMainTabs
import ua.education.eventplatform.presentation.screen.defaultMainTab
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GuestAuthorizationTest {

    @Test
    fun anonymousUserCanBrowseCatalogAndSearchButCannotBookOrUseLocalStorage() {
        val guest = UserAccessProfile.Anonymous

        assertFalse(guest.isAuthenticated)
        assertTrue(guest.canBrowseCatalog)
        assertFalse(guest.canBookTickets)
        assertFalse(guest.canViewOrders)
        assertFalse(guest.canUseLocalStorage)
        assertFalse(guest.canAccessManagement)
        assertEquals("Гість", guest.displayName)
        assertEquals("Гість", guest.primaryRoleLabel)

        val tabs = allowedMainTabs(guest)
        assertEquals(listOf(MainTab.Home, MainTab.Search, MainTab.Tickets, MainTab.Profile), tabs)
        assertEquals(MainTab.Home, defaultMainTab(guest))
    }

    @Test
    fun authenticatedUserWithOrderPermissionsCanBookAndUseLocalStorage() {
        val user = UserAccessProfile(
            userId = "user-1",
            userName = "Анна",
            isAuthenticated = true,
            grantedPermissions = setOf(
                AppPermission.PRODUCTS_READ,
                AppPermission.ORDERS_READ,
                AppPermission.ORDERS_WRITE
            )
        )

        assertTrue(user.canBrowseCatalog)
        assertTrue(user.canBookTickets)
        assertTrue(user.canViewOrders)
        assertTrue(user.canUseLocalStorage)
        assertEquals("Анна", user.displayName)
    }

    @Test
    fun localStorageUseCasesBlockReadsAndWritesForGuestsAndUnlockAfterLogin() = runTest {
        val preExistingTicket = SavedTicket(
            eventId = 50L,
            eventPublicId = "event-pub-50",
            organizerId = 1L,
            organizerName = "Org",
            categoryId = 2L,
            categoryName = "Concerts",
            title = "Saved Concert",
            description = null,
            startsAt = "2026-12-20T19:00:00Z",
            endsAt = "2026-12-20T21:00:00Z",
            status = "Published",
            ticketCode = "TKT-50",
            savedAtEpochMillis = 1_700_000_000_000L
        )
        val savedRepo = FakeSavedTicketRepository(listOf(preExistingTicket))
        val authRepo = FakeAuthRepository(UserAccessProfile.Anonymous)

        val observeTickets = ObserveSavedTicketsUseCase(savedRepo, authRepo)
        val observeIds = ObserveSavedEventIdsUseCase(savedRepo, authRepo)
        val toggleSaved = ToggleSavedTicketUseCase(savedRepo, authRepo)
        val deleteSaved = DeleteSavedTicketUseCase(savedRepo, authRepo)
        val getByCode = GetSavedTicketByCodeUseCase(savedRepo, authRepo)

        // While unauthenticated, local storage cannot be read or mutated
        assertTrue(observeTickets().first().isEmpty())
        assertTrue(observeIds().first().isEmpty())
        assertNull(getByCode("TKT-50"))

        val newEvent = sampleCatalogEvent(id = 99L)
        assertFalse(toggleSaved(newEvent))
        assertTrue(savedRepo.toggledEvents.isEmpty())

        deleteSaved(50L)
        assertTrue(savedRepo.deletedEventIds.isEmpty())
        assertEquals(1, savedRepo.ticketsFlow.value.size)

        // After authentication, local storage becomes accessible
        authRepo.setAccessProfile(UserAccessProfile(userId = "user-1", isAuthenticated = true))

        assertEquals(listOf(preExistingTicket), observeTickets().first())
        assertEquals(setOf(50L), observeIds().first())
        assertNotNull(getByCode("TKT-50"))

        assertTrue(toggleSaved(newEvent))
        assertEquals(setOf(50L, 99L), observeIds().first())

        deleteSaved(50L)
        assertEquals(setOf(99L), observeIds().first())

        // After logout, local storage is hidden again
        authRepo.setAccessProfile(UserAccessProfile.Anonymous)
        assertTrue(observeTickets().first().isEmpty())
        assertTrue(observeIds().first().isEmpty())
    }
}
