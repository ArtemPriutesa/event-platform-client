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
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.TicketTypesPage
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.screen.catalog.EventDetailsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EventDetailsViewModelTest {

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
        catalogRepo: FakeEventCatalogRepository,
        ticketingRepo: FakeTicketingRepository,
        reviewsRepo: FakeEventReviewsRepository,
        savedRepo: FakeSavedTicketRepository,
        authRepo: FakeAuthRepository = FakeAuthRepository(UserAccessProfile(userId = "user-1", isAuthenticated = true))
    ): EventDetailsViewModel = EventDetailsViewModel(
        catalogRepository = catalogRepo,
        ticketingRepository = ticketingRepo,
        reviewsRepository = reviewsRepo,
        observeSavedEventIds = ObserveSavedEventIdsUseCase(savedRepo, authRepo),
        toggleSavedTicket = ToggleSavedTicketUseCase(savedRepo, authRepo)
    )

    @Test
    fun loadFetchesEventTicketsAndReviewsWhenAuthorizedAndComputesDerivedFields() = runTest(testDispatcher) {
        val event = sampleCatalogEvent(id = 5L)
        val soldOutCheap = sampleTicketType(id = 1L, name = "Early Bird", price = 250.0, availableQuantity = 0)
        val availableStd = sampleTicketType(id = 2L, name = "Standard", price = 500.0, availableQuantity = 20)
        val availableVip = sampleTicketType(id = 3L, name = "VIP", price = 1200.0, availableQuantity = 5)
        val reviews = listOf(
            EventReview("r1", event.publicId, event.title, "t1", "u1", "Олена", rating = 5, text = "Топ!", createdAt = "2026-12-01", updatedAt = "2026-12-01", version = 1),
            EventReview("r2", event.publicId, event.title, "t2", "u2", "Іван", rating = 4, text = "Добре", createdAt = "2026-12-02", updatedAt = "2026-12-02", version = 1)
        )

        val catalogRepo = FakeEventCatalogRepository().apply {
            eventByIdHandler = { Result.Success(event) }
        }
        val ticketingRepo = FakeTicketingRepository().apply {
            ticketTypesHandler = {
                Result.Success(TicketTypesPage(listOf(soldOutCheap, availableVip, availableStd), 3, 1, 50, false))
            }
        }
        val reviewsRepo = FakeEventReviewsRepository().apply {
            reviewsHandler = { Result.Success(reviews) }
        }
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, ticketingRepo, reviewsRepo, savedRepo)

        val fullAccess = UserAccessProfile(
            userId = "u1",
            isAuthenticated = true,
            grantedPermissions = setOf(AppPermission.ORDERS_READ, AppPermission.REVIEWS_READ)
        )

        viewModel.load(5L, fullAccess)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(event, state.event)
        assertEquals(3, state.ticketTypes.size)
        assertEquals(2, state.reviews.size)
        assertEquals(4.5, state.averageRating)
        // Prefers cheapest available ticket over sold-out cheaper ticket
        assertEquals(availableStd, state.minTicketPrice)
    }

    @Test
    fun loadSkipsTicketsAndReviewsWhenPermissionsAreMissing() = runTest(testDispatcher) {
        val event = sampleCatalogEvent(id = 8L)
        val catalogRepo = FakeEventCatalogRepository().apply {
            eventByIdHandler = { Result.Success(event) }
        }
        val ticketingRepo = FakeTicketingRepository()
        val reviewsRepo = FakeEventReviewsRepository()
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, ticketingRepo, reviewsRepo, savedRepo)

        viewModel.load(8L, UserAccessProfile.Anonymous)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(event, state.event)
        assertEquals(0, ticketingRepo.getTicketTypesCalls)
        assertEquals(0, reviewsRepo.getReviewsCalls)
        assertTrue(state.ticketTypes.isEmpty())
        assertTrue(state.reviews.isEmpty())
        assertNull(state.averageRating)
        assertNull(state.minTicketPrice)
    }

    @Test
    fun loadSetsErrorWhenEventFetchFails() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository().apply {
            eventByIdHandler = { Result.Failure("Подію не знайдено") }
        }
        val viewModel = createViewModel(
            catalogRepo,
            FakeTicketingRepository(),
            FakeEventReviewsRepository(),
            FakeSavedTicketRepository()
        )

        viewModel.load(404L, UserAccessProfile.Anonymous)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.event)
        assertEquals("Подію не знайдено", state.error)
    }

    @Test
    fun toggleSavedSavesLoadedEvent() = runTest(testDispatcher) {
        val event = sampleCatalogEvent(id = 12L)
        val catalogRepo = FakeEventCatalogRepository().apply {
            eventByIdHandler = { Result.Success(event) }
        }
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(
            catalogRepo,
            FakeTicketingRepository(),
            FakeEventReviewsRepository(),
            savedRepo
        )

        // Calling toggleSaved before event is loaded is a no-op
        viewModel.toggleSaved()
        advanceUntilIdle()
        assertTrue(savedRepo.toggledEvents.isEmpty())

        viewModel.load(12L, UserAccessProfile.Anonymous)
        advanceUntilIdle()

        viewModel.toggleSaved()
        advanceUntilIdle()
        assertEquals(setOf(12L), viewModel.uiState.value.savedEventIds)
    }
}
