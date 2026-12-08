package ua.education.eventplatform.presentation.screen.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.EventCatalogRepository
import ua.education.eventplatform.domain.repository.EventReviewsRepository
import ua.education.eventplatform.domain.repository.TicketingRepository
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase

data class EventDetailsUiState(
    val isLoading: Boolean = true,
    val event: CatalogEvent? = null,
    val ticketTypes: List<EventTicketType> = emptyList(),
    val reviews: List<EventReview> = emptyList(),
    val savedEventIds: Set<Long> = emptySet(),
    val error: String? = null
) {
    val averageRating: Double?
        get() = reviews.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()

    val minTicketPrice: EventTicketType?
        get() = ticketTypes.filter { it.availableQuantity > 0 }.minByOrNull { it.price }
            ?: ticketTypes.minByOrNull { it.price }
}

class EventDetailsViewModel(
    private val catalogRepository: EventCatalogRepository,
    private val ticketingRepository: TicketingRepository,
    private val reviewsRepository: EventReviewsRepository,
    observeSavedEventIds: ObserveSavedEventIdsUseCase,
    private val toggleSavedTicket: ToggleSavedTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailsUiState())
    val uiState: StateFlow<EventDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeSavedEventIds().collect { ids ->
                _uiState.update { it.copy(savedEventIds = ids) }
            }
        }
    }

    fun load(eventId: Long, accessProfile: UserAccessProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            var loadedEvent: CatalogEvent? = null
            var loadError: String? = null

            catalogRepository.getEventById(eventId)
                .onSuccess { loadedEvent = it }
                .onFailure { loadError = it }

            val event = loadedEvent
            if (event == null) {
                _uiState.update { it.copy(isLoading = false, event = null, error = loadError ?: "Подію не знайдено.") }
                return@launch
            }
            val ticketsDeferred = if (accessProfile.canViewOrders) {
                async { ticketingRepository.getTicketTypes(eventPublicId = event.publicId, pageSize = 50) }
            } else null

            val reviewsDeferred = if (accessProfile.canReadReviews) {
                async { reviewsRepository.getReviews(eventPublicId = event.publicId, pageSize = 50) }
            } else null

            var ticketTypes = emptyList<EventTicketType>()
            var reviews = emptyList<EventReview>()

            ticketsDeferred?.await()?.onSuccess { ticketTypes = it.items }
            reviewsDeferred?.await()?.onSuccess { reviews = it }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    event = event,
                    ticketTypes = ticketTypes,
                    reviews = reviews,
                    error = null
                )
            }
        }
    }

    fun toggleSaved() {
        val event = _uiState.value.event ?: return
        viewModelScope.launch {
            toggleSavedTicket(event)
        }
    }
}
