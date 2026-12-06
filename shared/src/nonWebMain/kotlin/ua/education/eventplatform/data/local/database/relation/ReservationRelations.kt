package ua.education.eventplatform.data.local.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import ua.education.eventplatform.data.local.database.entity.EventTagEntity
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity
import ua.education.eventplatform.data.local.database.entity.ReservationEntity

/**
 * Зв'язок 1:1 — збережене бронювання/квиток та локація події.
 */
data class ReservationWithVenue(
    @Embedded
    val reservation: ReservationEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val venue: EventVenueEntity?
)

/**
 * Зв'язок 1:N — збережене бронювання/квиток та список тегів події.
 */
data class ReservationWithTags(
    @Embedded
    val reservation: ReservationEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val tags: List<EventTagEntity>
)

/**
 * Повна модель зі зв'язками 1:1 (venue) та 1:N (tags) для відображення збереженого квитка.
 */
data class ReservationWithDetails(
    @Embedded
    val reservation: ReservationEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val venue: EventVenueEntity?,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val tags: List<EventTagEntity>
)
