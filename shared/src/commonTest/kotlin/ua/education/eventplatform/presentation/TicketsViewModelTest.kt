package ua.education.eventplatform.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.IssuedTicket
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.model.ReservationItemDetails
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase
import ua.education.eventplatform.presentation.screen.main.TicketsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TicketsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        savedRepo: FakeSavedTicketRepository,
        ticketingRepo: FakeTicketingRepository,
        authRepo: FakeAuthRepository = FakeAuthRepository(UserAccessProfile(userId = "user-1", isAuthenticated = true))
    ): TicketsViewModel = TicketsViewModel(
        observeSavedTicketsUseCase = ObserveSavedTicketsUseCase(savedRepo, authRepo),
        deleteSavedTicketUseCase = DeleteSavedTicketUseCase(savedRepo, authRepo),
        ticketingRepository = ticketingRepo
    )

    @Test
    fun refreshRemoteLoadsReservationsAndExtractsIssuedTicketsForConfirmedOnly() = runTest(testDispatcher) {
        val savedRepo = FakeSavedTicketRepository()
        val ticketingRepo = FakeTicketingRepository().apply {
            reservationsResult = Result.Success(
                listOf(
                    ReservationSummary(10L, "res-10", "user-1", "Confirmed", "2026-12-20T12:00:00Z"),
                    ReservationSummary(11L, "res-11", "user-1", "Held", "2026-12-20T12:00:00Z")
                )
            )
            reservationByIdHandler = { id ->
                assertEquals(10L, id)
                Result.Success(
                    ReservationDetails(
                        id = 10L,
                        publicId = "res-10",
                        userPublicId = "user-1",
                        status = "Confirmed",
                        expiresAt = "2026-12-20T12:00:00Z",
                        contact = null,
                        items = listOf(
                            ReservationItemDetails(
                                ticketTypeId = 5L,
                                eventPublicId = "ev-1",
                                eventTitleSnapshot = "Symphony Night",
                                ticketTypeNameSnapshot = "VIP",
                                unitPrice = 900.0,
                                quantity = 1,
                                tickets = listOf(
                                    IssuedTicket(
                                        publicId = "tkt-uuid-1",
                                        status = "Valid",
                                        issuedAt = "2026-12-10T10:00:00Z"
                                    )
                                )
                            )
                        )
                    )
                )
            }
        }

        val viewModel = createViewModel(savedRepo, ticketingRepo)
        advanceUntilIdle()

        val remote = viewModel.remoteState.value
        assertFalse(remote.isLoading)
        assertNull(remote.error)
        assertEquals(2, remote.reservations.size)
        assertEquals(1, remote.issuedTickets.size)
        assertEquals("tkt-uuid-1", remote.issuedTickets.first().ticketPublicId)
        assertEquals("Symphony Night", remote.issuedTickets.first().eventTitle)
        assertEquals("VIP", remote.issuedTickets.first().ticketTypeName)
    }

    @Test
    fun refreshRemoteSetsErrorOnFailure() = runTest(testDispatcher) {
        val savedRepo = FakeSavedTicketRepository()
        val ticketingRepo = FakeTicketingRepository().apply {
            reservationsResult = Result.Failure("Не вдалося завантажити замовлення")
        }

        val viewModel = createViewModel(savedRepo, ticketingRepo)
        advanceUntilIdle()

        val remote = viewModel.remoteState.value
        assertFalse(remote.isLoading)
        assertEquals("Не вдалося завантажити замовлення", remote.error)
        assertTrue(remote.reservations.isEmpty())
    }

    @Test
    fun savedTicketsFlowReflectsDeletes() = runTest(testDispatcher) {
        val initialTicket = SavedTicket(
            eventId = 77L,
            eventPublicId = "ev-77",
            organizerId = 1L,
            organizerName = "Org",
            categoryId = 1L,
            categoryName = "Concerts",
            title = "Acoustic Live",
            description = null,
            startsAt = "2026-12-20T19:00:00Z",
            endsAt = "2026-12-20T21:00:00Z",
            status = "Published",
            ticketCode = "TKT-77",
            savedAtEpochMillis = 1_700_000_000_000L
        )
        val savedRepo = FakeSavedTicketRepository(listOf(initialTicket))
        val ticketingRepo = FakeTicketingRepository()
        val viewModel = createViewModel(savedRepo, ticketingRepo)

        val collectJob = backgroundScope.launch { viewModel.savedTickets.collect {} }
        advanceUntilIdle()

        assertEquals(listOf(initialTicket), viewModel.savedTickets.value)

        viewModel.deleteTicket(77L)
        advanceUntilIdle()

        assertEquals(listOf(77L), savedRepo.deletedEventIds)
        assertTrue(viewModel.savedTickets.value.isEmpty())
        collectJob.cancel()
    }

    @Test
    fun cancelOrDeleteReservationDeletesAndRefreshesOrReportsError() = runTest(testDispatcher) {
        val savedRepo = FakeSavedTicketRepository()
        val ticketingRepo = FakeTicketingRepository().apply {
            reservationsResult = Result.Success(
                listOf(ReservationSummary(20L, "res-20", "user-1", "Held", "2026-12-20T12:00:00Z"))
            )
            deleteReservationHandler = {
                reservationsResult = Result.Success(emptyList())
                Result.Success(Unit)
            }
        }
        val viewModel = createViewModel(savedRepo, ticketingRepo)
        advanceUntilIdle()
        assertEquals(1, viewModel.remoteState.value.reservations.size)

        viewModel.cancelOrDeleteReservation(20L)
        advanceUntilIdle()

        assertEquals(listOf(20L), ticketingRepo.deletedReservationIds)
        assertNull(viewModel.remoteState.value.busyReservationId)
        assertTrue(viewModel.remoteState.value.reservations.isEmpty())

        ticketingRepo.deleteReservationHandler = { Result.Failure("Неможливо скасувати") }
        viewModel.cancelOrDeleteReservation(99L)
        advanceUntilIdle()

        assertNull(viewModel.remoteState.value.busyReservationId)
        assertEquals("Неможливо скасувати", viewModel.remoteState.value.error)
    }
}
