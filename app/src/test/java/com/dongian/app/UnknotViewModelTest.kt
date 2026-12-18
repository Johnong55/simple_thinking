package com.dongian.app

import com.dongian.app.data.repository.JournalRepository
import com.dongian.app.domain.model.BookmarkType
import com.dongian.app.domain.model.DrillCompletion
import com.dongian.app.domain.model.OneYearImportance
import com.dongian.app.domain.model.UnknotEntry
import com.dongian.app.ui.unknot.UnknotViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class UnknotViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun completesFourStepFlowAndPersistsEntry() = runTest {
        val fakeRepo = FakeJournalRepository()
        val vm = UnknotViewModel(fakeRepo)

        assertFalse(vm.uiState.value.canGoNext)

        vm.updateMessyText("Tuần này nhiều việc dồn quá không biết làm gì trước")
        assertTrue(vm.uiState.value.canGoNext)
        vm.nextStep()
        assertEquals(1, vm.uiState.value.step)

        vm.updateCoreFact("Mình có 3 việc gấp nhưng chỉ đủ giờ làm 2 việc")
        vm.toggleLetGo("Người ta nghĩ gì")
        vm.toggleLetGo("Muốn mọi thứ hoàn hảo")
        vm.nextStep()
        assertEquals(2, vm.uiState.value.step)

        vm.updateFriendAdvice("Làm 2 việc chính trước, việc kia xin dời 1 ngày")
        vm.selectOneYearImportance(OneYearImportance.FORGOTTEN)
        vm.nextStep()
        assertEquals(3, vm.uiState.value.step)

        vm.updateTinyStep("Nhắn báo sếp dời việc số 3 sang sáng mai")
        vm.nextStep()
        advanceUntilIdle()

        assertEquals(4, vm.uiState.value.step)
        assertNotNull(vm.uiState.value.savedEntry)
        assertEquals(1, fakeRepo.savedUnknots.size)
        assertEquals(2, fakeRepo.savedUnknots.first().letGoItems.size)
        assertEquals(OneYearImportance.FORGOTTEN, fakeRepo.savedUnknots.first().oneYearImportance)

        vm.reset()
        assertEquals(0, vm.uiState.value.step)
        assertEquals("", vm.uiState.value.messyText)
    }
}

private class FakeJournalRepository : JournalRepository {
    val savedUnknots = mutableListOf<UnknotEntry>()
    private var nextId = 1L

    override fun observeUnknots(): Flow<List<UnknotEntry>> = MutableStateFlow(savedUnknots)

    override suspend fun saveUnknot(entry: UnknotEntry): Long {
        val id = nextId++
        savedUnknots += entry.copy(id = id)
        return id
    }

    override suspend fun setUnknotResolved(id: Long, resolved: Boolean) = Unit
    override suspend fun deleteUnknot(id: Long) = Unit
    override fun observeDrillCompletions(): Flow<List<DrillCompletion>> = MutableStateFlow(emptyList())
    override fun observePracticeDayCount(): Flow<Int> = MutableStateFlow(0)
    override suspend fun recordDrillCompletion(drillId: String, userSummary: String, date: LocalDate) = Unit
    override fun observeBookmarkedIds(type: BookmarkType): Flow<Set<String>> = MutableStateFlow(emptySet())
    override suspend fun toggleBookmark(itemId: String, type: BookmarkType) = Unit
}
