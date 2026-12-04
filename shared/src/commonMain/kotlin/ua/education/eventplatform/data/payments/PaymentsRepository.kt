package ua.education.eventplatform.data.payments

import ua.education.eventplatform.data.payments.model.ProcessPaymentRequestDto
import ua.education.eventplatform.data.payments.model.RefundPaymentRequestDto
import ua.education.eventplatform.data.payments.service.PaymentsService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.domain.model.PaymentOperation
import ua.education.eventplatform.domain.model.PaymentRecord
import ua.education.eventplatform.domain.repository.PaymentsRepository

class PaymentsRepositoryImpl(
    private val service: PaymentsService
) : PaymentsRepository {

    override suspend fun getPayments(): Result<List<PaymentRecord>> {
        return service.getPayments().map { list ->
            list.map { dto ->
                PaymentRecord(
                    id = dto.id,
                    orderId = dto.orderId,
                    amount = dto.amount,
                    currency = dto.currency,
                    status = dto.status,
                    createdAt = dto.createdAt
                )
            }
        }
    }

    override suspend fun processPayment(
        orderId: String,
        amount: Double,
        currency: String
    ): Result<PaymentOperation> {
        return service.processPayment(
            ProcessPaymentRequestDto(
                orderId = orderId.trim(),
                amount = amount,
                currency = currency.trim().uppercase()
            )
        ).map { dto ->
            PaymentOperation(
                transactionId = dto.transactionId,
                orderId = dto.orderId,
                amount = dto.amount,
                status = dto.status,
                timestamp = dto.timestamp
            )
        }
    }

    override suspend fun refundPayment(
        transactionId: String,
        orderId: String,
        amount: Double
    ): Result<PaymentOperation> {
        return service.refundPayment(
            RefundPaymentRequestDto(
                transactionId = transactionId.trim(),
                orderId = orderId.trim(),
                amount = amount
            )
        ).map { dto ->
            PaymentOperation(
                transactionId = dto.transactionId,
                orderId = dto.orderId,
                amount = dto.amount,
                status = dto.status,
                timestamp = dto.timestamp
            )
        }
    }
}
