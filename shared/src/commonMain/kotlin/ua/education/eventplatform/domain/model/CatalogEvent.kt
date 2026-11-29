package ua.education.eventplatform.domain.model

data class EventVenue(
    val name: String,
    val address: String,
    val city: String,
    val country: String,
    val capacity: Int
)

data class CatalogEvent(
    val id: Long,
    val publicId: String,
    val organizerId: Long,
    val organizerName: String,
    val categoryId: Long,
    val categoryName: String,
    val title: String,
    val description: String?,
    val startsAt: String,
    val endsAt: String,
    val status: String,
    val venue: EventVenue?,
    val tags: List<String>
)

data class CatalogCategory(
    val id: Long,
    val name: String,
    val description: String? = null
)

data class EventsPage(
    val items: List<CatalogEvent>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val hasMore: Boolean
)
