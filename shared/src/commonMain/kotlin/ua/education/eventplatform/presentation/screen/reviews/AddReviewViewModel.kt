package ua.education.eventplatform.presentation.screen.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.CreateReviewPayload
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.EventReviewsRepository
import ua.education.eventplatform.domain.repository.TicketingRepository

data class AddReviewUiState(
    val rating: Int = 5,
    val displayName: String = "",
    val ticketPublicId: String = "",
    val availableTicketCodes: List<String> = emptyList(),
    val text: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
) {
    val canSubmit: Boolean
        get() = !isSubmitting &&
            rating in 1..5 &&
            displayName.isNotBlank() &&
            ticketPublicId.isNotBlank() &&
            text.isNotBlank()
}

class AddReviewViewModel(
    private val reviewsRepository: EventReviewsRepository,
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddReviewUiState())
    val uiState: StateFlow<AddReviewUiState> = _uiState.asStateFlow()

    private var initializedKey: String? = null

    fun initialize(
        eventPublicId: String,
        initialTicketPublicId: String?,
        accessProfile: UserAccessProfile
    ) {
        val key = "$eventPublicId|${initialTicketPublicId.orEmpty()}"
        if (initializedKey == key) return
        initializedKey = key

        _uiState.update {
            it.copy(
                displayName = accessProfile.displayName,
                ticketPublicId = initialTicketPublicId.orEmpty(),
                error = null,
                isSubmitted = false
            )
        }

        if (initialTicketPublicId.isNullOrBlank() && accessProfile.canViewOrders) {
            loadMatchingTickets(eventPublicId)
        }
    }

    private fun loadMatchingTickets(eventPublicId: String) {
        viewModelScope.launch {
            ticketingRepository.getReservations().onSuccess { summaries ->
                val matchingCodes = mutableListOf<String>()
                for (summary in summaries.filter { it.status.equals("Confirmed", ignoreCase = true) }.take(15)) {
                    ticketingRepository.getReservationById(summary.id).onSuccess { details ->
                        details.items
                            .filter { it.eventPublicId.equals(eventPublicId, ignoreCase = true) }
                            .forEach { item ->
                                item.tickets.forEach { matchingCodes += it.publicId }
                            }
                    }
                }
                val distinct = matchingCodes.distinct()
                _uiState.update { current ->
                    current.copy(
                        availableTicketCodes = distinct,
                        ticketPublicId = current.ticketPublicId.ifBlank { distinct.firstOrNull().orEmpty() }
                    )
                }
            }
        }
    }

    fun onRatingChange(value: Int) = _uiState.update { it.copy(rating = value.coerceIn(1, 5), error = null) }
    fun onDisplayNameChange(value: String) = _uiState.update { it.copy(displayName = value, error = null) }
    fun onTicketPublicIdChange(value: String) = _uiState.update { it.copy(ticketPublicId = value, error = null) }
    fun onTextChange(value: String) = _uiState.update { it.copy(text = value, error = null) }

    fun submit(
        eventPublicId: String,
        eventTitle: String,
        accessProfile: UserAccessProfile
    ) {
        val state = _uiState.value
        val userPublicId = accessProfile.userId?.takeIf { it.isNotBlank() } ?: "anonymous"
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val payload = CreateReviewPayload(
                eventPublicId = eventPublicId,
                eventTitleSnapshot = eventTitle,
                ticketPublicId = state.ticketPublicId.trim(),
                userPublicId = userPublicId,
                displayName = state.displayName.trim(),
                authorEmail = accessProfile.email?.takeIf { it.isNotBlank() },
                rating = state.rating,
                text = state.text.trim()
            )
            reviewsRepository.createReview(payload)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, isSubmitted = true, error = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }
}
