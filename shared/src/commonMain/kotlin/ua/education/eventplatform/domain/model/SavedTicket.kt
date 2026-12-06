package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SavedTicketVenue(
    val name: String,
    val address: String,
    val city: String,
    val country: String = "",
    val capacity: Int,
    val capacityTier: String = ""
)

@Serializable
data class SavedTicket(
    val eventId: Long,
    val eventPublicId: String,
    val organizerId: Long,
    val organizerName: String,
    val categoryId: Long,
    val categoryName: String,
    val title: String,
    val description: String?,
    val startsAt: String,
    val endsAt: String,
    val status: String,
    val ticketCode: String,
    val ticketTypeName: String = "Standard",
    val seatSection: String = "General",
    val savedAtEpochMillis: Long,
    val venue: SavedTicketVenue? = null,
    val tags: List<String> = emptyList()
)
