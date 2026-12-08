package ua.education.eventplatform.data.local.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import ua.education.eventplatform.data.local.database.entity.EventTagEntity
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity
import ua.education.eventplatform.data.local.database.entity.ReservationEntity

data class ReservationWithVenue(
    @Embedded
    val reservation: ReservationEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val venue: EventVenueEntity?
)

data class ReservationWithTags(
    @Embedded
    val reservation: ReservationEntity,
    @Relation(
        parentColumn = "eventId",
        entityColumn = "eventId"
    )
    val tags: List<EventTagEntity>
)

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
