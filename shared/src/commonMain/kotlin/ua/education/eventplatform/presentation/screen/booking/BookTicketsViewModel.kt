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
import ua.education.eventplatform.domain.model.CreateReservationItemPayload
import ua.education.eventplatform.domain.model.CreateReservationPayload
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.ReservationContact
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.TicketingRepository

data class BookTicketsUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val ticketTypes: List<EventTicketType> = emptyList(),
    val quantities: Map<Long, Int> = emptyMap(),
    val contactName: String = "",
    val contactEmail: String = "",
    val notes: String = "",
    val error: String? = null,
    val createdReservationId: Long? = null
) {
    val totalTickets: Int
        get() = quantities.values.sum()

    val totalAmount: Double
        get() = ticketTypes.sumOf { (quantities[it.id] ?: 0) * it.price }

    val primaryCurrency: String
        get() = ticketTypes.firstOrNull { (quantities[it.id] ?: 0) > 0 }?.currency
            ?: ticketTypes.firstOrNull()?.currency
            ?: "UAH"

    val canSubmit: Boolean
        get() = !isSubmitting &&
            totalTickets > 0 &&
            contactName.isNotBlank() &&
            contactEmail.contains("@") &&
            contactEmail.contains(".")
}

class BookTicketsViewModel(
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookTicketsUiState())
    val uiState: StateFlow<BookTicketsUiState> = _uiState.asStateFlow()

    private var loadedEventPublicId: String? = null

    fun initialize(eventPublicId: String, accessProfile: UserAccessProfile) {
        if (loadedEventPublicId != eventPublicId) {
            loadedEventPublicId = eventPublicId
            _uiState.update {
                it.copy(
                    contactName = it.contactName.ifBlank { accessProfile.displayName },
                    contactEmail = it.contactEmail.ifBlank { accessProfile.email.orEmpty() },
                    createdReservationId = null,
                    quantities = emptyMap()
                )
            }
            loadTicketTypes(eventPublicId)
        }
    }

    fun loadTicketTypes(eventPublicId: String) {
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

    fun increment(ticketType: EventTicketType) {
        _uiState.update { state ->
            val current = state.quantities[ticketType.id] ?: 0
            val maxAllowed = minOf(ticketType.availableQuantity, 100)
            if (current >= maxAllowed) return@update state
            state.copy(
                quantities = state.quantities + (ticketType.id to (current + 1)),
                error = null
            )
        }
    }

    fun decrement(ticketTypeId: Long) {
        _uiState.update { state ->
            val current = state.quantities[ticketTypeId] ?: 0
            if (current <= 0) return@update state
            val next = current - 1
            val updated = if (next == 0) state.quantities - ticketTypeId else state.quantities + (ticketTypeId to next)
            state.copy(quantities = updated, error = null)
        }
    }

    fun onContactNameChange(value: String) = _uiState.update { it.copy(contactName = value, error = null) }
    fun onContactEmailChange(value: String) = _uiState.update { it.copy(contactEmail = value, error = null) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value, error = null) }
    fun consumeCreatedReservation() = _uiState.update { it.copy(createdReservationId = null) }

    fun submitReservation(accessProfile: UserAccessProfile) {
        if (!accessProfile.isAuthenticated || !accessProfile.canBookTickets) {
            _uiState.update { it.copy(error = "Для оформлення замовлення необхідна авторизація.") }
            return
        }

        val state = _uiState.value
        val items = state.quantities.entries
            .filter { it.value > 0 }
            .map { CreateReservationItemPayload(ticketTypeId = it.key, quantity = it.value) }

        if (items.isEmpty()) {
            _uiState.update { it.copy(error = "Оберіть хоча б один квиток.") }
            return
        }

        val userPublicId = accessProfile.userId?.takeIf { it.isNotBlank() }
            ?: "00000000-0000-0000-0000-000000000000"

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val payload = CreateReservationPayload(
                userPublicId = userPublicId,
                contact = ReservationContact(
                    name = state.contactName.trim(),
                    email = state.contactEmail.trim(),
                    notes = state.notes.trim().takeIf { it.isNotBlank() }
                ),
                items = items
            )
            ticketingRepository.createReservation(payload)
                .onSuccess { created ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            createdReservationId = created.id,
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, error = err) }
                }
        }
    }
}
