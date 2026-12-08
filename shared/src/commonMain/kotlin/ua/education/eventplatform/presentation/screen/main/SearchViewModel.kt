package ua.education.eventplatform.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

data class SearchUiState(
    val query: String = "",
    val selectedStatus: String = "ALL",
    val categories: List<CatalogCategory> = emptyList(),
    val results: List<CatalogEvent> = emptyList(),
    val savedEventIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class SearchViewModel(
    private val getEventsPage: GetEventsPageUseCase,
    private val getCategories: GetCategoriesUseCase,
    observeSavedEventIds: ObserveSavedEventIdsUseCase,
    private val toggleSavedTicket: ToggleSavedTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            observeSavedEventIds().collect { ids ->
                _uiState.update { it.copy(savedEventIds = ids) }
            }
        }
        viewModelScope.launch {
            getCategories().onSuccess { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }
        triggerSearch(immediate = true)
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        triggerSearch(immediate = false)
    }

    fun onStatusChange(statusKey: String) {
        _uiState.update { it.copy(selectedStatus = statusKey) }
        triggerSearch(immediate = true)
    }

    fun retry() = triggerSearch(immediate = true)

    fun toggleSaved(event: CatalogEvent) {
        viewModelScope.launch {
            toggleSavedTicket(event)
        }
    }

    private fun triggerSearch(immediate: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) {
                delay(350L)
            }
            val current = _uiState.value
            _uiState.update { it.copy(isLoading = true, error = null) }
            getEventsPage(
                page = 1,
                pageSize = 50,
                search = current.query.trim().takeIf { it.isNotBlank() },
                status = current.selectedStatus.takeUnless { it == "ALL" }
            ).onSuccess { page ->
                _uiState.update { it.copy(isLoading = false, results = page.items, error = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, results = emptyList(), error = err) }
            }
        }
    }
}
