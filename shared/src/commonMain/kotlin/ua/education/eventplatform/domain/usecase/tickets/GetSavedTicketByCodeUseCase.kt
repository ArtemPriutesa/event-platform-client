package ua.education.eventplatform.domain.usecase.tickets

import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class GetSavedTicketByCodeUseCase(
    private val repository: SavedTicketRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(ticketCode: String): SavedTicket? {
        if (!authRepository.currentAccessProfile().canUseLocalStorage) return null
        return repository.getSavedTicketByCode(ticketCode)
    }
}
