package ua.education.eventplatform.domain.model

data class PaymentRecord(
    val id: Long,
    val orderId: String,
    val amount: Double,
    val currency: String,
    val status: String,
    val createdAt: String
)

data class PaymentOperation(
    val transactionId: String,
    val orderId: String,
    val amount: Double,
    val status: String,
    val timestamp: String
)
