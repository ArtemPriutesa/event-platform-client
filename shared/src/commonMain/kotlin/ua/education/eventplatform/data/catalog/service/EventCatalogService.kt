package ua.education.eventplatform.data.catalog.service

import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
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
}
