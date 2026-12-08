package ua.education.eventplatform.data.catalog.service

import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.CreateEventRequestDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.catalog.model.UpdateEventRequestDto
import ua.education.eventplatform.data.utils.Result

interface EventCatalogService {
    suspend fun getEvents(
        page: Int,
        pageSize: Int,
        categoryId: Long? = null,
        search: String? = null,
        status: String? = null
    ): Result<EventsPageDto>

    suspend fun getEventById(id: Long): Result<EventResponseDto>

    suspend fun getCategories(): Result<List<CatalogItemDto>>

    suspend fun getOrganizers(): Result<List<CatalogItemDto>>

    suspend fun getTags(): Result<List<CatalogItemDto>>

    suspend fun createEvent(request: CreateEventRequestDto): Result<EventResponseDto>

    suspend fun updateEvent(id: Long, request: UpdateEventRequestDto): Result<Unit>

    suspend fun publishEvent(id: Long): Result<Unit>

    suspend fun finishEvent(id: Long): Result<Unit>

    suspend fun cancelEvent(id: Long): Result<Unit>

    suspend fun deleteEvent(id: Long): Result<Unit>

    suspend fun addTag(eventId: Long, tagId: Long): Result<Unit>

    suspend fun removeTag(eventId: Long, tagId: Long): Result<Unit>
}
