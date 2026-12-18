package com.dongian.app.data.repository

import com.dongian.app.data.local.BookmarkDao
import com.dongian.app.data.local.BookmarkEntity
import com.dongian.app.data.local.DrillCompletionDao
import com.dongian.app.data.local.DrillCompletionEntity
import com.dongian.app.data.local.UnknotDao
import com.dongian.app.data.local.toDomain
import com.dongian.app.data.local.toEntity
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.DrillCompletion
import com.dongian.app.domain.model.UnknotEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

interface JournalRepository {
    fun observeUnknots(): Flow<List<UnknotEntry>>
    suspend fun saveUnknot(entry: UnknotEntry): Long
    suspend fun setUnknotResolved(id: Long, resolved: Boolean)
    suspend fun deleteUnknot(id: Long)

    fun observeDrillCompletions(): Flow<List<DrillCompletion>>
    fun observePracticeDayCount(): Flow<Int>
    suspend fun recordDrillCompletion(drillId: String, userSummary: String, date: LocalDate = LocalDate.now())

    fun observeBookmarkedIds(type: BookmarkType): Flow<Set<String>>
    suspend fun toggleBookmark(itemId: String, type: BookmarkType)
}

class RoomJournalRepository(
    private val unknotDao: UnknotDao,
    private val drillCompletionDao: DrillCompletionDao,
    private val bookmarkDao: BookmarkDao
) : JournalRepository {

    override fun observeUnknots(): Flow<List<UnknotEntry>> =
        unknotDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveUnknot(entry: UnknotEntry): Long =
        unknotDao.insert(entry.toEntity())

    override suspend fun setUnknotResolved(id: Long, resolved: Boolean) =
        unknotDao.setResolved(id, resolved)

    override suspend fun deleteUnknot(id: Long) =
        unknotDao.deleteById(id)

    override fun observeDrillCompletions(): Flow<List<DrillCompletion>> =
        drillCompletionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observePracticeDayCount(): Flow<Int> =
        drillCompletionDao.observeDistinctDayCount()

    override suspend fun recordDrillCompletion(
        drillId: String,
        userSummary: String,
        date: LocalDate
    ) {
        drillCompletionDao.upsert(
            DrillCompletionEntity(
                drillId = drillId,
                dateIso = date.toString(),
                userSummary = userSummary.trim(),
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override fun observeBookmarkedIds(type: BookmarkType): Flow<Set<String>> =
        bookmarkDao.observeIdsByType(type.name).map { it.toSet() }

    override suspend fun toggleBookmark(itemId: String, type: BookmarkType) {
        if (bookmarkDao.exists(itemId, type.name)) {
            bookmarkDao.delete(itemId, type.name)
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    itemId = itemId,
                    itemType = type.name,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }
}
