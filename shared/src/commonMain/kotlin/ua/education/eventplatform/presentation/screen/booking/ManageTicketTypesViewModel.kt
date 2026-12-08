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
import ua.education.eventplatform.domain.model.CreateTicketTypePayload
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.repository.TicketingRepository

data class ManageTicketTypesUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val ticketTypes: List<EventTicketType> = emptyList(),
    val error: String? = null,
    val infoMessage: String? = null
)

class ManageTicketTypesViewModel(
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageTicketTypesUiState())
    val uiState: StateFlow<ManageTicketTypesUiState> = _uiState.asStateFlow()

    fun load(eventPublicId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            ticketingRepository.getTicketTypes(eventPublicId = eventPublicId, pageSize = 100)
                .onSuccess { page ->
                    _uiState.update { it.copy(isLoading = false, ticketTypes = page.items, error = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err) }
                }
        }
    }

    fun clearFeedback() = _uiState.update { it.copy(error = null, infoMessage = null) }

    fun createTicketType(
        eventPublicId: String,
        eventTitle: String,
        name: String,
        description: String?,
        priceText: String,
        currency: String,
        totalQuantityText: String,
        onSuccessCallback: () -> Unit
    ) {
        val price = priceText.replace(',', '.').toDoubleOrNull()
        val quantity = totalQuantityText.toIntOrNull()
        val normalizedCurrency = currency.trim().uppercase()

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "Вкажіть назву типу квитка.") }
            return
        }
        if (price == null || price < 0.0) {
            _uiState.update { it.copy(error = "Вкажіть коректну ціну (>= 0).") }
            return
        }
        if (normalizedCurrency.length != 3 || !normalizedCurrency.all { it in 'A'..'Z' }) {
            _uiState.update { it.copy(error = "Валюта має містити 3 латинські літери (наприклад, UAH або USD).") }
            return
        }
        if (quantity == null || quantity < 0) {
            _uiState.update { it.copy(error = "Вкажіть коректну кількість (>= 0).") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, infoMessage = null) }
            val payload = CreateTicketTypePayload(
                eventPublicId = eventPublicId,
                eventTitleSnapshot = eventTitle,
                name = name.trim(),
                description = description?.trim()?.takeIf { it.isNotBlank() },
                price = price,
                currency = normalizedCurrency,
                totalQuantity = quantity
            )
            ticketingRepository.createTicketType(payload)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Тип квитка створено.") }
                    onSuccessCallback()
                    load(eventPublicId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }

    fun updatePrice(
        eventPublicId: String,
        ticketTypeId: Long,
        newPriceText: String,
        onSuccessCallback: () -> Unit
    ) {
        val price = newPriceText.replace(',', '.').toDoubleOrNull()
        if (price == null || price < 0.0) {
            _uiState.update { it.copy(error = "Вкажіть коректну ціну (>= 0).") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, infoMessage = null) }
            ticketingRepository.changeTicketTypePrice(ticketTypeId, price)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Ціну оновлено.") }
                    onSuccessCallback()
                    load(eventPublicId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }
}
