package ua.education.eventplatform.domain.usecase.tickets

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class ObserveSavedTicketsUseCase(
    private val repository: SavedTicketRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<SavedTicket>> =
        authRepository.observeAccessProfile().flatMapLatest { profile ->
            if (profile.canUseLocalStorage) {
                repository.observeSavedTickets()
            } else {
                flowOf(emptyList())
            }
        }
}
