package com.dongian.app.ui.unknot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.domain.model.OneYearImportance
import com.dongian.app.domain.model.UnknotEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnknotUiState(
    val step: Int = 0, // 0..3 for the 4 steps, 4 = finished summary
    val messyText: String = "",
    val coreFact: String = "",
    val selectedLetGo: Set<String> = emptySet(),
    val friendAdvice: String = "",
    val oneYearImportance: OneYearImportance = OneYearImportance.FORGOTTEN,
    val tinyStep: String = "",
    val savedEntry: UnknotEntry? = null
) {
    val progress: Float
        get() = when (step) {
            0 -> 0.1f
            1 -> 0.38f
            2 -> 0.65f
            3 -> 0.88f
            else -> 1f
        }

    val canGoNext: Boolean
        get() = when (step) {
            0 -> messyText.isNotBlank()
            1 -> coreFact.isNotBlank()
            2 -> true
            3 -> tinyStep.isNotBlank()
            else -> true
        }
}

class UnknotViewModel(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnknotUiState())
    val uiState: StateFlow<UnknotUiState> = _uiState.asStateFlow()

    val quickTopicStarters = listOf(
        "Quá nhiều việc cùng lúc",
        "Khó từ chối lời nhờ",
        "Lo chuyện chưa xảy ra",
        "Bực chuyện người khác",
        "Phân vân không biết chọn gì"
    )

    val outOfControlChips = listOf(
        "Người ta nghĩ gì",
        "Chuyện đã qua rồi",
        "Muốn mọi thứ hoàn hảo",
        "Kết quả chưa tới",
        "Ý kiến người ngoài",
        "Cách người khác phản ứng"
    )

    fun updateMessyText(value: String) {
        _uiState.update { it.copy(messyText = value) }
    }

    fun applyQuickTopic(topic: String) {
        _uiState.update { state ->
            val updated = if (state.messyText.isBlank()) {
                "$topic: "
            } else if (state.messyText.contains(topic)) {
                state.messyText
            } else {
                "${state.messyText.trimEnd()}\n$topic: "
            }
            state.copy(messyText = updated)
        }
    }

    fun updateCoreFact(value: String) {
        _uiState.update { it.copy(coreFact = value) }
    }

    fun toggleLetGo(item: String) {
        _uiState.update { state ->
            val next = if (item in state.selectedLetGo) {
                state.selectedLetGo - item
            } else {
                state.selectedLetGo + item
            }
            state.copy(selectedLetGo = next)
        }
    }

    fun updateFriendAdvice(value: String) {
        _uiState.update { it.copy(friendAdvice = value) }
    }

    fun selectOneYearImportance(value: OneYearImportance) {
        _uiState.update { it.copy(oneYearImportance = value) }
    }

    fun updateTinyStep(value: String) {
        _uiState.update { it.copy(tinyStep = value) }
    }

    fun nextStep() {
        val current = _uiState.value
        if (!current.canGoNext) return
        if (current.step < 3) {
            _uiState.update { it.copy(step = it.step + 1) }
        } else {
            finishAndSave()
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.step in 1..3) state.copy(step = state.step - 1) else state
        }
    }

    fun finishAndSave() {
        val current = _uiState.value
        if (current.coreFact.isBlank() || current.tinyStep.isBlank()) return

        val entry = UnknotEntry(
            createdAtMillis = System.currentTimeMillis(),
            messyText = current.messyText.trim(),
            coreFact = current.coreFact.trim(),
            letGoItems = current.selectedLetGo.toList(),
            friendAdvice = current.friendAdvice.trim(),
            oneYearImportance = current.oneYearImportance,
            tinyStep = current.tinyStep.trim(),
            isResolved = false
        )

        viewModelScope.launch {
            val id = journalRepository.saveUnknot(entry)
            _uiState.update {
                it.copy(
                    step = 4,
                    savedEntry = entry.copy(id = id)
                )
            }
        }
    }

    fun reset() {
        _uiState.value = UnknotUiState()
    }

    companion object {
        fun factory(journalRepository: JournalRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UnknotViewModel(journalRepository) as T
                }
            }
    }
}
