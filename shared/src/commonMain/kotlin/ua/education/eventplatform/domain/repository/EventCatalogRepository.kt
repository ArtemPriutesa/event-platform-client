package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventsPage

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
}
