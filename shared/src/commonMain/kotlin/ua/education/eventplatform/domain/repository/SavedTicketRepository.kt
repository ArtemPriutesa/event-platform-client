package ua.education.eventplatform.domain.repository

import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.SavedTicket

interface SavedTicketRepository {
    fun observeSavedTickets(): Flow<List<SavedTicket>>
    fun observeSavedEventIds(): Flow<Set<Long>>
    suspend fun getSavedTicketByCode(ticketCode: String): SavedTicket?
    suspend fun saveEventAsTicket(event: CatalogEvent)
    suspend fun deleteSavedTicket(eventId: Long)
    suspend fun toggleSavedTicket(event: CatalogEvent): Boolean
}
