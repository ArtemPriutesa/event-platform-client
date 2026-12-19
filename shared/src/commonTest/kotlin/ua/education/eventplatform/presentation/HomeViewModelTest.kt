package ua.education.eventplatform.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.usecase.catalog.GetCategoriesUseCase
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.screen.main.HomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
        savedTicketRepo: FakeSavedTicketRepository,
        authRepo: FakeAuthRepository = FakeAuthRepository(UserAccessProfile(userId = "user-1", isAuthenticated = true))
    ): HomeViewModel = HomeViewModel(
        getEventsPageUseCase = GetEventsPageUseCase(catalogRepo),
        getCategoriesUseCase = GetCategoriesUseCase(catalogRepo),
        observeSavedEventIdsUseCase = ObserveSavedEventIdsUseCase(savedTicketRepo, authRepo),
        toggleSavedTicketUseCase = ToggleSavedTicketUseCase(savedTicketRepo, authRepo)
    )

    @Test
    fun initLoadsCategoriesSuccessfully() = runTest(testDispatcher) {
        val categories = listOf(
            CatalogCategory(1L, "Концерти", "Жива музика"),
            CatalogCategory(2L, "Технології", "Конференції")
        )
        val catalogRepo = FakeEventCatalogRepository().apply {
            categoriesResult = Result.Success(categories)
        }
        val savedRepo = FakeSavedTicketRepository()

        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isCategoriesLoading)
        assertNull(state.categoriesError)
        assertEquals(categories, state.categories)
    }

    @Test
    fun initStoresCategoriesErrorOnFailure() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository().apply {
            categoriesResult = Result.Failure("Сервер недоступний")
        }
        val savedRepo = FakeSavedTicketRepository()

        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isCategoriesLoading)
        assertEquals("Сервер недоступний", state.categoriesError)
        assertTrue(state.categories.isEmpty())
    }

    @Test
    fun selectCategoryTogglesSelectionAndSelectEventUpdatesState() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository()
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        viewModel.selectCategory(2L)
        assertEquals(2L, viewModel.uiState.value.selectedCategoryId)

        // Selecting the same category clears the filter
        viewModel.selectCategory(2L)
        assertNull(viewModel.uiState.value.selectedCategoryId)

        val event = sampleCatalogEvent(id = 42L)
        viewModel.selectEvent(event)
        assertEquals(event, viewModel.uiState.value.selectedEvent)

        viewModel.selectEvent(null)
        assertNull(viewModel.uiState.value.selectedEvent)
    }

    @Test
    fun toggleSaveTicketUpdatesObservedSavedEventIds() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository()
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        val event = sampleCatalogEvent(id = 15L)
        viewModel.toggleSaveTicket(event)
        advanceUntilIdle()
        assertEquals(setOf(15L), viewModel.uiState.value.savedEventIds)

        viewModel.toggleSaveTicket(event)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.savedEventIds.isEmpty())
    }
}
