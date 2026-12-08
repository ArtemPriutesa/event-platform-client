package ua.education.eventplatform.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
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
    ],
    indices = [Index(value = ["city"])]
)
data class EventVenueEntity(
    @PrimaryKey
    val eventId: Long,
    val name: String,
    val street: String,
    val building: String,
    val city: String,
    val country: String,
    val capacity: Int,
    val capacityTier: String
)
