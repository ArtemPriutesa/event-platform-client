package ua.education.eventplatform.data.ticketing.service

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import ua.education.eventplatform.data.ticketing.model.ChangePriceRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateReservationRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateTicketTypeRequestDto
import ua.education.eventplatform.data.ticketing.model.PagedResultDto
import ua.education.eventplatform.data.ticketing.model.ReservationResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationSummaryDto
import ua.education.eventplatform.data.ticketing.model.TicketTypeResponseDto
import ua.education.eventplatform.data.ticketing.model.UpdateReservationRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.formatApiError
import ua.education.eventplatform.data.utils.safeRequest
import ua.education.eventplatform.domain.model.TicketValidationOutcome

private val GUID_REGEX = Regex(
    "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
)

class KtorTicketingService(
    private val httpClient: HttpClient
) : TicketingService {

    override suspend fun getTicketTypes(
        eventPublicId: String?,
        page: Int,
        pageSize: Int,
        search: String?,
        minPrice: Double?,
        maxPrice: Double?,
        sortBy: String,
        sortDir: String
    ): Result<PagedResultDto<TicketTypeResponseDto>> {
        return httpClient.safeRequest {
            get("api/ticket-types") {
                parameter("page", page.coerceAtLeast(1))
                parameter("pageSize", pageSize.coerceIn(1, 100))
                if (!eventPublicId.isNullOrBlank()) parameter("eventPublicId", eventPublicId)
                if (!search.isNullOrBlank()) parameter("search", search)
                minPrice?.let { parameter("minPrice", it) }
                maxPrice?.let { parameter("maxPrice", it) }
                parameter("sortBy", sortBy)
                parameter("sortDir", sortDir)
            }
        }
    }

    override suspend fun getTicketTypeById(id: Long): Result<TicketTypeResponseDto> {
        return httpClient.safeRequest {
            get("api/ticket-types/$id")
        }
    }

    override suspend fun createTicketType(request: CreateTicketTypeRequestDto): Result<TicketTypeResponseDto> {
        return httpClient.safeRequest {
            post("api/ticket-types") {
                setBody(request)
            }
        }
    }

    override suspend fun changeTicketTypePrice(id: Long, request: ChangePriceRequestDto): Result<Unit> {
        return httpClient.safeRequest {
            put("api/ticket-types/$id/price") {
                setBody(request)
            }
        }
    }

    override suspend fun getReservations(): Result<List<ReservationSummaryDto>> {
        return httpClient.safeRequest {
            get("api/reservations")
        }
    }

    override suspend fun getReservationById(id: Long): Result<ReservationResponseDto> {
        return httpClient.safeRequest {
            get("api/reservations/$id")
        }
    }

    override suspend fun createReservation(request: CreateReservationRequestDto): Result<ReservationResponseDto> {
        return httpClient.safeRequest {
            post("api/reservations") {
                setBody(request)
            }
        }
    }

    override suspend fun updateReservationNote(id: Long, request: UpdateReservationRequestDto): Result<Unit> {
        return httpClient.safeRequest {
            put("api/reservations/$id") {
                setBody(request)
            }
        }
    }

    override suspend fun confirmReservation(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            post("api/reservations/$id/confirm")
        }
    }

    override suspend fun cancelReservation(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            post("api/reservations/$id/cancel")
        }
    }

    override suspend fun deleteReservation(id: Long): Result<Unit> {
        return httpClient.safeRequest {
            delete("api/reservations/$id")
        }
    }

    override suspend fun useTicket(ticketPublicId: String): TicketValidationOutcome {
        val cleaned = ticketPublicId.trim()
        if (!GUID_REGEX.matches(cleaned)) {
            return TicketValidationOutcome.InvalidInput(
                ticketPublicId = cleaned,
                message = "Код квитка має бути у форматі UUID (наприклад, 550e8400-e29b-41d4-a716-446655440000)."
            )
        }

        return try {
            val response = httpClient.post("api/tickets/$cleaned/use")
            when (response.status.value) {
                in 200..299 -> TicketValidationOutcome.Validated(cleaned)
                409 -> TicketValidationOutcome.AlreadyUsed(
                    ticketPublicId = cleaned,
                    message = formatApiError(409, response.bodyAsText())
                )
                404 -> TicketValidationOutcome.NotFound(
                    ticketPublicId = cleaned,
                    message = formatApiError(404, response.bodyAsText())
                )
                400 -> TicketValidationOutcome.InvalidInput(
                    ticketPublicId = cleaned,
                    message = formatApiError(400, response.bodyAsText())
                )
                else -> TicketValidationOutcome.Failure(
                    ticketPublicId = cleaned,
                    message = formatApiError(response.status.value, response.bodyAsText())
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            TicketValidationOutcome.Failure(
                ticketPublicId = cleaned,
                message = "Помилка мережі: ${e.message ?: "Невідома помилка"}"
            )
        }
    }
}
