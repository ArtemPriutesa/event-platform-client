package ua.education.eventplatform.data.catalog.model

import kotlinx.serialization.Serializable

@Serializable
data class VenueResponseDto(
    val name: String,
    val address: String,
    val city: String,
    val country: String,
    val capacity: Int
)

@Serializable
data class EventResponseDto(
    val id: Long,
    val publicId: String,
    val organizerId: Long,
    val organizerName: String = "",
    val categoryId: Long,
    val categoryName: String = "",
    val title: String,
    val description: String? = null,
    val startsAt: String,
    val endsAt: String,
    val status: String = "",
    val createdAt: String = "",
    val updatedAt: String? = null,
    val version: Long = 0L,
    val venue: VenueResponseDto? = null,
    val tags: List<String> = emptyList()
)

@Serializable
data class CatalogItemDto(
    val id: Long,
    val name: String,
    val description: String? = null
)

data class EventsPageDto(
    val items: List<EventResponseDto>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val hasMore: Boolean
)

@Serializable
data class VenueRequestDto(
    val name: String,
    val address: String,
    val city: String,
    val country: String,
    val capacity: Int
)

@Serializable
data class CreateEventRequestDto(
    val organizerId: Long,
    val categoryId: Long,
    val title: String,
    val description: String? = null,
    val startsAt: String,
    val endsAt: String,
    val venue: VenueRequestDto
)

@Serializable
data class UpdateEventRequestDto(
    val categoryId: Long,
    val title: String,
    val description: String? = null,
    val startsAt: String,
    val endsAt: String,
    val venue: VenueRequestDto
)
