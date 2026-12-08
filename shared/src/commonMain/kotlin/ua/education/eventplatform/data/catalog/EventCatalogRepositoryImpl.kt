package ua.education.eventplatform.data.catalog

import ua.education.eventplatform.data.catalog.service.EventCatalogService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.data.utils.toDomain
import ua.education.eventplatform.data.utils.toOrganizerDomain
import ua.education.eventplatform.data.utils.toRequestDto
import ua.education.eventplatform.data.utils.toTagDomain
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.CatalogOrganizer
import ua.education.eventplatform.domain.model.CatalogTag
import ua.education.eventplatform.domain.model.CreateEventPayload
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.model.UpdateEventPayload
import ua.education.eventplatform.domain.repository.EventCatalogRepository

class EventCatalogRepositoryImpl(
    private val catalogService: EventCatalogService
) : EventCatalogRepository {

    override suspend fun getEventsPage(
        page: Int,
        pageSize: Int,
        categoryId: Long?,
        search: String?,
        status: String?
    ): Result<EventsPage> {
        return catalogService.getEvents(
            page = page,
            pageSize = pageSize,
            categoryId = categoryId,
            search = search,
            status = status
        ).map { it.toDomain() }
    }

    override suspend fun getEventById(id: Long): Result<CatalogEvent> {
        return catalogService.getEventById(id).map { it.toDomain() }
    }

    override suspend fun getCategories(): Result<List<CatalogCategory>> {
        return catalogService.getCategories().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getOrganizers(): Result<List<CatalogOrganizer>> {
        return catalogService.getOrganizers().map { list -> list.map { it.toOrganizerDomain() } }
    }

    override suspend fun getTags(): Result<List<CatalogTag>> {
        return catalogService.getTags().map { list -> list.map { it.toTagDomain() } }
    }

    override suspend fun createEvent(payload: CreateEventPayload): Result<CatalogEvent> {
        return catalogService.createEvent(payload.toRequestDto()).map { it.toDomain() }
    }

    override suspend fun updateEvent(id: Long, payload: UpdateEventPayload): Result<Unit> {
        return catalogService.updateEvent(id, payload.toRequestDto())
    }

    override suspend fun publishEvent(id: Long): Result<Unit> {
        return catalogService.publishEvent(id)
    }

    override suspend fun finishEvent(id: Long): Result<Unit> {
        return catalogService.finishEvent(id)
    }

    override suspend fun cancelEvent(id: Long): Result<Unit> {
        return catalogService.cancelEvent(id)
    }

    override suspend fun deleteEvent(id: Long): Result<Unit> {
        return catalogService.deleteEvent(id)
    }

    override suspend fun addTag(eventId: Long, tagId: Long): Result<Unit> {
        return catalogService.addTag(eventId, tagId)
    }

    override suspend fun removeTag(eventId: Long, tagId: Long): Result<Unit> {
        return catalogService.removeTag(eventId, tagId)
    }
}
