package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TicketType(
    val id: String,
    val eventId: String,
    val name: String,
    val description: String? = null,
    val price: Double,
    val availableCount: Int
)
