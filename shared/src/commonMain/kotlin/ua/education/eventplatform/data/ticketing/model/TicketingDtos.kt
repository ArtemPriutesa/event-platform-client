package ua.education.eventplatform.data.ticketing.model

import kotlinx.serialization.Serializable

@Serializable
data class PagedResultDto<T>(
    val items: List<T> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)

@Serializable
data class TicketTypeResponseDto(
    val id: Long,
    val eventPublicId: String,
    val eventTitleSnapshot: String = "",
    val name: String,
    val description: String? = null,
    val price: Double,
    val currency: String = "UAH",
    val totalQuantity: Int = 0,
    val reservedQuantity: Int = 0,
    val soldQuantity: Int = 0,
    val availableQuantity: Int = 0
)

@Serializable
data class CreateTicketTypeRequestDto(
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val name: String,
    val description: String? = null,
    val price: Double,
    val currency: String = "UAH",
    val totalQuantity: Int
)

@Serializable
data class ChangePriceRequestDto(
    val price: Double
)

@Serializable
data class ReservationSummaryDto(
    val id: Long,
    val publicId: String,
    val userPublicId: String,
    val status: String,
    val expiresAt: String
)

@Serializable
data class ReservationDetailsResponseDto(
    val contactNameSnapshot: String = "",
    val contactEmailSnapshot: String = "",
    val notes: String? = null
)

@Serializable
data class TicketResponseDto(
    val publicId: String,
    val status: String,
    val issuedAt: String,
    val usedAt: String? = null
)

@Serializable
data class ReservationItemResponseDto(
    val ticketTypeId: Long,
    val eventPublicId: String,
    val eventTitleSnapshot: String = "",
    val ticketTypeNameSnapshot: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Int = 0,
    val tickets: List<TicketResponseDto> = emptyList()
)

@Serializable
data class ReservationResponseDto(
    val id: Long,
    val publicId: String,
    val userPublicId: String,
    val status: String,
    val expiresAt: String,
    val details: ReservationDetailsResponseDto? = null,
    val items: List<ReservationItemResponseDto> = emptyList()
)

@Serializable
data class ReservationContactRequestDto(
    val name: String,
    val email: String,
    val notes: String? = null
)

@Serializable
data class ReservationItemRequestDto(
    val ticketTypeId: Long,
    val quantity: Int
)

@Serializable
data class CreateReservationRequestDto(
    val userPublicId: String,
    val contact: ReservationContactRequestDto,
    val items: List<ReservationItemRequestDto>
)

@Serializable
data class UpdateReservationRequestDto(
    val note: String? = null
)
