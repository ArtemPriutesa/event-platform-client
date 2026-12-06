package ua.education.eventplatform.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.usecase.catalog.GetCategoriesUseCase
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase

data class HomeUiState(
    val categories: List<CatalogCategory> = emptyList(),
    val isCategoriesLoading: Boolean = false,
    val categoriesError: String? = null,
    val selectedCategoryId: Long? = null,
    val selectedEvent: CatalogEvent? = null,
    val savedEventIds: Set<Long> = emptySet()
)

class HomeViewModel(
    private val getEventsPageUseCase: GetEventsPageUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val observeSavedEventIdsUseCase: ObserveSavedEventIdsUseCase,
    private val toggleSavedTicketUseCase: ToggleSavedTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val selectedCategoryFlow = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val eventsFlow: Flow<PagingData<CatalogEvent>> = selectedCategoryFlow
        .flatMapLatest { categoryId ->
            Pager(
                config = PagingConfig(
                    pageSize = PAGE_SIZE,
                    initialLoadSize = INITIAL_LOAD_SIZE,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    EventsPagingSource(
                        getEventsPageUseCase = getEventsPageUseCase,
                        categoryId = categoryId
                    )
                }
            ).flow
        }
        .cachedIn(viewModelScope)

    init {
        loadCategories()
        observeSavedEvents()
    }

    private fun observeSavedEvents() {
        viewModelScope.launch {
            observeSavedEventIdsUseCase().collect { ids ->
                _uiState.update { it.copy(savedEventIds = ids) }
            }
        }
    }

    fun toggleSaveTicket(event: CatalogEvent) {
        viewModelScope.launch {
            toggleSavedTicketUseCase(event)
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoriesLoading = true, categoriesError = null) }
            getCategoriesUseCase()
                .onSuccess { categories ->
                    _uiState.update {
                        it.copy(
                            categories = categories,
                            isCategoriesLoading = false,
                            categoriesError = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isCategoriesLoading = false,
                            categoriesError = error
                        )
                    }
                }
        }
    }

    fun selectCategory(categoryId: Long?) {
        val nextCategoryId = if (_uiState.value.selectedCategoryId == categoryId) null else categoryId
        _uiState.update { it.copy(selectedCategoryId = nextCategoryId) }
        selectedCategoryFlow.value = nextCategoryId
    }

    fun selectEvent(event: CatalogEvent?) {
        _uiState.update { it.copy(selectedEvent = event) }
    }

    companion object {
        private const val PAGE_SIZE = 10
        private const val INITIAL_LOAD_SIZE = 10
    }
}
