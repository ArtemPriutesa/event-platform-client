package ua.education.eventplatform.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.data.local.database.entity.EventVenueEntity

@Dao
interface EventVenueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(venue: EventVenueEntity)

    @Update
    suspend fun update(venue: EventVenueEntity)

    @Query("DELETE FROM event_venues WHERE eventId = :eventId")
    suspend fun deleteById(eventId: Long)

    @Query("SELECT * FROM event_venues")
    fun observeAll(): Flow<List<EventVenueEntity>>
}
