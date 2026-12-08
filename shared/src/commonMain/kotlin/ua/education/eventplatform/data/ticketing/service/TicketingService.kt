package ua.education.eventplatform.data.ticketing.service

import ua.education.eventplatform.data.ticketing.model.ChangePriceRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateReservationRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateTicketTypeRequestDto
import ua.education.eventplatform.data.ticketing.model.PagedResultDto
import ua.education.eventplatform.data.ticketing.model.ReservationResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationSummaryDto
import ua.education.eventplatform.data.ticketing.model.TicketTypeResponseDto
import ua.education.eventplatform.data.ticketing.model.UpdateReservationRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.TicketValidationOutcome

interface TicketingService {
    suspend fun getTicketTypes(
        eventPublicId: String? = null,
        page: Int = 1,
        pageSize: Int = 50,
        search: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortBy: String = "name",
        sortDir: String = "asc"
    ): Result<PagedResultDto<TicketTypeResponseDto>>

    suspend fun getTicketTypeById(id: Long): Result<TicketTypeResponseDto>

    suspend fun createTicketType(request: CreateTicketTypeRequestDto): Result<TicketTypeResponseDto>

    suspend fun changeTicketTypePrice(id: Long, request: ChangePriceRequestDto): Result<Unit>

    suspend fun getReservations(): Result<List<ReservationSummaryDto>>

    suspend fun getReservationById(id: Long): Result<ReservationResponseDto>

    suspend fun createReservation(request: CreateReservationRequestDto): Result<ReservationResponseDto>

    suspend fun updateReservationNote(id: Long, request: UpdateReservationRequestDto): Result<Unit>

    suspend fun confirmReservation(id: Long): Result<Unit>

    suspend fun cancelReservation(id: Long): Result<Unit>

    suspend fun deleteReservation(id: Long): Result<Unit>

    suspend fun useTicket(ticketPublicId: String): TicketValidationOutcome
}
