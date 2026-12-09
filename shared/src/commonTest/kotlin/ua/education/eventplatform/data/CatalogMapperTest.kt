package ua.education.eventplatform.data

import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.catalog.model.VenueResponseDto
import ua.education.eventplatform.data.utils.toDomain
import ua.education.eventplatform.data.utils.toOrganizerDomain
import ua.education.eventplatform.data.utils.toRequestDto
import ua.education.eventplatform.data.utils.toTagDomain
import ua.education.eventplatform.domain.model.CreateEventPayload
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.UpdateEventPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogMapperTest {

    @Test
    fun venueResponseDtoMapsAllFieldsToDomain() {
        val dto = VenueResponseDto(
            name = "Stereo Plaza",
            address = "Valeriia Lobanovskoho Ave, 119",
            city = "Kyiv",
            country = "Ukraine",
            capacity = 5000
        )

        val domain = dto.toDomain()

        assertEquals("Stereo Plaza", domain.name)
        assertEquals("Valeriia Lobanovskoho Ave, 119", domain.address)
        assertEquals("Kyiv", domain.city)
        assertEquals("Ukraine", domain.country)
        assertEquals(5000, domain.capacity)
    }

    @Test
    fun eventVenueToRequestDtoTrimsWhitespaceFields() {
        val venue = EventVenue(
            name = "  Palace of Sports  ",
            address = "  Sportyvna Square, 1  ",
            city = " Kyiv ",
            country = " Ukraine ",
            capacity = 8000
        )

        val dto = venue.toRequestDto()

        assertEquals("Palace of Sports", dto.name)
        assertEquals("Sportyvna Square, 1", dto.address)
        assertEquals("Kyiv", dto.city)
        assertEquals("Ukraine", dto.country)
        assertEquals(8000, dto.capacity)
    }

    @Test
    fun createEventPayloadToRequestDtoTrimsValuesAndNullifiesBlankDescription() {
        val payloadWithBlankDesc = CreateEventPayload(
            organizerId = 10L,
            categoryId = 3L,
            title = "  Autumn Jazz Night  ",
            description = "   ",
            startsAt = " 2026-11-15T19:00:00Z ",
            endsAt = " 2026-11-15T22:00:00Z ",
            venue = EventVenue(" Club ", " Main St, 5 ", " Lviv ", " Ukraine ", 200)
        )

        val request = payloadWithBlankDesc.toRequestDto()

        assertEquals(10L, request.organizerId)
        assertEquals(3L, request.categoryId)
        assertEquals("Autumn Jazz Night", request.title)
        assertNull(request.description)
        assertEquals("2026-11-15T19:00:00Z", request.startsAt)
        assertEquals("2026-11-15T22:00:00Z", request.endsAt)
        assertEquals("Club", request.venue.name)
        assertEquals("Main St, 5", request.venue.address)
    }

    @Test
    fun updateEventPayloadToRequestDtoPreservesTrimmedNonBlankDescription() {
        val payload = UpdateEventPayload(
            categoryId = 4L,
            title = "  Updated Summit  ",
            description = "  Keynotes and workshops  ",
            startsAt = " 2026-12-01T10:00:00Z ",
            endsAt = " 2026-12-01T18:00:00Z ",
            venue = EventVenue(" Expo ", " Brovarskyi Ave, 15 ", " Kyiv ", " Ukraine ", 1500)
        )

        val request = payload.toRequestDto()

        assertEquals(4L, request.categoryId)
        assertEquals("Updated Summit", request.title)
        assertEquals("Keynotes and workshops", request.description)
        assertEquals("2026-12-01T10:00:00Z", request.startsAt)
        assertEquals("2026-12-01T18:00:00Z", request.endsAt)
        assertEquals("Expo", request.venue.name)
    }

    @Test
    fun eventResponseDtoMapsNestedVenueAndTags() {
        val dto = EventResponseDto(
            id = 77L,
            publicId = "77777777-7777-7777-7777-777777777777",
            organizerId = 5L,
            organizerName = "Kyiv Live",
            categoryId = 2L,
            categoryName = "Concerts",
            title = "Electronic Odyssey",
            description = "All-night live sets",
            startsAt = "2026-12-18T21:00:00Z",
            endsAt = "2026-12-19T04:00:00Z",
            status = "Published",
            venue = VenueResponseDto("Closer", "Nyzhnoiurkivska St, 31", "Kyiv", "Ukraine", 900),
            tags = listOf("Electronic", "Live")
        )

        val domain = dto.toDomain()

        assertEquals(77L, domain.id)
        assertEquals("77777777-7777-7777-7777-777777777777", domain.publicId)
        assertEquals("Kyiv Live", domain.organizerName)
        assertEquals("Concerts", domain.categoryName)
        assertEquals("Electronic Odyssey", domain.title)
        assertEquals("Published", domain.status)
        val venue = assertNotNull(domain.venue)
        assertEquals("Closer", venue.name)
        assertEquals(900, venue.capacity)
        assertEquals(listOf("Electronic", "Live"), domain.tags)
    }

    @Test
    fun eventResponseDtoWithoutVenueMapsVenueAsNull() {
        val dto = EventResponseDto(
            id = 88L,
            publicId = "88888888-8888-8888-8888-888888888888",
            organizerId = 1L,
            categoryId = 1L,
            title = "Online Tech Talk",
            startsAt = "2026-12-22T18:00:00Z",
            endsAt = "2026-12-22T20:00:00Z",
            venue = null
        )

        val domain = dto.toDomain()

        assertNull(domain.venue)
        assertNull(domain.description)
        assertTrue(domain.tags.isEmpty())
    }

    @Test
    fun catalogItemDtoMapsToCategoryOrganizerAndTag() {
        val item = CatalogItemDto(id = 12L, name = "Workshops", description = "Hands-on sessions")

        val category = item.toDomain()
        assertEquals(12L, category.id)
        assertEquals("Workshops", category.name)
        assertEquals("Hands-on sessions", category.description)

        val organizer = item.toOrganizerDomain()
        assertEquals(12L, organizer.id)
        assertEquals("Workshops", organizer.name)

        val tag = item.toTagDomain()
        assertEquals(12L, tag.id)
        assertEquals("Workshops", tag.name)
    }

    @Test
    fun eventsPageDtoMapsItemsAndPaginationMetadata() {
        val pageDto = EventsPageDto(
            items = listOf(
                EventResponseDto(
                    id = 1L,
                    publicId = "pub-1",
                    organizerId = 2L,
                    categoryId = 3L,
                    title = "Event One",
                    startsAt = "2026-12-10T18:00:00Z",
                    endsAt = "2026-12-10T20:00:00Z"
                ),
                EventResponseDto(
                    id = 2L,
                    publicId = "pub-2",
                    organizerId = 2L,
                    categoryId = 3L,
                    title = "Event Two",
                    startsAt = "2026-12-11T18:00:00Z",
                    endsAt = "2026-12-11T20:00:00Z"
                )
            ),
            page = 2,
            pageSize = 2,
            totalCount = 4,
            hasMore = false
        )

        val domain = pageDto.toDomain()

        assertEquals(2, domain.items.size)
        assertEquals("Event One", domain.items[0].title)
        assertEquals("Event Two", domain.items[1].title)
        assertEquals(2, domain.page)
        assertEquals(2, domain.pageSize)
        assertEquals(4, domain.totalCount)
        assertFalse(domain.hasMore)
    }
}
