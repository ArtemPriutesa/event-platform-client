package ua.education.eventplatform.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.data.local.database.entity.ReservationEntity
import ua.education.eventplatform.data.local.database.relation.ReservationWithDetails
import ua.education.eventplatform.data.local.database.relation.ReservationWithTags
import ua.education.eventplatform.data.local.database.relation.ReservationWithVenue

@Dao
interface ReservationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reservation: ReservationEntity)

    @Update
    suspend fun update(reservation: ReservationEntity)

    @Delete
    suspend fun delete(reservation: ReservationEntity)

    @Query("DELETE FROM reservations WHERE eventId = :eventId")
    suspend fun deleteById(eventId: Long)

    @Query("SELECT * FROM reservations ORDER BY savedAtEpochMillis DESC")
    fun observeAll(): Flow<List<ReservationEntity>>

    @Query("SELECT eventId FROM reservations")
    fun observeSavedEventIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM reservations WHERE eventId = :eventId)")
    suspend fun existsById(eventId: Long): Boolean

    @Transaction
    @Query("SELECT * FROM reservations ORDER BY savedAtEpochMillis DESC")
    fun observeReservationsWithVenue(): Flow<List<ReservationWithVenue>>

    @Transaction
    @Query("SELECT * FROM reservations ORDER BY savedAtEpochMillis DESC")
    fun observeReservationsWithTags(): Flow<List<ReservationWithTags>>

    @Transaction
    @Query("SELECT * FROM reservations ORDER BY savedAtEpochMillis DESC")
    fun observeReservationsWithDetails(): Flow<List<ReservationWithDetails>>

    @Transaction
    @Query("SELECT * FROM reservations WHERE ticketCode = :ticketCode LIMIT 1")
    suspend fun getReservationWithDetailsByCode(ticketCode: String): ReservationWithDetails?
}
