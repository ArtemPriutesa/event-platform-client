package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Event(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val date: String,
    val location: String,
    val price: Double,
    val category: Category,
    val organizerId: String,
    val availableTickets: Int = 0
)
