package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

enum class TicketStatus { ACTIVE, USED, CANCELLED, EXPIRED }

@Serializable
data class Ticket(
    val id: String,
    val orderId: String,
    val eventId: String,
    val eventTitle: String,
    val eventDate: String,
    val ticketTypeName: String,
    val qrCode: String,
    val status: TicketStatus = TicketStatus.ACTIVE
)
