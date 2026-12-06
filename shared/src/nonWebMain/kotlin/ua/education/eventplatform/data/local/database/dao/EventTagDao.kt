package ua.education.eventplatform.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ua.education.eventplatform.data.local.database.entity.EventTagEntity

@Dao
interface EventTagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tag: EventTagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tags: List<EventTagEntity>)

    @Update
    suspend fun update(tag: EventTagEntity)

    @Query("DELETE FROM event_tags WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM event_tags WHERE eventId = :eventId")
    suspend fun deleteByEventId(eventId: Long)

    @Query("SELECT * FROM event_tags")
    fun observeAll(): Flow<List<EventTagEntity>>
}
