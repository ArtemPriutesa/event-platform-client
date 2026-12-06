package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class ToggleSavedTicketUseCase(
    private val repository: SavedTicketRepository
) {
    suspend operator fun invoke(event: CatalogEvent): Boolean = repository.toggleSavedTicket(event)
}
