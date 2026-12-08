package ua.education.eventplatform.presentation.screen.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.domain.model.TicketValidationOutcome
import ua.education.eventplatform.domain.repository.TicketingRepository

data class TicketScannerUiState(
    val ticketCodeInput: String = "",
    val isValidating: Boolean = false,
    val lastOutcome: TicketValidationOutcome? = null,
    val history: List<TicketValidationOutcome> = emptyList()
)

class TicketScannerViewModel(
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketScannerUiState())
    val uiState: StateFlow<TicketScannerUiState> = _uiState.asStateFlow()

    fun onCodeChange(value: String) {
        _uiState.update { it.copy(ticketCodeInput = value) }
    }

    fun clearInput() {
        _uiState.update { it.copy(ticketCodeInput = "", lastOutcome = null) }
    }

    fun validate() {
        val code = _uiState.value.ticketCodeInput.trim()
        if (code.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isValidating = true) }
            val outcome = ticketingRepository.useTicket(code)
            _uiState.update { state ->
                state.copy(
                    isValidating = false,
                    lastOutcome = outcome,
                    history = (listOf(outcome) + state.history).take(15)
                )
            }
        }
    }
}
