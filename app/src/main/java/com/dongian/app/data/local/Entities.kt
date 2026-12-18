package com.dongian.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.DrillCompletion
import com.dongian.app.domain.model.OneYearImportance
import com.dongian.app.domain.model.UnknotEntry

@Entity(tableName = "unknot_entries")
data class UnknotEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtMillis: Long,
    val messyText: String,
    val coreFact: String,
    val letGoSerialized: String,
    val friendAdvice: String,
    val oneYearImportanceName: String,
    val tinyStep: String,
    val isResolved: Boolean = false
)

@Entity(
    tableName = "drill_completions",
    indices = [Index(value = ["drillId", "dateIso"], unique = true)]
)
data class DrillCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drillId: String,
    val dateIso: String,
    val userSummary: String,
    val completedAtMillis: Long
)

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["itemId", "itemType"]
)
data class BookmarkEntity(
    val itemId: String,
    val itemType: String,
    val savedAtMillis: Long
)

private const val LET_GO_DELIMITER = "|||"

fun UnknotEntryEntity.toDomain(): UnknotEntry = UnknotEntry(
    id = id,
    createdAtMillis = createdAtMillis,
    messyText = messyText,
    coreFact = coreFact,
    letGoItems = if (letGoSerialized.isBlank()) emptyList() else letGoSerialized.split(LET_GO_DELIMITER),
    friendAdvice = friendAdvice,
    oneYearImportance = runCatching { OneYearImportance.valueOf(oneYearImportanceName) }
        .getOrDefault(OneYearImportance.SOMEWHAT),
    tinyStep = tinyStep,
    isResolved = isResolved
)

fun UnknotEntry.toEntity(): UnknotEntryEntity = UnknotEntryEntity(
    id = id,
    createdAtMillis = createdAtMillis,
    messyText = messyText,
    coreFact = coreFact,
    letGoSerialized = letGoItems.joinToString(LET_GO_DELIMITER),
    friendAdvice = friendAdvice,
    oneYearImportanceName = oneYearImportance.name,
    tinyStep = tinyStep,
    isResolved = isResolved
)

fun DrillCompletionEntity.toDomain(): DrillCompletion = DrillCompletion(
    id = id,
    drillId = drillId,
    dateIso = dateIso,
    userSummary = userSummary,
    completedAtMillis = completedAtMillis
)

fun BookmarkEntity.typeOrNull(): BookmarkType? =
    runCatching { BookmarkType.valueOf(itemType) }.getOrNull()
