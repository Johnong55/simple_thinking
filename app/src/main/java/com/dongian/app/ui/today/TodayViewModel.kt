package com.dongian.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dongian.app.data.repository.ContentRepository
import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

data class TodayUiState(
    val dateLabel: String = "",
    val practiceDays: Int = 0,
    val drill: SimplificationDrill? = null,
    val drillMentalModel: MentalModel? = null,
    val statementAnswers: Map<Int, Boolean> = emptyMap(),
    val userSummary: String = "",
    val isAnswerRevealed: Boolean = false,
    val isDrillCompleted: Boolean = false,
    val isDrillBookmarked: Boolean = false,
    val philosophy: PhilosophyItem? = null,
    val isPhilosophyBookmarked: Boolean = false,
    val tryTodayChecked: Boolean = false
)

class TodayViewModel(
    private val contentRepository: ContentRepository,
    private val journalRepository: JournalRepository,
    private val today: LocalDate = LocalDate.now()
) : ViewModel() {

    private data class LocalDraft(
        val drillOffset: Int = 0,
        val philosophyOffset: Int = 0,
        val statementAnswers: Map<Int, Boolean> = emptyMap(),
        val userSummary: String = "",
        val isAnswerRevealed: Boolean = false,
        val completedDrillIds: Set<String> = emptySet(),
        val tryTodayCheckedIds: Set<String> = emptySet()
    )

    private val draft = MutableStateFlow(LocalDraft())

    val uiState: StateFlow<TodayUiState> = combine(
        draft,
        journalRepository.observePracticeDayCount(),
        journalRepository.observeBookmarkedIds(BookmarkType.PHILOSOPHY),
        journalRepository.observeBookmarkedIds(BookmarkType.DRILL),
        journalRepository.observeDrillCompletions()
    ) { local, dayCount, savedPhilIds, savedDrillIds, completions ->
        val drill = contentRepository.getDrillForDate(today, local.drillOffset)
        val model = drill?.let { contentRepository.getMentalModelById(it.mentalModelId) }
        val phil = contentRepository.getPhilosophyForDate(today, local.philosophyOffset)
        val todayIso = today.toString()
        val alreadyDoneToday = drill != null && (
            drill.id in local.completedDrillIds ||
                completions.any { it.drillId == drill.id && it.dateIso == todayIso }
            )

        TodayUiState(
            dateLabel = formatVietnameseDate(today),
            practiceDays = dayCount,
            drill = drill,
            drillMentalModel = model,
            statementAnswers = local.statementAnswers,
            userSummary = local.userSummary,
            isAnswerRevealed = local.isAnswerRevealed || alreadyDoneToday,
            isDrillCompleted = alreadyDoneToday,
            isDrillBookmarked = drill != null && drill.id in savedDrillIds,
            philosophy = phil,
            isPhilosophyBookmarked = phil != null && phil.id in savedPhilIds,
            tryTodayChecked = phil != null && phil.id in local.tryTodayCheckedIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(dateLabel = formatVietnameseDate(today))
    )

    fun answerStatement(index: Int, userSaysFact: Boolean) {
        draft.update { state ->
            state.copy(statementAnswers = state.statementAnswers + (index to userSaysFact))
        }
    }

    fun updateUserSummary(text: String) {
        draft.update { it.copy(userSummary = text) }
    }

    fun revealAnswer() {
        draft.update { it.copy(isAnswerRevealed = true) }
    }

    fun completeCurrentDrill() {
        val currentDrill = uiState.value.drill ?: return
        val summary = draft.value.userSummary
        draft.update {
            it.copy(
                isAnswerRevealed = true,
                completedDrillIds = it.completedDrillIds + currentDrill.id
            )
        }
        viewModelScope.launch {
            journalRepository.recordDrillCompletion(
                drillId = currentDrill.id,
                userSummary = summary,
                date = today
            )
        }
    }

    fun nextDrill() {
        draft.update {
            it.copy(
                drillOffset = it.drillOffset + 1,
                statementAnswers = emptyMap(),
                userSummary = "",
                isAnswerRevealed = false
            )
        }
    }

    fun nextPhilosophy() {
        draft.update { it.copy(philosophyOffset = it.philosophyOffset + 1) }
    }

    fun toggleTryToday() {
        val philId = uiState.value.philosophy?.id ?: return
        draft.update { state ->
            val updated = if (philId in state.tryTodayCheckedIds) {
                state.tryTodayCheckedIds - philId
            } else {
                state.tryTodayCheckedIds + philId
            }
            state.copy(tryTodayCheckedIds = updated)
        }
    }

    fun toggleDrillBookmark() {
        val drillId = uiState.value.drill?.id ?: return
        viewModelScope.launch {
            journalRepository.toggleBookmark(drillId, BookmarkType.DRILL)
        }
    }

    fun togglePhilosophyBookmark() {
        val philId = uiState.value.philosophy?.id ?: return
        viewModelScope.launch {
            journalRepository.toggleBookmark(philId, BookmarkType.PHILOSOPHY)
        }
    }

    companion object {
        fun formatVietnameseDate(date: LocalDate): String {
            val dayName = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "Thứ Hai"
                DayOfWeek.TUESDAY -> "Thứ Ba"
                DayOfWeek.WEDNESDAY -> "Thứ Tư"
                DayOfWeek.THURSDAY -> "Thứ Năm"
                DayOfWeek.FRIDAY -> "Thứ Sáu"
                DayOfWeek.SATURDAY -> "Thứ Bảy"
                DayOfWeek.SUNDAY -> "Chủ Nhật"
            }
            return "$dayName, ${date.dayOfMonth}/${date.monthValue}"
        }

        fun factory(
            contentRepository: ContentRepository,
            journalRepository: JournalRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TodayViewModel(contentRepository, journalRepository) as T
            }
        }
    }
}
