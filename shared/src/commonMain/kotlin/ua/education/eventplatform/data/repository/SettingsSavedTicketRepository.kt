package ua.education.eventplatform.data.repository

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.SavedTicketVenue
import ua.education.eventplatform.domain.repository.SavedTicketRepository
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class SettingsSavedTicketRepository(
    private val settings: Settings
) : SavedTicketRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(SavedTicket.serializer())

    private val savedTicketsFlow = MutableStateFlow(loadTickets())

    override fun observeSavedTickets(): Flow<List<SavedTicket>> = savedTicketsFlow.asStateFlow()

    override fun observeSavedEventIds(): Flow<Set<Long>> {
        return savedTicketsFlow.map { list -> list.map { it.eventId }.toSet() }
    }

    override suspend fun getSavedTicketByCode(ticketCode: String): SavedTicket? {
        return savedTicketsFlow.value.firstOrNull { it.ticketCode == ticketCode }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun saveEventAsTicket(event: CatalogEvent) {
        val shortPublic = event.publicId.replace("-", "").take(6).uppercase()
        val ticketCode = if (shortPublic.isNotBlank()) "TKT-${event.id}-$shortPublic" else "TKT-${event.id}"
        val ticket = SavedTicket(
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
            ticketCode = ticketCode,
            ticketTypeName = "Standard",
            savedAtEpochMillis = Clock.System.now().toEpochMilliseconds(),
            venue = event.venue?.let { venue ->
                SavedTicketVenue(
                    name = venue.name,
                    address = venue.address,
                    city = venue.city,
                    country = venue.country,
                    capacity = venue.capacity,
                    capacityTier = when {
                        venue.capacity >= 500 -> "Large"
                        venue.capacity >= 150 -> "Medium"
                        else -> "Small"
                    }
                )
            },
            tags = event.tags
        )
        val updated = listOf(ticket) + savedTicketsFlow.value.filterNot { it.eventId == event.id }
        persistTickets(updated)
    }

    override suspend fun deleteSavedTicket(eventId: Long) {
        val updated = savedTicketsFlow.value.filterNot { it.eventId == eventId }
        persistTickets(updated)
    }

    override suspend fun toggleSavedTicket(event: CatalogEvent): Boolean {
        val exists = savedTicketsFlow.value.any { it.eventId == event.id }
        return if (exists) {
            deleteSavedTicket(event.id)
            false
        } else {
            saveEventAsTicket(event)
            true
        }
    }

    private fun loadTickets(): List<SavedTicket> {
        val raw = settings.getStringOrNull(KEY_SAVED_TICKETS) ?: return emptyList()
        return runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
    }

    private fun persistTickets(tickets: List<SavedTicket>) {
        savedTicketsFlow.value = tickets
        settings.putString(KEY_SAVED_TICKETS, json.encodeToString(serializer, tickets))
    }

    companion object {
        private const val KEY_SAVED_TICKETS = "saved_tickets_v1"
    }
}
