package ua.education.eventplatform.data.utils

import ua.education.eventplatform.data.catalog.model.CatalogItemDto
import ua.education.eventplatform.data.catalog.model.EventResponseDto
import ua.education.eventplatform.data.catalog.model.EventsPageDto
import ua.education.eventplatform.data.catalog.model.VenueResponseDto
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.EventsPage

fun VenueResponseDto.toDomain(): EventVenue {
    return EventVenue(
        name = name,
        address = address,
        city = city,
        country = country,
        capacity = capacity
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

fun EventsPageDto.toDomain(): EventsPage {
    return EventsPage(
        items = items.map { it.toDomain() },
        page = page,
        pageSize = pageSize,
        totalCount = totalCount,
        hasMore = hasMore
    )
}
