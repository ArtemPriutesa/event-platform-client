package ua.education.eventplatform.data.ticketing

import ua.education.eventplatform.data.ticketing.model.ChangePriceRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateReservationRequestDto
import ua.education.eventplatform.data.ticketing.model.CreateTicketTypeRequestDto
import ua.education.eventplatform.data.ticketing.model.PagedResultDto
import ua.education.eventplatform.data.ticketing.model.ReservationContactRequestDto
import ua.education.eventplatform.data.ticketing.model.ReservationItemRequestDto
import ua.education.eventplatform.data.ticketing.model.ReservationItemResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationSummaryDto
import ua.education.eventplatform.data.ticketing.model.TicketResponseDto
import ua.education.eventplatform.data.ticketing.model.TicketTypeResponseDto
import ua.education.eventplatform.data.ticketing.model.UpdateReservationRequestDto
import ua.education.eventplatform.data.ticketing.service.TicketingService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.domain.model.CreateReservationPayload
import ua.education.eventplatform.domain.model.CreateTicketTypePayload
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.IssuedTicket
import ua.education.eventplatform.domain.model.ReservationContact
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.model.ReservationItemDetails
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.TicketTypesPage
import ua.education.eventplatform.domain.model.TicketValidationOutcome
import ua.education.eventplatform.domain.repository.TicketingRepository

class TicketingRepositoryImpl(
    private val service: TicketingService
) : TicketingRepository {

    override suspend fun getTicketTypes(
        eventPublicId: String?,
        page: Int,
        pageSize: Int,
        search: String?,
        minPrice: Double?,
        maxPrice: Double?,
        sortBy: String,
        sortDir: String
    ): Result<TicketTypesPage> {
        return service.getTicketTypes(
            eventPublicId = eventPublicId,
            page = page,
            pageSize = pageSize,
            search = search,
            minPrice = minPrice,
            maxPrice = maxPrice,
            sortBy = sortBy,
            sortDir = sortDir
        ).map { it.toDomain() }
    }

    override suspend fun getTicketTypeById(id: Long): Result<EventTicketType> {
        return service.getTicketTypeById(id).map { it.toDomain() }
    }

    override suspend fun createTicketType(payload: CreateTicketTypePayload): Result<EventTicketType> {
        val dto = CreateTicketTypeRequestDto(
            eventPublicId = payload.eventPublicId.trim(),
            eventTitleSnapshot = payload.eventTitleSnapshot.trim(),
            name = payload.name.trim(),
            description = payload.description?.trim()?.takeIf { it.isNotBlank() },
            price = payload.price,
            currency = payload.currency.trim().uppercase(),
            totalQuantity = payload.totalQuantity
        )
        return service.createTicketType(dto).map { it.toDomain() }
    }

    override suspend fun changeTicketTypePrice(id: Long, price: Double): Result<Unit> {
        return service.changeTicketTypePrice(id, ChangePriceRequestDto(price = price))
    }

    override suspend fun getReservations(): Result<List<ReservationSummary>> {
        return service.getReservations().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getReservationById(id: Long): Result<ReservationDetails> {
        return service.getReservationById(id).map { it.toDomain() }
    }

    override suspend fun createReservation(payload: CreateReservationPayload): Result<ReservationDetails> {
        val dto = CreateReservationRequestDto(
            userPublicId = payload.userPublicId.trim(),
            contact = ReservationContactRequestDto(
                name = payload.contact.name.trim(),
                email = payload.contact.email.trim(),
                notes = payload.contact.notes?.trim()?.takeIf { it.isNotBlank() }
            ),
            items = payload.items.map {
                ReservationItemRequestDto(
                    ticketTypeId = it.ticketTypeId,
                    quantity = it.quantity
                )
            }
        )
        return service.createReservation(dto).map { it.toDomain() }
    }

    override suspend fun updateReservationNote(id: Long, note: String?): Result<Unit> {
        return service.updateReservationNote(
            id = id,
            request = UpdateReservationRequestDto(note = note?.trim()?.takeIf { it.isNotBlank() })
        )
    }

    override suspend fun confirmReservation(id: Long): Result<Unit> {
        return service.confirmReservation(id)
    }

    override suspend fun cancelReservation(id: Long): Result<Unit> {
        return service.cancelReservation(id)
    }

    override suspend fun deleteReservation(id: Long): Result<Unit> {
        return service.deleteReservation(id)
    }

    override suspend fun useTicket(ticketPublicId: String): TicketValidationOutcome {
        return service.useTicket(ticketPublicId)
    }
}

internal fun TicketTypeResponseDto.toDomain(): EventTicketType = EventTicketType(
    id = id,
    eventPublicId = eventPublicId,
    eventTitleSnapshot = eventTitleSnapshot,
    name = name,
    description = description,
    price = price,
    currency = currency,
    totalQuantity = totalQuantity,
    reservedQuantity = reservedQuantity,
    soldQuantity = soldQuantity,
    availableQuantity = availableQuantity
)

internal fun PagedResultDto<TicketTypeResponseDto>.toDomain(): TicketTypesPage = TicketTypesPage(
    items = items.map { it.toDomain() },
    totalCount = totalCount,
    page = page,
    pageSize = pageSize,
    hasNext = hasNext
)

internal fun ReservationSummaryDto.toDomain(): ReservationSummary = ReservationSummary(
    id = id,
    publicId = publicId,
    userPublicId = userPublicId,
    status = status,
    expiresAt = expiresAt
)

internal fun TicketResponseDto.toDomain(): IssuedTicket = IssuedTicket(
    publicId = publicId,
    status = status,
    issuedAt = issuedAt,
    usedAt = usedAt
)

internal fun ReservationItemResponseDto.toDomain(): ReservationItemDetails = ReservationItemDetails(
    ticketTypeId = ticketTypeId,
    eventPublicId = eventPublicId,
    eventTitleSnapshot = eventTitleSnapshot,
    ticketTypeNameSnapshot = ticketTypeNameSnapshot,
    unitPrice = unitPrice,
    quantity = quantity,
    tickets = tickets.map { it.toDomain() }
)

internal fun ReservationResponseDto.toDomain(): ReservationDetails = ReservationDetails(
    id = id,
    publicId = publicId,
    userPublicId = userPublicId,
    status = status,
    expiresAt = expiresAt,
    contact = details?.let {
        ReservationContact(
            name = it.contactNameSnapshot,
            email = it.contactEmailSnapshot,
            notes = it.notes
        )
    },
    items = items.map { it.toDomain() }
)
