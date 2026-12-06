package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.repository.SavedTicketRepository

class DeleteSavedTicketUseCase(
    private val repository: SavedTicketRepository
) {
    suspend operator fun invoke(eventId: Long) = repository.deleteSavedTicket(eventId)
}
