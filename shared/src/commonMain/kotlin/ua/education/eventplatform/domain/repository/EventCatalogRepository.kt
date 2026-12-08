package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.CatalogOrganizer
import ua.education.eventplatform.domain.model.CatalogTag
import ua.education.eventplatform.domain.model.CreateEventPayload
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.model.UpdateEventPayload

interface EventCatalogRepository {
    suspend fun getEventsPage(
        page: Int,
        pageSize: Int,
        categoryId: Long? = null,
        search: String? = null,
        status: String? = null
    ): Result<EventsPage>

    suspend fun getEventById(id: Long): Result<CatalogEvent>

    suspend fun getCategories(): Result<List<CatalogCategory>>

    suspend fun getOrganizers(): Result<List<CatalogOrganizer>> = Result.Success(emptyList())

    suspend fun getTags(): Result<List<CatalogTag>> = Result.Success(emptyList())

    suspend fun createEvent(payload: CreateEventPayload): Result<CatalogEvent> = Result.Failure("Not implemented")

    suspend fun updateEvent(id: Long, payload: UpdateEventPayload): Result<Unit> = Result.Failure("Not implemented")

    suspend fun publishEvent(id: Long): Result<Unit> = Result.Failure("Not implemented")

    suspend fun finishEvent(id: Long): Result<Unit> = Result.Failure("Not implemented")

    suspend fun cancelEvent(id: Long): Result<Unit> = Result.Failure("Not implemented")

    suspend fun deleteEvent(id: Long): Result<Unit> = Result.Failure("Not implemented")

    suspend fun addTag(eventId: Long, tagId: Long): Result<Unit> = Result.Failure("Not implemented")

    suspend fun removeTag(eventId: Long, tagId: Long): Result<Unit> = Result.Failure("Not implemented")
}
