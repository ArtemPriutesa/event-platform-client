package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class GetSavedTicketByCodeUseCase(
    private val repository: SavedTicketRepository
) {
    suspend operator fun invoke(ticketCode: String): SavedTicket? = repository.getSavedTicketByCode(ticketCode)
}
