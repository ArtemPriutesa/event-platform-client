package ua.education.eventplatform.presentation.screen.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.repository.TicketingRepository

data class OrderDetailsUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val reservation: ReservationDetails? = null,
    val noteInput: String = "",
    val error: String? = null,
    val infoMessage: String? = null
)

class OrderDetailsViewModel(
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailsUiState())
    val uiState: StateFlow<OrderDetailsUiState> = _uiState.asStateFlow()

    fun load(orderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            ticketingRepository.getReservationById(orderId)
                .onSuccess { details ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            reservation = details,
                            noteInput = details.contact?.notes.orEmpty(),
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err) }
                }
        }
    }

    fun onNoteChange(value: String) = _uiState.update { it.copy(noteInput = value) }
    fun clearFeedback() = _uiState.update { it.copy(error = null, infoMessage = null) }

    fun saveNote(orderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, infoMessage = null) }
            ticketingRepository.updateReservationNote(orderId, _uiState.value.noteInput)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Примітку оновлено.") }
                    load(orderId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }

    fun confirmReservation(orderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, infoMessage = null) }
            ticketingRepository.confirmReservation(orderId)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Замовлення підтверджено! Квитки згенеровано.") }
                    load(orderId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }

    fun cancelReservation(orderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, infoMessage = null) }
            ticketingRepository.cancelReservation(orderId)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Бронювання скасовано.") }
                    load(orderId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }
}
