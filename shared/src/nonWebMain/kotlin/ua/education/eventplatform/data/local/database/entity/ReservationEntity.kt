package ua.education.eventplatform.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey
    val eventId: Long,
    val eventPublicId: String,
    val organizerId: Long,
    val organizerName: String,
    val categoryId: Long,
    val categoryName: String,
    val title: String,
    val description: String?,
    val startsAt: String,
    val endsAt: String,
    val status: String,
    val ticketCode: String,
    val ticketTypeName: String = "Standard",
    val savedAtEpochMillis: Long,
    // Зайвий стовпець, доданий навмисно для подальшої міграції (ЛР №10)
    val legacyReservationFlag: String? = null
)
