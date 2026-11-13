package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.domain.model.Category
import ua.education.eventplatform.domain.model.Event
import ua.education.eventplatform.domain.model.TicketType

interface EventRepository {
    suspend fun getEvents(categoryId: String? = null, query: String? = null): Result<List<Event>>
    suspend fun getEventById(id: String): Result<Event>
    suspend fun getTicketTypes(eventId: String): Result<List<TicketType>>
    suspend fun getCategories(): Result<List<Category>>
    suspend fun createEvent(event: Event): Result<Event>
    suspend fun updateEvent(event: Event): Result<Event>
    suspend fun deleteEvent(id: String): Result<Unit>
}
