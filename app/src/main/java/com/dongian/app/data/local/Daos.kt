package com.dongian.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UnknotDao {
    @Query("SELECT * FROM unknot_entries ORDER BY isResolved ASC, createdAtMillis DESC")
    fun observeAll(): Flow<List<UnknotEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: UnknotEntryEntity): Long

    @Query("UPDATE unknot_entries SET isResolved = :resolved WHERE id = :id")
    suspend fun setResolved(id: Long, resolved: Boolean)

    @Query("DELETE FROM unknot_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DrillCompletionDao {
    @Query("SELECT * FROM drill_completions ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<DrillCompletionEntity>>

    @Query("SELECT COUNT(DISTINCT dateIso) FROM drill_completions")
    fun observeDistinctDayCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: DrillCompletionEntity)
}

@Dao
interface BookmarkDao {
    @Query("SELECT itemId FROM bookmarks WHERE itemType = :type ORDER BY savedAtMillis DESC")
    fun observeIdsByType(type: String): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE itemId = :itemId AND itemType = :type)")
    suspend fun exists(itemId: String, type: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemId = :itemId AND itemType = :type")
    suspend fun delete(itemId: String, type: String)
}
