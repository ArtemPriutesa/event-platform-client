package ua.education.eventplatform.presentation.screen.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.TicketingRepository
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.GetSavedTicketByCodeUseCase

data class RemoteTicketSnapshot(
    val ticketPublicId: String,
    val eventPublicId: String,
    val eventTitle: String,
    val ticketTypeName: String,
    val status: String,
    val issuedAt: String,
    val usedAt: String?,
    val reservationId: Long
)

data class TicketDetailsUiState(
    val isLoading: Boolean = true,
    val savedTicket: SavedTicket? = null,
    val remoteTicket: RemoteTicketSnapshot? = null
)

class TicketDetailsViewModel(
    private val getSavedTicketByCode: GetSavedTicketByCodeUseCase,
    private val deleteSavedTicket: DeleteSavedTicketUseCase,
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketDetailsUiState())
    val uiState: StateFlow<TicketDetailsUiState> = _uiState.asStateFlow()

    fun load(ticketPublicId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val local = getSavedTicketByCode(ticketPublicId)
            var remote: RemoteTicketSnapshot? = null

            // Also attempt to locate remote issued ticket from user's reservations
            ticketingRepository.getReservations().onSuccess { summaries ->
                for (summary in summaries) {
                    if (!summary.status.equals("Confirmed", ignoreCase = true)) continue
                    var found: RemoteTicketSnapshot? = null
                    ticketingRepository.getReservationById(summary.id).onSuccess { details ->
                        details.items.forEach { item ->
                            item.tickets.firstOrNull {
                                it.publicId.equals(ticketPublicId, ignoreCase = true)
                            }?.let { t ->
                                found = RemoteTicketSnapshot(
                                    ticketPublicId = t.publicId,
                                    eventPublicId = item.eventPublicId,
                                    eventTitle = item.eventTitleSnapshot,
                                    ticketTypeName = item.ticketTypeNameSnapshot,
                                    status = t.status,
                                    issuedAt = t.issuedAt,
                                    usedAt = t.usedAt,
                                    reservationId = details.id
                                )
                            }
                        }
                    }
                    if (found != null) {
                        remote = found
                        break
                    }
                }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    savedTicket = local,
                    remoteTicket = remote
                )
            }
        }
    }

    fun deleteLocal(eventId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            deleteSavedTicket(eventId)
            onDeleted()
        }
    }
}
