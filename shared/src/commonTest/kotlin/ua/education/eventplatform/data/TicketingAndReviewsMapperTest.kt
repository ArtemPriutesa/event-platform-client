package ua.education.eventplatform.data

import ua.education.eventplatform.data.reviews.model.ReviewCommentResponseDto
import ua.education.eventplatform.data.reviews.model.ReviewResponseDto
import ua.education.eventplatform.data.reviews.toDomain
import ua.education.eventplatform.data.ticketing.model.PagedResultDto
import ua.education.eventplatform.data.ticketing.model.ReservationDetailsResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationItemResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationResponseDto
import ua.education.eventplatform.data.ticketing.model.ReservationSummaryDto
import ua.education.eventplatform.data.ticketing.model.TicketResponseDto
import ua.education.eventplatform.data.ticketing.model.TicketTypeResponseDto
import ua.education.eventplatform.data.ticketing.toDomain
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.formatMoney
import ua.education.eventplatform.presentation.utils.localizedEventStatus
import ua.education.eventplatform.presentation.utils.localizedReservationStatus
import ua.education.eventplatform.presentation.utils.localizedTicketStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TicketingAndReviewsMapperTest {

    @Test
    fun reservationDtoMapsTotalsAndTicketsAccurately() {
        val dto = ReservationResponseDto(
            id = 42L,
            publicId = "11111111-1111-1111-1111-111111111111",
            userPublicId = "22222222-2222-2222-2222-222222222222",
            status = "Confirmed",
            expiresAt = "2026-12-20T12:00:00Z",
            details = ReservationDetailsResponseDto(
                contactNameSnapshot = "Іван Петренко",
                contactEmailSnapshot = "ivan@example.com",
                notes = "Біля сцени"
            ),
            items = listOf(
                ReservationItemResponseDto(
                    ticketTypeId = 10L,
                    eventPublicId = "33333333-3333-3333-3333-333333333333",
                    eventTitleSnapshot = "Kyiv Tech Summit",
                    ticketTypeNameSnapshot = "VIP Pass",
                    unitPrice = 1250.5,
                    quantity = 2,
                    tickets = listOf(
                        TicketResponseDto("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", "Valid", "2026-12-06T10:00:00Z"),
                        TicketResponseDto("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", "Used", "2026-12-06T10:00:00Z", "2026-12-06T15:00:00Z")
                    )
                )
            )
        )

        val domain = dto.toDomain()
        assertEquals(42L, domain.id)
        assertEquals(2501.0, domain.totalAmount)
        assertEquals(2, domain.totalTicketsCount)
        val contact = assertNotNull(domain.contact)
        assertEquals("Іван Петренко", contact.name)
        assertEquals(2, domain.items.first().tickets.size)
        assertEquals("Used", domain.items.first().tickets[1].status)
    }

    @Test
    fun ticketTypesPagedResultMapsCorrectly() {
        val paged = PagedResultDto(
            items = listOf(
                TicketTypeResponseDto(
                    id = 5L,
                    eventPublicId = "33333333-3333-3333-3333-333333333333",
                    eventTitleSnapshot = "Concert",
                    name = "Standard",
                    price = 500.0,
                    currency = "UAH",
                    totalQuantity = 100,
                    reservedQuantity = 10,
                    soldQuantity = 30,
                    availableQuantity = 60
                )
            ),
            totalCount = 1,
            page = 1,
            pageSize = 20,
            totalPages = 1,
            hasNext = false,
            hasPrevious = false
        )

        val domain = paged.toDomain()
        assertEquals(1, domain.items.size)
        assertEquals(60, domain.items.first().availableQuantity)
        assertEquals("UAH", domain.items.first().currency)
    }

    @Test
    fun reviewDtoMapsCommentsAndVersion() {
        val dto = ReviewResponseDto(
            id = "507f1f77bcf86cd799439011",
            eventPublicId = "33333333-3333-3333-3333-333333333333",
            eventTitleSnapshot = "Concert",
            ticketPublicId = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
            userPublicId = "22222222-2222-2222-2222-222222222222",
            author = "Олена",
            rating = 5,
            text = "Чудова подія!",
            comments = listOf(
                ReviewCommentResponseDto(
                    author = "Організатор",
                    text = "Дякуємо!",
                    createdAt = "2026-12-06T12:00:00Z"
                )
            ),
            createdAt = "2026-12-06T11:00:00Z",
            updatedAt = "2026-12-06T11:00:00Z",
            version = 3L
        )

        val domain = dto.toDomain()
        assertEquals(5, domain.rating)
        assertEquals(3L, domain.version)
        assertEquals(1, domain.comments.size)
        assertTrue(domain.text.contains("Чудова"))
    }

    @Test
    fun formattingHelpersProduceCleanOutput() {
        assertEquals("20.12.2026, 10:00", formatIsoDateTime("2026-12-20T10:00:00Z"))
        assertEquals("850 ₴", formatMoney(850.0, "UAH"))
        assertEquals("99.50 $", formatMoney(99.5, "USD"))
        assertEquals("Опубліковано", localizedEventStatus("Published"))
        assertEquals("Очікує підтвердження", localizedReservationStatus("Held"))
        assertEquals("Використаний", localizedTicketStatus("Used"))
    }

    @Test
    fun reservationSummaryDtoMapsAllFields() {
        val dto = ReservationSummaryDto(
            id = 99L,
            publicId = "99999999-9999-9999-9999-999999999999",
            userPublicId = "22222222-2222-2222-2222-222222222222",
            status = "Held",
            expiresAt = "2026-12-25T15:00:00Z"
        )

        val domain = dto.toDomain()

        assertEquals(99L, domain.id)
        assertEquals("99999999-9999-9999-9999-999999999999", domain.publicId)
        assertEquals("22222222-2222-2222-2222-222222222222", domain.userPublicId)
        assertEquals("Held", domain.status)
        assertEquals("2026-12-25T15:00:00Z", domain.expiresAt)
    }

    @Test
    fun reservationDtoWithoutDetailsOrItemsProducesZeroTotalsAndNullContact() {
        val dto = ReservationResponseDto(
            id = 100L,
            publicId = "10101010-1010-1010-1010-101010101010",
            userPublicId = "22222222-2222-2222-2222-222222222222",
            status = "Cancelled",
            expiresAt = "2026-12-20T12:00:00Z",
            details = null,
            items = emptyList()
        )

        val domain = dto.toDomain()

        assertNull(domain.contact)
        assertEquals("2026-12-20T12:00:00Z", domain.expiresAt)
        assertEquals(0.0, domain.totalAmount)
        assertEquals(0, domain.totalTicketsCount)
        assertTrue(domain.items.isEmpty())
    }

    @Test
    fun reviewCommentDtoMapsOptionalAvatarUrl() {
        val dto = ReviewCommentResponseDto(
            author = "Модератор",
            avatarUrl = null,
            text = "Дякуємо за відгук!",
            createdAt = "2026-12-08T10:30:00Z"
        )

        val domain = dto.toDomain()

        assertEquals("Модератор", domain.author)
        assertNull(domain.avatarUrl)
        assertEquals("Дякуємо за відгук!", domain.text)
        assertEquals("2026-12-08T10:30:00Z", domain.createdAt)
    }
}
