package ua.education.eventplatform.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.usecase.catalog.GetCategoriesUseCase
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.screen.main.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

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
        savedRepo: FakeSavedTicketRepository,
        authRepo: FakeAuthRepository = FakeAuthRepository(UserAccessProfile(userId = "user-1", isAuthenticated = true))
    ): SearchViewModel = SearchViewModel(
        getEventsPage = GetEventsPageUseCase(catalogRepo),
        getCategories = GetCategoriesUseCase(catalogRepo),
        observeSavedEventIds = ObserveSavedEventIdsUseCase(savedRepo, authRepo),
        toggleSavedTicket = ToggleSavedTicketUseCase(savedRepo, authRepo)
    )

    @Test
    fun initLoadsCategoriesAndInitialSearchResultsImmediately() = runTest(testDispatcher) {
        val event = sampleCatalogEvent(id = 1L, title = "Jazz Evening")
        val catalogRepo = FakeEventCatalogRepository().apply {
            categoriesResult = Result.Success(listOf(CatalogCategory(1L, "Music")))
            eventsPageHandler = { req ->
                Result.Success(EventsPage(listOf(event), req.page, req.pageSize, 1, false))
            }
        }
        val savedRepo = FakeSavedTicketRepository()

        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.categories.size)
        assertEquals(listOf(event), state.results)
        assertEquals(1, catalogRepo.pageRequests.size)
        assertNull(catalogRepo.pageRequests.first().search)
        assertNull(catalogRepo.pageRequests.first().status)
    }

    @Test
    fun queryChangeDebouncesAndSendsOnlyLatestTrimmedQuery() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository().apply {
            eventsPageHandler = { req ->
                val items = if (req.search == "Kotlin") listOf(sampleCatalogEvent(id = 2L, title = "Kotlin Conf")) else emptyList()
                Result.Success(EventsPage(items, req.page, req.pageSize, items.size, false))
            }
        }
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()
        assertEquals(1, catalogRepo.pageRequests.size)

        viewModel.onQueryChange("Kot")
        advanceTimeBy(200L)
        viewModel.onQueryChange("  Kotlin  ")
        advanceTimeBy(200L)
        // Still within 350ms debounce of the second change
        assertEquals(1, catalogRepo.pageRequests.size)

        advanceTimeBy(200L)
        advanceUntilIdle()

        assertEquals(2, catalogRepo.pageRequests.size)
        assertEquals("Kotlin", catalogRepo.pageRequests.last().search)
        assertEquals(1, viewModel.uiState.value.results.size)
        assertEquals("Kotlin Conf", viewModel.uiState.value.results.first().title)
    }

    @Test
    fun statusChangeTriggersImmediateSearchAndRetryRecoversFromError() = runTest(testDispatcher) {
        var shouldFail = true
        val catalogRepo = FakeEventCatalogRepository().apply {
            eventsPageHandler = { req ->
                if (shouldFail) {
                    Result.Failure("Помилка мережі")
                } else {
                    Result.Success(EventsPage(listOf(sampleCatalogEvent(id = 5L)), req.page, req.pageSize, 1, false))
                }
            }
        }
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        assertEquals("Помилка мережі", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.results.isEmpty())

        shouldFail = false
        viewModel.onStatusChange("Published")
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals("Published", viewModel.uiState.value.selectedStatus)
        assertEquals("Published", catalogRepo.pageRequests.last().status)
        assertEquals(1, viewModel.uiState.value.results.size)

        viewModel.retry()
        advanceUntilIdle()
        assertEquals(3, catalogRepo.pageRequests.size)
    }

    @Test
    fun toggleSavedUpdatesSavedEventIdsInState() = runTest(testDispatcher) {
        val catalogRepo = FakeEventCatalogRepository()
        val savedRepo = FakeSavedTicketRepository()
        val viewModel = createViewModel(catalogRepo, savedRepo)
        advanceUntilIdle()

        val event = sampleCatalogEvent(id = 33L)
        viewModel.toggleSaved(event)
        advanceUntilIdle()

        assertEquals(setOf(33L), viewModel.uiState.value.savedEventIds)
    }
}
