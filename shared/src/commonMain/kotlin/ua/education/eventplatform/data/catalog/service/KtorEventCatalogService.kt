package ua.education.eventplatform.data.catalog.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.data.utils.safeRequest

class KtorEventCatalogService(
    private val httpClient: HttpClient
) : EventCatalogService {

    override suspend fun getEvents(
        page: Int,
        pageSize: Int,
        categoryId: Long?,
        search: String?,
        status: String?
    ): Result<EventsPageDto> {
        val safePage = page.coerceAtLeast(1)
        val safePageSize = pageSize.coerceAtLeast(1)

        return httpClient.safeRequest<List<EventResponseDto>> {
            get("api/catalog/events") {
                parameter("page", safePage)
                parameter("pageSize", safePageSize)
                categoryId?.let { parameter("categoryId", it) }
                if (!search.isNullOrBlank()) parameter("search", search)
                if (!status.isNullOrBlank()) parameter("status", status)
            }
        }.map { allEvents ->
            val offset = (safePage - 1) * safePageSize
            val pageItems = if (offset >= allEvents.size) {
                emptyList()
            } else {
                allEvents.drop(offset).take(safePageSize)
            }
            val totalCount = allEvents.size
            val hasMore = offset + pageItems.size < totalCount

            EventsPageDto(
                items = pageItems,
                page = safePage,
                pageSize = safePageSize,
                totalCount = totalCount,
                hasMore = hasMore
            )
        }
    }

    override suspend fun getEventById(id: Long): Result<EventResponseDto> {
        return httpClient.safeRequest {
            get("api/catalog/events/$id")
        }
    }

    override suspend fun getCategories(): Result<List<CatalogItemDto>> {
        return httpClient.safeRequest {
            get("api/catalog/categories")
        }
    }
}
