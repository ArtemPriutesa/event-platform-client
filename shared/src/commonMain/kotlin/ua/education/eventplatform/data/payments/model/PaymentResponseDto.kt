package ua.education.eventplatform.data.payments.model

import kotlinx.serialization.Serializable

@Serializable
data class PaymentDto(
    val id: Long,
    val orderId: String,
    val amount: Double,
    val currency: String,
    val status: String,
    val createdAt: String
)

@Serializable
data class ProcessPaymentRequestDto(
    val orderId: String,
    val amount: Double,
    val currency: String = "USD"
)

@Serializable
data class RefundPaymentRequestDto(
    val transactionId: String,
    val orderId: String,
    val amount: Double
)

@Serializable
data class PaymentOperationResponseDto(
    val transactionId: String,
    val orderId: String,
    val amount: Double,
    val status: String,
    val timestamp: String
)

