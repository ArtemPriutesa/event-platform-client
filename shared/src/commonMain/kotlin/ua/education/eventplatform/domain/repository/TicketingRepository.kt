package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CreateReservationPayload
import ua.education.eventplatform.domain.model.CreateTicketTypePayload
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.TicketTypesPage
import ua.education.eventplatform.domain.model.TicketValidationOutcome

interface TicketingRepository {
    suspend fun getTicketTypes(
        eventPublicId: String? = null,
        page: Int = 1,
        pageSize: Int = 50,
        search: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortBy: String = "name",
        sortDir: String = "asc"
    ): Result<TicketTypesPage>

    suspend fun getTicketTypeById(id: Long): Result<EventTicketType>

    suspend fun createTicketType(payload: CreateTicketTypePayload): Result<EventTicketType>

    suspend fun changeTicketTypePrice(id: Long, price: Double): Result<Unit>

    suspend fun getReservations(): Result<List<ReservationSummary>>

    suspend fun getReservationById(id: Long): Result<ReservationDetails>

    suspend fun createReservation(payload: CreateReservationPayload): Result<ReservationDetails>

    suspend fun updateReservationNote(id: Long, note: String?): Result<Unit>

    suspend fun confirmReservation(id: Long): Result<Unit>

    suspend fun cancelReservation(id: Long): Result<Unit>

    suspend fun deleteReservation(id: Long): Result<Unit>

    suspend fun useTicket(ticketPublicId: String): TicketValidationOutcome
}
