package ua.education.eventplatform.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Локація події (зв'язок 1:1 з [ReservationEntity]).
 *
 * Версія 4:
 * - Стовпець `address` розділено на `street` і `building`;
 * - Додано `country` (з `VenueResponseDto`) та `capacityTier` (Small / Medium / Large);
 * - Додано індекс на `city`.
 */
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
