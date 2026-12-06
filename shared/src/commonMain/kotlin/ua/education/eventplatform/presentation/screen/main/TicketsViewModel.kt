package ua.education.eventplatform.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase

class TicketsViewModel(
    observeSavedTicketsUseCase: ObserveSavedTicketsUseCase,
    private val deleteSavedTicketUseCase: DeleteSavedTicketUseCase
) : ViewModel() {

    val savedTickets: StateFlow<List<SavedTicket>> = observeSavedTicketsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun deleteTicket(eventId: Long) {
        viewModelScope.launch {
            deleteSavedTicketUseCase(eventId)
        }
    }
}
