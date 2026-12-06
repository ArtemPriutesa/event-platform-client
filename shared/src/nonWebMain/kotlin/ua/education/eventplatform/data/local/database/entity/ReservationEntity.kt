package ua.education.eventplatform.data.local.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Основна сутність збереженого квитка/бронювання на подію каталогу (таблиця `reservations`).
 */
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
    val legacyReservationFlag: String? = null,
    @ColumnInfo(defaultValue = "General")
    val seatSection: String = "General"
)
