package ua.education.eventplatform.data.catalog

import ua.education.eventplatform.data.catalog.service.EventCatalogService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.data.utils.toDomain
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventsPage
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
}
