package ua.education.eventplatform.data.local.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.education.eventplatform.data.local.database.entity.EventTagEntity
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity
import ua.education.eventplatform.data.local.database.entity.ReservationEntity
import ua.education.eventplatform.data.local.database.relation.ReservationWithDetails
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.SavedTicketVenue
import ua.education.eventplatform.domain.repository.SavedTicketRepository
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class RoomSavedTicketRepository(
    private val database: EventPlatformDatabase
) : SavedTicketRepository {

    private val reservationDao = database.reservationDao()
    private val eventVenueDao = database.eventVenueDao()
    private val eventTagDao = database.eventTagDao()

    override fun observeSavedTickets(): Flow<List<SavedTicket>> {
        return reservationDao.observeReservationsWithDetails().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeSavedEventIds(): Flow<Set<Long>> {
        return reservationDao.observeSavedEventIds().map { it.toSet() }
    }

    override suspend fun getSavedTicketByCode(ticketCode: String): SavedTicket? {
        return reservationDao.getReservationWithDetailsByCode(ticketCode)?.toDomain()
    }

    override suspend fun saveEventAsTicket(event: CatalogEvent) {
        val nowMillis = Clock.System.now().toEpochMilliseconds()
        val reservationEntity = ReservationEntity(
            eventId = event.id,
            eventPublicId = event.publicId,
            organizerId = event.organizerId,
            organizerName = event.organizerName,
            categoryId = event.categoryId,
            categoryName = event.categoryName,
            title = event.title,
            description = event.description,
            startsAt = event.startsAt,
            endsAt = event.endsAt,
            status = event.status.ifBlank { "Issued" },
            ticketCode = buildTicketCode(event),
            ticketTier = "Standard",
            savedAtEpochMillis = nowMillis
        )

        reservationDao.insert(reservationEntity)

        val venue = event.venue
        if (venue != null) {
            val (street, building) = splitAddress(venue.address)
            eventVenueDao.insert(
                EventVenueEntity(
                    eventId = event.id,
                    name = venue.name,
                    street = street,
                    building = building,
                    city = venue.city,
                    country = venue.country.ifBlank { "Ukraine" },
                    capacity = venue.capacity,
                    capacityTier = computeCapacityTier(venue.capacity)
                )
            )
        } else {
            eventVenueDao.deleteById(event.id)
        }

        eventTagDao.deleteByEventId(event.id)
        if (event.tags.isNotEmpty()) {
            eventTagDao.insertAll(
                event.tags.map { tag ->
                    EventTagEntity(
                        eventId = event.id,
                        tagName = tag
                    )
                }
            )
        }
    }

    override suspend fun deleteSavedTicket(eventId: Long) {
        reservationDao.deleteById(eventId)
    }

    override suspend fun toggleSavedTicket(event: CatalogEvent): Boolean {
        return if (reservationDao.existsById(event.id)) {
            deleteSavedTicket(event.id)
            false
        } else {
            saveEventAsTicket(event)
            true
        }
    }

    private fun ReservationWithDetails.toDomain(): SavedTicket {
        return SavedTicket(
            eventId = reservation.eventId,
            eventPublicId = reservation.eventPublicId,
            organizerId = reservation.organizerId,
            organizerName = reservation.organizerName,
            categoryId = reservation.categoryId,
            categoryName = reservation.categoryName,
            title = reservation.title,
            description = reservation.description,
            startsAt = reservation.startsAt,
            endsAt = reservation.endsAt,
            status = reservation.status,
            ticketCode = reservation.ticketCode,
            ticketTypeName = reservation.ticketTier,
            seatSection = reservation.seatSection,
            savedAtEpochMillis = reservation.savedAtEpochMillis,
            venue = venue?.let { v ->
                SavedTicketVenue(
                    name = v.name,
                    address = listOf(v.street, v.building).filter { it.isNotBlank() }.joinToString(", "),
                    city = v.city,
                    country = v.country,
                    capacity = v.capacity,
                    capacityTier = v.capacityTier
                )
            },
            tags = tags.map { it.tagName }
        )
    }

    private fun splitAddress(rawAddress: String): Pair<String, String> {
        val commaIndex = rawAddress.indexOf(',')
        return if (commaIndex >= 0) {
            rawAddress.substring(0, commaIndex).trim() to rawAddress.substring(commaIndex + 1).trim()
        } else {
            rawAddress.trim() to ""
        }
    }

    private fun computeCapacityTier(capacity: Int): String = when {
        capacity >= 500 -> "Large"
        capacity >= 150 -> "Medium"
        else -> "Small"
    }

    private fun buildTicketCode(event: CatalogEvent): String {
        val shortPublic = event.publicId.replace("-", "").take(6).uppercase()
        return if (shortPublic.isNotBlank()) {
            "TKT-${event.id}-$shortPublic"
        } else {
            "TKT-${event.id}"
        }
    }
}
