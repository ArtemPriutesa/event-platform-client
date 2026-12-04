package ua.education.eventplatform.data.payments.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import ua.education.eventplatform.data.payments.model.PaymentDto
import ua.education.eventplatform.data.payments.model.PaymentOperationResponseDto
import ua.education.eventplatform.data.payments.model.ProcessPaymentRequestDto
import ua.education.eventplatform.data.payments.model.RefundPaymentRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.safeRequest

class PaymentsServiceImpl(
    private val httpClient: HttpClient
) : PaymentsService {

    override suspend fun getPayments(): Result<List<PaymentDto>> {
        return httpClient.safeRequest {
            get("api/payments")
        }
    }

    override suspend fun processPayment(request: ProcessPaymentRequestDto): Result<PaymentOperationResponseDto> {
        return httpClient.safeRequest {
            post("api/payments/process") {
                setBody(request)
            }
        }
    }

    override suspend fun refundPayment(request: RefundPaymentRequestDto): Result<PaymentOperationResponseDto> {
        return httpClient.safeRequest {
            post("api/payments/refund") {
                setBody(request)
            }
        }
    }
}