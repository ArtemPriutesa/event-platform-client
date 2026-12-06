package ua.education.eventplatform.domain.usecase.tickets

import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.domain.repository.SavedTicketRepository

class ObserveSavedEventIdsUseCase(
    private val repository: SavedTicketRepository
) {
    operator fun invoke(): Flow<Set<Long>> = repository.observeSavedEventIds()
}
