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
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.UpdateReviewPayload
import ua.education.eventplatform.domain.repository.EventReviewsRepository

data class EventReviewsUiState(
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val searchQuery: String = "",
    val reviews: List<EventReview> = emptyList(),
    val error: String? = null,
    val infoMessage: String? = null
) {
    val averageRating: Double
        get() = reviews.takeIf { it.isNotEmpty() }?.map { it.rating }?.average() ?: 0.0
}

class EventReviewsViewModel(
    private val reviewsRepository: EventReviewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventReviewsUiState())
    val uiState: StateFlow<EventReviewsUiState> = _uiState.asStateFlow()

    private var currentEventPublicId: String = ""

    fun load(eventPublicId: String, search: String? = _uiState.value.searchQuery) {
        currentEventPublicId = eventPublicId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            reviewsRepository.getReviews(
                eventPublicId = eventPublicId,
                search = search?.trim()?.takeIf { it.isNotBlank() },
                page = 1,
                pageSize = 50
            ).onSuccess { list ->
                _uiState.update { it.copy(isLoading = false, reviews = list, error = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err) }
            }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun applySearch() {
        if (currentEventPublicId.isNotBlank()) {
            load(currentEventPublicId, _uiState.value.searchQuery)
        }
    }

    fun clearFeedback() = _uiState.update { it.copy(error = null, infoMessage = null) }

    fun updateReview(
        review: EventReview,
        newRating: Int,
        newText: String,
        onDone: () -> Unit
    ) {
        if (newText.isBlank()) {
            _uiState.update { it.copy(error = "Текст відгуку не може бути порожнім.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, error = null, infoMessage = null) }
            val payload = UpdateReviewPayload(
                expectedVersion = review.version,
                rating = newRating.coerceIn(1, 5),
                text = newText.trim(),
                photos = review.photos.takeIf { it.isNotEmpty() }
            )
            reviewsRepository.updateReview(review.id, payload)
                .onSuccess {
                    _uiState.update { it.copy(isMutating = false, infoMessage = "Відгук оновлено.") }
                    onDone()
                    load(currentEventPublicId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isMutating = false, error = err) }
                }
        }
    }

    fun deleteReview(review: EventReview) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, error = null, infoMessage = null) }
            reviewsRepository.deleteReview(review.id, review.version)
                .onSuccess {
                    _uiState.update { it.copy(isMutating = false, infoMessage = "Відгук видалено.") }
                    load(currentEventPublicId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isMutating = false, error = err) }
                }
        }
    }
}
