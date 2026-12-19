package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class ToggleSavedTicketUseCase(
    private val repository: SavedTicketRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(event: CatalogEvent): Boolean {
        if (!authRepository.currentAccessProfile().canUseLocalStorage) return false
        return repository.toggleSavedTicket(event)
    }
}
