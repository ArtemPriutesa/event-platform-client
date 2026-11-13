package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.domain.model.Order
import ua.education.eventplatform.domain.model.OrderItem

interface OrderRepository {
    suspend fun createOrder(eventId: String, items: List<OrderItem>): Result<Order>
    suspend fun getUserOrders(): Result<List<Order>>
    suspend fun getOrderById(id: String): Result<Order>
    suspend fun cancelOrder(id: String): Result<Unit>
}
