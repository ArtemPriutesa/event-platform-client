package ua.education.eventplatform.domain.model

data class EventTicketType(
    val id: Long,
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val name: String,
    val description: String?,
    val price: Double,
    val currency: String,
    val totalQuantity: Int,
    val reservedQuantity: Int,
    val soldQuantity: Int,
    val availableQuantity: Int
)

data class TicketTypesPage(
    val items: List<EventTicketType>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int,
    val hasNext: Boolean
)

data class CreateTicketTypePayload(
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val name: String,
    val description: String?,
    val price: Double,
    val currency: String = "UAH",
    val totalQuantity: Int
)

data class ReservationSummary(
    val id: Long,
    val publicId: String,
    val userPublicId: String,
    val status: String,
    val expiresAt: String
)

data class ReservationContact(
    val name: String,
    val email: String,
    val notes: String? = null
)

data class IssuedTicket(
    val publicId: String,
    val status: String,
    val issuedAt: String,
    val usedAt: String? = null
)

data class ReservationItemDetails(
    val ticketTypeId: Long,
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val ticketTypeNameSnapshot: String,
    val unitPrice: Double,
    val quantity: Int,
    val tickets: List<IssuedTicket>
)

data class ReservationDetails(
    val id: Long,
    val publicId: String,
    val userPublicId: String,
    val status: String,
    val expiresAt: String,
    val contact: ReservationContact?,
    val items: List<ReservationItemDetails>
) {
    val totalAmount: Double
        get() = items.sumOf { it.unitPrice * it.quantity }

    val totalTicketsCount: Int
        get() = items.sumOf { it.quantity }
}

data class CreateReservationItemPayload(
    val ticketTypeId: Long,
    val quantity: Int
)

data class CreateReservationPayload(
    val userPublicId: String,
    val contact: ReservationContact,
    val items: List<CreateReservationItemPayload>
)

sealed interface TicketValidationOutcome {
    data class Validated(val ticketPublicId: String) : TicketValidationOutcome
    data class AlreadyUsed(val ticketPublicId: String, val message: String) : TicketValidationOutcome
    data class NotFound(val ticketPublicId: String, val message: String) : TicketValidationOutcome
    data class InvalidInput(val ticketPublicId: String, val message: String) : TicketValidationOutcome
    data class Failure(val ticketPublicId: String, val message: String) : TicketValidationOutcome
}
