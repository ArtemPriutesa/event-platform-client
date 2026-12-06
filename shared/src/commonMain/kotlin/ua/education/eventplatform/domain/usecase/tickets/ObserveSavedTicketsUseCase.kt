package ua.education.eventplatform.domain.usecase.tickets

import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class ObserveSavedTicketsUseCase(
    private val repository: SavedTicketRepository
) {
    operator fun invoke(): Flow<List<SavedTicket>> = repository.observeSavedTickets()
}
