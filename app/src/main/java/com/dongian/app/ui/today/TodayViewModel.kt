package com.dongian.app.ui.today

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dongian.app.data.local.PinnedWidgetQuote
import com.dongian.app.data.local.UserPreferencesStore
import com.dongian.app.data.repository.ContentRepository
import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import com.dongian.app.widget.DailyLineWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.random.Random

data class TodayUiState(
    val dateLabel: String = "",
    val practiceDays: Int = 0,
    val drill: SimplificationDrill? = null,
    val drillMentalModel: MentalModel? = null,
    val isDrillCompleted: Boolean = false,
    val isDrillBookmarked: Boolean = false,
    val philosophy: PhilosophyItem? = null,
    val isPhilosophyBookmarked: Boolean = false,
    val tryTodayChecked: Boolean = false,
    val anchorBoldEnabled: Boolean = true,
    val pinnedWidgetQuote: PinnedWidgetQuote? = null
)

class TodayViewModel(
    private val contentRepository: ContentRepository,
    private val journalRepository: JournalRepository,
    private val preferencesStore: UserPreferencesStore,
    private val today: LocalDate = LocalDate.now()
) : ViewModel() {

    private data class LocalDraft(
        val drillOffset: Int = 0,
        val philosophyOffset: Int = 0,
        val completedDrillIds: Set<String> = emptySet(),
        val tryTodayCheckedIds: Set<String> = emptySet()
    )

    private val draft = MutableStateFlow(LocalDraft())

    private val prefsFlow = combine(
        preferencesStore.anchorBoldEnabled,
        preferencesStore.pinnedWidgetQuote
    ) { bold, pinned -> bold to pinned }

    val uiState: StateFlow<TodayUiState> = combine(
        draft,
        journalRepository.observePracticeDayCount(),
        journalRepository.observeBookmarkedIds(BookmarkType.PHILOSOPHY),
        journalRepository.observeBookmarkedIds(BookmarkType.DRILL),
        journalRepository.observeDrillCompletions(),
        prefsFlow
    ) { values ->
        val local = values[0] as LocalDraft
        val dayCount = values[1] as Int
        @Suppress("UNCHECKED_CAST")
        val savedPhilIds = values[2] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val savedDrillIds = values[3] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val completions = values[4] as List<com.dongian.app.domain.model.DrillCompletion>
        @Suppress("UNCHECKED_CAST")
        val prefsPair = values[5] as Pair<Boolean, PinnedWidgetQuote?>
        val (anchorBold, pinnedQuote) = prefsPair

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
            isDrillCompleted = alreadyDoneToday,
            isDrillBookmarked = drill != null && drill.id in savedDrillIds,
            philosophy = phil,
            isPhilosophyBookmarked = phil != null && phil.id in savedPhilIds,
            tryTodayChecked = phil != null && phil.id in local.tryTodayCheckedIds,
            anchorBoldEnabled = anchorBold,
            pinnedWidgetQuote = pinnedQuote
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(dateLabel = formatVietnameseDate(today))
    )

    fun completeCurrentDrill(userSummary: String) {
        val currentDrill = uiState.value.drill ?: return
        draft.update {
            it.copy(completedDrillIds = it.completedDrillIds + currentDrill.id)
        }
        viewModelScope.launch {
            journalRepository.recordDrillCompletion(
                drillId = currentDrill.id,
                userSummary = userSummary,
                date = today
            )
        }
    }

    fun nextDrill() {
        draft.update { it.copy(drillOffset = it.drillOffset + 1) }
    }

    fun nextPhilosophy() {
        draft.update { it.copy(philosophyOffset = it.philosophyOffset + 1) }
    }

    /** Picks a random fresh drill or philosophy and returns true if drill, false if philosophy. */
    fun pickRandomSurprise(): Boolean {
        val pickDrill = Random.nextBoolean()
        if (pickDrill) {
            val total = contentRepository.getDrills().size.coerceAtLeast(1)
            val jump = Random.nextInt(1, total)
            draft.update { it.copy(drillOffset = it.drillOffset + jump) }
        } else {
            val total = contentRepository.getPhilosophies().size.coerceAtLeast(1)
            val jump = Random.nextInt(1, total)
            draft.update { it.copy(philosophyOffset = it.philosophyOffset + jump) }
        }
        return pickDrill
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

    fun toggleAnchorBold() {
        val next = !uiState.value.anchorBoldEnabled
        viewModelScope.launch {
            preferencesStore.setAnchorBoldEnabled(next)
        }
    }

    fun pinToWidget(context: Context, title: String, line: String) {
        viewModelScope.launch {
            preferencesStore.pinToWidget(title, line)
            DailyLineWidget.refreshAll(context)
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
            journalRepository: JournalRepository,
            preferencesStore: UserPreferencesStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TodayViewModel(contentRepository, journalRepository, preferencesStore) as T
            }
        }
    }
}
