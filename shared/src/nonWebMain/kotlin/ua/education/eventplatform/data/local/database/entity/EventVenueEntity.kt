package ua.education.eventplatform.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey


@Entity(
    tableName = "event_venues",
    foreignKeys = [
        ForeignKey(
            entity = ReservationEntity::class,
            parentColumns = ["eventId"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EventVenueEntity(
    @PrimaryKey
    val eventId: Long,
    val name: String,
    val address: String,
    val city: String,
    val capacity: Int
)
