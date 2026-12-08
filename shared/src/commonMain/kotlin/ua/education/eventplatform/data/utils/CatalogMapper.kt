package ua.education.eventplatform.data.utils

import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.CreateEventRequestDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.catalog.model.UpdateEventRequestDto
import ua.education.eventplatform.data.catalog.model.VenueRequestDto
import ua.education.eventplatform.data.catalog.model.VenueResponseDto
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.CatalogOrganizer
import ua.education.eventplatform.domain.model.CatalogTag
import ua.education.eventplatform.domain.model.CreateEventPayload
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.model.UpdateEventPayload

fun VenueResponseDto.toDomain(): EventVenue {
    return EventVenue(
        name = name,
        address = address,
        city = city,
        country = country,
        capacity = capacity
    )
}

fun EventVenue.toRequestDto(): VenueRequestDto {
    return VenueRequestDto(
        name = name.trim(),
        address = address.trim(),
        city = city.trim(),
        country = country.trim(),
        capacity = capacity
    )
}

fun CreateEventPayload.toRequestDto(): CreateEventRequestDto {
    return CreateEventRequestDto(
        organizerId = organizerId,
        categoryId = categoryId,
        title = title.trim(),
        description = description?.trim()?.takeIf { it.isNotBlank() },
        startsAt = startsAt.trim(),
        endsAt = endsAt.trim(),
        venue = venue.toRequestDto()
    )
}

fun UpdateEventPayload.toRequestDto(): UpdateEventRequestDto {
    return UpdateEventRequestDto(
        categoryId = categoryId,
        title = title.trim(),
        description = description?.trim()?.takeIf { it.isNotBlank() },
        startsAt = startsAt.trim(),
        endsAt = endsAt.trim(),
        venue = venue.toRequestDto()
    )
}

fun EventResponseDto.toDomain(): CatalogEvent {
    return CatalogEvent(
        id = id,
        publicId = publicId,
        organizerId = organizerId,
        organizerName = organizerName,
        categoryId = categoryId,
        categoryName = categoryName,
        title = title,
        description = description,
        startsAt = startsAt,
        endsAt = endsAt,
        status = status,
        venue = venue?.toDomain(),
        tags = tags
    )
}

fun CatalogItemDto.toDomain(): CatalogCategory {
    return CatalogCategory(
        id = id,
        name = name,
        description = description
    )
}

fun CatalogItemDto.toOrganizerDomain(): CatalogOrganizer {
    return CatalogOrganizer(
        id = id,
        name = name
    )
}

fun CatalogItemDto.toTagDomain(): CatalogTag {
    return CatalogTag(
        id = id,
        name = name
    )
}

fun EventsPageDto.toDomain(): EventsPage {
    return EventsPage(
        items = items.map { it.toDomain() },
        page = page,
        pageSize = pageSize,
        totalCount = totalCount,
        hasMore = hasMore
    )
}
