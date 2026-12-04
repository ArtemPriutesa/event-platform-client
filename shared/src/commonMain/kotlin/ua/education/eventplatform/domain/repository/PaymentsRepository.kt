package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.PaymentOperation
import ua.education.eventplatform.domain.model.PaymentRecord

interface PaymentsRepository {
    suspend fun getPayments(): Result<List<PaymentRecord>>
    suspend fun processPayment(orderId: String, amount: Double, currency: String): Result<PaymentOperation>
    suspend fun refundPayment(transactionId: String, orderId: String, amount: Double): Result<PaymentOperation>
}
