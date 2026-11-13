package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

enum class OrderStatus { PENDING, CONFIRMED, CANCELLED, REFUNDED }

@Serializable
data class OrderItem(
    val ticketTypeId: String,
    val ticketTypeName: String,
    val quantity: Int,
    val unitPrice: Double
)

@Serializable
data class Order(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val userId: String,
    val items: List<OrderItem>,
    val totalPrice: Double,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: String,
    val tickets: List<Ticket> = emptyList()
)
