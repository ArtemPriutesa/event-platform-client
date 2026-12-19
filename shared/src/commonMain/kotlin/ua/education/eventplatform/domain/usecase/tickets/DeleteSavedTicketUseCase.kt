package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class DeleteSavedTicketUseCase(
    private val repository: SavedTicketRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(eventId: Long) {
        if (!authRepository.currentAccessProfile().canUseLocalStorage) return
        repository.deleteSavedTicket(eventId)
    }
}
