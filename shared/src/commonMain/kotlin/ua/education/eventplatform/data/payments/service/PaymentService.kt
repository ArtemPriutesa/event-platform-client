package ua.education.eventplatform.data.payments.service

import ua.education.eventplatform.data.payments.model.PaymentDto
import ua.education.eventplatform.data.payments.model.PaymentOperationResponseDto
import ua.education.eventplatform.data.payments.model.ProcessPaymentRequestDto
import ua.education.eventplatform.data.payments.model.RefundPaymentRequestDto
import ua.education.eventplatform.data.utils.Result

interface PaymentsService {
    suspend fun getPayments(): Result<List<PaymentDto>>
    suspend fun processPayment(request: ProcessPaymentRequestDto):Result<PaymentOperationResponseDto>
    suspend fun refundPayment(request: RefundPaymentRequestDto): Result<PaymentOperationResponseDto>
}