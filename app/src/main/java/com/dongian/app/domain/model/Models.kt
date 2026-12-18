package com.dongian.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MentalModel(
    val id: String,
    val title: String,
    val aka: String,
    val shortDesc: String,
    val everydayExample: String,
    val whenToUse: String,
    val quickQuestion: String
)

@Serializable
data class DrillStatement(
    val text: String,
    val isFact: Boolean
)

@Serializable
data class SimplificationDrill(
    val id: String,
    val title: String,
    val category: String,
    val messyScenario: String,
    val statements: List<DrillStatement>,
    val mentalModelId: String,
    val simpleEssence: String,
    val oneLineTakeaway: String,
    val gentleHumorNote: String
)

@Serializable
data class PhilosophyItem(
    val id: String,
    val title: String,
    val tag: String,
    val story: String,
    val takeaway: String,
    val tryToday: String,
    val origin: String
)

enum class BookmarkType {
    PHILOSOPHY,
    DRILL
}

enum class OneYearImportance(val label: String) {
    FORGOTTEN("Quên luôn"),
    SOMEWHAT("Cũng hơi nhớ"),
    IMPORTANT("Rất quan trọng")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Theo máy"),
    LIGHT("Sáng"),
    DARK("Tối")
}

data class UnknotEntry(
    val id: Long = 0,
    val createdAtMillis: Long,
    val messyText: String,
    val coreFact: String,
    val letGoItems: List<String>,
    val friendAdvice: String,
    val oneYearImportance: OneYearImportance,
    val tinyStep: String,
    val isResolved: Boolean = false
)

data class DrillCompletion(
    val id: Long = 0,
    val drillId: String,
    val dateIso: String,
    val userSummary: String,
    val completedAtMillis: Long
)
