package ua.education.eventplatform.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AppPermission
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.model.TicketTypesPage
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.screen.booking.BookTicketsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BookTicketsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializePrefillsContactAndLoadsTicketTypesOncePerEvent() = runTest(testDispatcher) {
        val standard = sampleTicketType(id = 1L, name = "Standard", price = 400.0, availableQuantity = 2)
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = {
                Result.Success(TicketTypesPage(listOf(standard), 1, 1, 100, false))
            }
        }
        val viewModel = BookTicketsViewModel(ticketingRepo)
        val profile = UserAccessProfile(
            userId = "user-123",
            userName = "Артем",
            email = "artem@example.com",
            isAuthenticated = true
        )

        viewModel.initialize("event-pub-1", profile)
        viewModel.initialize("event-pub-1", profile)
        advanceUntilIdle()

        assertEquals(1, ticketingRepo.getTicketTypesCalls)
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Артем", state.contactName)
        assertEquals("artem@example.com", state.contactEmail)
        assertEquals(listOf(standard), state.ticketTypes)
    }

    @Test
    fun incrementAndDecrementRespectAvailabilityAndUpdateTotals() = runTest(testDispatcher) {
        val standard = sampleTicketType(id = 1L, name = "Standard", price = 350.0, currency = "UAH", availableQuantity = 2)
        val vip = sampleTicketType(id = 2L, name = "VIP", price = 1000.0, currency = "UAH", availableQuantity = 5)
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = {
                Result.Success(TicketTypesPage(listOf(standard, vip), 2, 1, 100, false))
            }
        }
        val viewModel = BookTicketsViewModel(ticketingRepo)
        viewModel.initialize("event-pub-1", UserAccessProfile(userName = "Іван", email = "ivan@example.com"))
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.increment(standard)
        viewModel.increment(standard)
        viewModel.increment(standard) // Exceeds availableQuantity = 2, ignored
        viewModel.increment(vip)

        val state = viewModel.uiState.value
        assertEquals(2, state.quantities[standard.id])
        assertEquals(1, state.quantities[vip.id])
        assertEquals(3, state.totalTickets)
        assertEquals(1700.0, state.totalAmount)
        assertEquals("UAH", state.primaryCurrency)
        assertTrue(state.canSubmit)

        viewModel.decrement(vip.id)
        assertNull(viewModel.uiState.value.quantities[vip.id])
        assertEquals(2, viewModel.uiState.value.totalTickets)
        assertEquals(700.0, viewModel.uiState.value.totalAmount)
    }

    @Test
    fun submitWithoutTicketsSetsValidationError() = runTest(testDispatcher) {
        val ticketingRepo = FakeTicketingRepository()
        val viewModel = BookTicketsViewModel(ticketingRepo)
        val profile = UserAccessProfile(
            userId = "u1",
            isAuthenticated = true,
            grantedPermissions = setOf(AppPermission.ORDERS_WRITE)
        )

        viewModel.submitReservation(profile)
        advanceUntilIdle()

        assertEquals("Оберіть хоча б один квиток.", viewModel.uiState.value.error)
        assertTrue(ticketingRepo.createdPayloads.isEmpty())
    }

    @Test
    fun submitReservationRejectsUnauthenticatedGuest() = runTest(testDispatcher) {
        val standard = sampleTicketType(id = 10L, price = 500.0, availableQuantity = 10)
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = { Result.Success(TicketTypesPage(listOf(standard), 1, 1, 100, false)) }
        }
        val viewModel = BookTicketsViewModel(ticketingRepo)

        viewModel.initialize("event-pub-1", UserAccessProfile.Anonymous)
        advanceUntilIdle()
        viewModel.increment(standard)
        viewModel.onContactNameChange("Гість")
        viewModel.onContactEmailChange("guest@example.com")
        viewModel.submitReservation(UserAccessProfile.Anonymous)
        advanceUntilIdle()

        assertEquals("Для оформлення замовлення необхідна авторизація.", viewModel.uiState.value.error)
        assertTrue(ticketingRepo.createdPayloads.isEmpty())
    }

    @Test
    fun submitReservationSuccessStoresCreatedIdAndCanBeConsumed() = runTest(testDispatcher) {
        val standard = sampleTicketType(id = 10L, price = 500.0, availableQuantity = 10)
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = { Result.Success(TicketTypesPage(listOf(standard), 1, 1, 100, false)) }
            createReservationHandler = {
                Result.Success(
                    ReservationDetails(
                        id = 555L,
                        publicId = "res-555",
                        userPublicId = "user-42",
                        status = "Held",
                        expiresAt = "2026-12-20T12:00:00Z",
                        contact = null,
                        items = emptyList()
                    )
                )
            }
        }
        val viewModel = BookTicketsViewModel(ticketingRepo)
        val profile = UserAccessProfile(
            userId = "user-42",
            userName = "Олена",
            email = "olena@example.com",
            isAuthenticated = true,
            grantedPermissions = setOf(AppPermission.ORDERS_WRITE)
        )

        viewModel.initialize("event-pub-1", profile)
        advanceUntilIdle()

        viewModel.increment(standard)
        viewModel.onContactNameChange("  Олена Коваленко  ")
        viewModel.onContactEmailChange(" olena@example.com ")
        viewModel.onNotesChange("  Біля входу  ")
        viewModel.submitReservation(profile)
        advanceUntilIdle()

        assertEquals(1, ticketingRepo.createdPayloads.size)
        val sent = ticketingRepo.createdPayloads.first()
        assertEquals("user-42", sent.userPublicId)
        assertEquals("Олена Коваленко", sent.contact.name)
        assertEquals("olena@example.com", sent.contact.email)
        assertEquals("Біля входу", sent.contact.notes)
        assertEquals(1, sent.items.size)
        assertEquals(10L, sent.items.first().ticketTypeId)

        assertFalse(viewModel.uiState.value.isSubmitting)
        assertEquals(555L, viewModel.uiState.value.createdReservationId)

        viewModel.consumeCreatedReservation()
        assertNull(viewModel.uiState.value.createdReservationId)
    }

    @Test
    fun submitReservationFailureSetsErrorState() = runTest(testDispatcher) {
        val standard = sampleTicketType(id = 10L, price = 500.0, availableQuantity = 10)
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = { Result.Success(TicketTypesPage(listOf(standard), 1, 1, 100, false)) }
            createReservationHandler = { Result.Failure("Квитки закінчились") }
        }
        val viewModel = BookTicketsViewModel(ticketingRepo)
        val profile = UserAccessProfile(
            userId = "user-42",
            userName = "Олена",
            email = "olena@example.com",
            isAuthenticated = true,
            grantedPermissions = setOf(AppPermission.ORDERS_WRITE)
        )

        viewModel.initialize("event-pub-1", profile)
        advanceUntilIdle()
        viewModel.increment(standard)
        viewModel.submitReservation(profile)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSubmitting)
        assertNull(viewModel.uiState.value.createdReservationId)
        assertEquals("Квитки закінчились", viewModel.uiState.value.error)
    }
}
