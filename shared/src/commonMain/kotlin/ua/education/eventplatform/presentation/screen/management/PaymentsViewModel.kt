package ua.education.eventplatform.presentation.screen.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.PaymentOperation
import ua.education.eventplatform.domain.model.PaymentRecord
import ua.education.eventplatform.domain.repository.PaymentsRepository

data class PaymentsUiState(
    val payments: List<PaymentRecord> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val lastOperation: PaymentOperation? = null
)

class PaymentsViewModel(
    private val paymentsRepository: PaymentsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentsUiState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    fun loadPayments() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            paymentsRepository.getPayments()
                .onSuccess { list ->
                    _uiState.update { it.copy(payments = list, isLoading = false, error = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err) }
                }
        }
    }

    fun processPayment(orderId: String, amountRaw: String, currency: String) {
        val amount = amountRaw.replace(',', '.').toDoubleOrNull()
        if (orderId.isBlank() || amount == null || amount <= 0.0 || currency.trim().length != 3) {
            _uiState.update { it.copy(error = "Вкажіть коректний OrderId, суму > 0 та 3-літерну валюту (напр. USD)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            paymentsRepository.processPayment(orderId, amount, currency)
                .onSuccess { op ->
                    _uiState.update { it.copy(isSubmitting = false, lastOperation = op, error = null) }
                    loadPayments()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }

    fun refundPayment(transactionId: String, orderId: String, amountRaw: String) {
        val amount = amountRaw.replace(',', '.').toDoubleOrNull()
        if (transactionId.isBlank() || orderId.isBlank() || amount == null || amount <= 0.0) {
            _uiState.update { it.copy(error = "Вкажіть коректні TransactionId, OrderId та суму > 0") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            paymentsRepository.refundPayment(transactionId, orderId, amount)
                .onSuccess { op ->
                    _uiState.update { it.copy(isSubmitting = false, lastOperation = op, error = null) }
                    loadPayments()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, lastOperation = null) }
    }
}
