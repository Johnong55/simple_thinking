package com.dongian.app.ui.library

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

enum class LibraryTab(val label: String) {
    STORIES("Chuyện hay"),
    TIPS_AND_DRILLS("Mẹo & Tình huống")
}

data class LibraryUiState(
    val selectedTab: LibraryTab = LibraryTab.STORIES,
    val query: String = "",
    val selectedTag: String = "Tất cả",
    val onlySaved: Boolean = false,
    val availableTags: List<String> = emptyList(),
    val philosophies: List<PhilosophyItem> = emptyList(),
    val mentalModels: List<MentalModel> = emptyList(),
    val drills: List<SimplificationDrill> = emptyList(),
    val savedPhilosophyIds: Set<String> = emptySet(),
    val savedDrillIds: Set<String> = emptySet(),
    val anchorBoldEnabled: Boolean = true,
    val pinnedWidgetQuote: PinnedWidgetQuote? = null
)

class LibraryViewModel(
    private val contentRepository: ContentRepository,
    private val journalRepository: JournalRepository,
    private val preferencesStore: UserPreferencesStore
) : ViewModel() {

    private data class FilterState(
        val tab: LibraryTab = LibraryTab.STORIES,
        val query: String = "",
        val tag: String = "Tất cả",
        val onlySaved: Boolean = false
    )

    private val filterState = MutableStateFlow(FilterState())

    private val allPhilosophies = contentRepository.getPhilosophies()
    private val allMentalModels = contentRepository.getMentalModels()
    private val allDrills = contentRepository.getDrills()
    private val storyTags = listOf("Tất cả") + allPhilosophies.map { it.tag }.distinct()

    val uiState: StateFlow<LibraryUiState> = combine(
        filterState,
        journalRepository.observeBookmarkedIds(BookmarkType.PHILOSOPHY),
        journalRepository.observeBookmarkedIds(BookmarkType.DRILL),
        preferencesStore.anchorBoldEnabled,
        preferencesStore.pinnedWidgetQuote
    ) { filter, savedPhil, savedDrill, anchorBold, pinned ->
        val q = filter.query.trim().lowercase()

        val filteredStories = allPhilosophies.filter { item ->
            val matchTag = filter.tag == "Tất cả" || item.tag == filter.tag
            val matchSaved = !filter.onlySaved || item.id in savedPhil
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.story.lowercase().contains(q) ||
                item.takeaway.lowercase().contains(q)
            matchTag && matchSaved && matchQuery
        }

        val filteredModels = allMentalModels.filter { m ->
            q.isEmpty() ||
                m.title.lowercase().contains(q) ||
                m.shortDesc.lowercase().contains(q) ||
                m.everydayExample.lowercase().contains(q)
        }

        val filteredDrills = allDrills.filter { d ->
            val matchSaved = !filter.onlySaved || d.id in savedDrill
            val matchQuery = q.isEmpty() ||
                d.title.lowercase().contains(q) ||
                d.messyScenario.lowercase().contains(q) ||
                d.simpleEssence.lowercase().contains(q) ||
                d.category.lowercase().contains(q)
            matchSaved && matchQuery
        }

        LibraryUiState(
            selectedTab = filter.tab,
            query = filter.query,
            selectedTag = filter.tag,
            onlySaved = filter.onlySaved,
            availableTags = storyTags,
            philosophies = filteredStories,
            mentalModels = filteredModels,
            drills = filteredDrills,
            savedPhilosophyIds = savedPhil,
            savedDrillIds = savedDrill,
            anchorBoldEnabled = anchorBold,
            pinnedWidgetQuote = pinned
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(
            availableTags = storyTags,
            philosophies = allPhilosophies,
            mentalModels = allMentalModels,
            drills = allDrills
        )
    )

    fun selectTab(tab: LibraryTab) {
        filterState.update { it.copy(tab = tab) }
    }

    fun updateQuery(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun selectTag(tag: String) {
        filterState.update { it.copy(tag = tag) }
    }

    fun toggleOnlySaved() {
        filterState.update { it.copy(onlySaved = !it.onlySaved) }
    }

    fun togglePhilosophyBookmark(id: String) {
        viewModelScope.launch {
            journalRepository.toggleBookmark(id, BookmarkType.PHILOSOPHY)
        }
    }

    fun toggleDrillBookmark(id: String) {
        viewModelScope.launch {
            journalRepository.toggleBookmark(id, BookmarkType.DRILL)
        }
    }

    fun recordDrillDone(drillId: String, summary: String) {
        viewModelScope.launch {
            journalRepository.recordDrillCompletion(drillId, summary)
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

    fun randomPhilosophy(): PhilosophyItem? = allPhilosophies.randomOrNull()

    fun randomDrill(): SimplificationDrill? = allDrills.randomOrNull()

    fun mentalModelById(id: String): MentalModel? = contentRepository.getMentalModelById(id)

    companion object {
        fun factory(
            contentRepository: ContentRepository,
            journalRepository: JournalRepository,
            preferencesStore: UserPreferencesStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LibraryViewModel(contentRepository, journalRepository, preferencesStore) as T
            }
        }
    }
}
