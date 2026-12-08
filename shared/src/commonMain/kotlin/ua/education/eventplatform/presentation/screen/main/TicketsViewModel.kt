package ua.education.eventplatform.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.TicketingRepository
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase

data class IssuedTicketOverview(
    val ticketPublicId: String,
    val eventTitle: String,
    val ticketTypeName: String,
    val status: String,
    val issuedAt: String,
    val reservationId: Long
)

data class TicketsRemoteUiState(
    val isLoading: Boolean = false,
    val reservations: List<ReservationSummary> = emptyList(),
    val issuedTickets: List<IssuedTicketOverview> = emptyList(),
    val error: String? = null,
    val busyReservationId: Long? = null
)

class TicketsViewModel(
    observeSavedTicketsUseCase: ObserveSavedTicketsUseCase,
    private val deleteSavedTicketUseCase: DeleteSavedTicketUseCase,
    private val ticketingRepository: TicketingRepository
) : ViewModel() {

    val savedTickets: StateFlow<List<SavedTicket>> = observeSavedTicketsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _remoteState = MutableStateFlow(TicketsRemoteUiState())
    val remoteState: StateFlow<TicketsRemoteUiState> = _remoteState.asStateFlow()

    init {
        refreshRemote()
    }

    fun refreshRemote() {
        viewModelScope.launch {
            _remoteState.update { it.copy(isLoading = true, error = null) }
            ticketingRepository.getReservations()
                .onSuccess { summaries ->
                    val confirmedIds = summaries
                        .filter { it.status.equals("Confirmed", ignoreCase = true) }
                        .take(15)
                        .map { it.id }

                    val issued = mutableListOf<IssuedTicketOverview>()
                    for (resId in confirmedIds) {
                        ticketingRepository.getReservationById(resId).onSuccess { details ->
                            details.items.forEach { item ->
                                item.tickets.forEach { t ->
                                    issued += IssuedTicketOverview(
                                        ticketPublicId = t.publicId,
                                        eventTitle = item.eventTitleSnapshot,
                                        ticketTypeName = item.ticketTypeNameSnapshot,
                                        status = t.status,
                                        issuedAt = t.issuedAt,
                                        reservationId = details.id
                                    )
                                }
                            }
                        }
                    }

                    _remoteState.update {
                        it.copy(
                            isLoading = false,
                            reservations = summaries,
                            issuedTickets = issued,
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _remoteState.update { it.copy(isLoading = false, error = err) }
                }
        }
    }

    fun deleteTicket(eventId: Long) {
        viewModelScope.launch {
            deleteSavedTicketUseCase(eventId)
        }
    }

    fun cancelOrDeleteReservation(reservationId: Long) {
        viewModelScope.launch {
            _remoteState.update { it.copy(busyReservationId = reservationId, error = null) }
            ticketingRepository.deleteReservation(reservationId)
                .onSuccess {
                    _remoteState.update { it.copy(busyReservationId = null) }
                    refreshRemote()
                }
                .onFailure { err ->
                    _remoteState.update { it.copy(busyReservationId = null, error = err) }
                }
        }
    }
}
