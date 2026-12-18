package com.dongian.app.ui.journal

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dongian.app.data.local.PinnedWidgetQuote
import com.dongian.app.data.local.UserPreferencesStore
import com.dongian.app.data.repository.ContentRepository
import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import com.dongian.app.domain.model.ThemeMode
import com.dongian.app.domain.model.UnknotEntry
import com.dongian.app.widget.DailyLineWidget
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JournalUiState(
    val practiceDays: Int = 0,
    val unknots: List<UnknotEntry> = emptyList(),
    val savedPhilosophies: List<PhilosophyItem> = emptyList(),
    val savedDrills: List<SimplificationDrill> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val anchorBoldEnabled: Boolean = true,
    val pinnedWidgetQuote: PinnedWidgetQuote? = null
)

class JournalViewModel(
    private val contentRepository: ContentRepository,
    private val journalRepository: JournalRepository,
    private val preferencesStore: UserPreferencesStore
) : ViewModel() {

    private val allPhilosophies = contentRepository.getPhilosophies().associateBy { it.id }
    private val allDrills = contentRepository.getDrills().associateBy { it.id }

    private val prefsFlow = combine(
        preferencesStore.themeMode,
        preferencesStore.anchorBoldEnabled,
        preferencesStore.pinnedWidgetQuote
    ) { theme, bold, pinned -> Triple(theme, bold, pinned) }

    val uiState: StateFlow<JournalUiState> = combine(
        journalRepository.observePracticeDayCount(),
        journalRepository.observeUnknots(),
        journalRepository.observeBookmarkedIds(BookmarkType.PHILOSOPHY),
        journalRepository.observeBookmarkedIds(BookmarkType.DRILL),
        prefsFlow
    ) { days, unknots, savedPhilIds, savedDrillIds, (themeMode, anchorBold, pinnedQuote) ->
        JournalUiState(
            practiceDays = days,
            unknots = unknots,
            savedPhilosophies = savedPhilIds.mapNotNull { allPhilosophies[it] },
            savedDrills = savedDrillIds.mapNotNull { allDrills[it] },
            themeMode = themeMode,
            anchorBoldEnabled = anchorBold,
            pinnedWidgetQuote = pinnedQuote
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JournalUiState()
    )

    fun toggleUnknotResolved(entry: UnknotEntry) {
        viewModelScope.launch {
            journalRepository.setUnknotResolved(entry.id, !entry.isResolved)
        }
    }

    fun deleteUnknot(id: Long) {
        viewModelScope.launch {
            journalRepository.deleteUnknot(id)
        }
    }

    fun removePhilosophyBookmark(id: String) {
        viewModelScope.launch {
            journalRepository.toggleBookmark(id, BookmarkType.PHILOSOPHY)
        }
    }

    fun removeDrillBookmark(id: String) {
        viewModelScope.launch {
            journalRepository.toggleBookmark(id, BookmarkType.DRILL)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesStore.setThemeMode(mode)
        }
    }

    fun setAnchorBoldEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setAnchorBoldEnabled(enabled)
        }
    }

    fun clearWidgetPin(context: Context) {
        viewModelScope.launch {
            preferencesStore.clearWidgetPin()
            DailyLineWidget.refreshAll(context)
        }
    }

    companion object {
        fun factory(
            contentRepository: ContentRepository,
            journalRepository: JournalRepository,
            preferencesStore: UserPreferencesStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JournalViewModel(contentRepository, journalRepository, preferencesStore) as T
            }
        }
    }
}
