package ua.education.eventplatform.data.catalog.service

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.CreateEventRequestDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.catalog.model.UpdateEventRequestDto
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

    override suspend fun getOrganizers(): Result<List<CatalogItemDto>> {
        return httpClient.safeRequest {
            get("api/catalog/organizers")
        }
    }

    override suspend fun getTags(): Result<List<CatalogItemDto>> {
        return httpClient.safeRequest {
            get("api/catalog/tags")
        }
    }

    override suspend fun createEvent(request: CreateEventRequestDto): Result<EventResponseDto> {
        return httpClient.safeRequest {
            post("api/catalog/events") {
                setBody(request)
            }
        }
    }

    override suspend fun updateEvent(id: Long, request: UpdateEventRequestDto): Result<Unit> {
        return httpClient.safeRequest {
            put("api/catalog/events/$id") {
                setBody(request)
            }
        }
    }

    override suspend fun publishEvent(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            post("api/catalog/events/$id/publish")
        }
    }

    override suspend fun finishEvent(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            post("api/catalog/events/$id/finish")
        }
    }

    override suspend fun cancelEvent(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            post("api/catalog/events/$id/cancel")
        }
    }

    override suspend fun deleteEvent(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            delete("api/catalog/events/$id")
        }
    }

    override suspend fun addTag(eventId: Long, tagId: Long): Result<Unit> {
        return httpClient.safeRequest {
            put("api/catalog/events/$eventId/tags/$tagId")
        }
    }

    override suspend fun removeTag(eventId: Long, tagId: Long): Result<Unit> {
        return httpClient.safeRequest {
            delete("api/catalog/events/$eventId/tags/$tagId")
        }
    }
}
