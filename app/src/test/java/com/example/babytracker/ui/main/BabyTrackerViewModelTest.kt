package com.example.babytracker.ui.main

import com.example.babytracker.data.FakeAppPreferences
import com.example.babytracker.data.FakeBabyRepository
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.domain.HistoryFilter
import com.example.babytracker.domain.SCRUB_DEFAULT_ML
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BabyTrackerViewModelTest {

    private lateinit var repository: FakeBabyRepository
    private lateinit var prefs: FakeAppPreferences
    private lateinit var viewModel: BabyTrackerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        repository = FakeBabyRepository()
        prefs = FakeAppPreferences()
        viewModel = BabyTrackerViewModel(repository, prefs, backupManager = null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state defaults cleanly`() {
        assertEquals(Tab.LOG, viewModel.uiState.value.selectedTab)
        assertEquals(SCRUB_DEFAULT_ML, viewModel.uiState.value.scrubValueMl)
        assertEquals(FeedType.FORMULA, viewModel.uiState.value.selectedFeedType)
        assertNull(viewModel.uiState.value.sheetTarget)
    }

    @Test
    fun `tab changes including trends reflect in state`() = runTest {
        viewModel.onTabChange(Tab.HISTORY)
        assertEquals(Tab.HISTORY, viewModel.uiState.value.selectedTab)
        viewModel.onTabChange(Tab.TRENDS)
        assertEquals(Tab.TRENDS, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `scrub drag snaps and clamps to 10 to 500 and persists`() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.onScrubDrag(37f) // 60 + 37 -> 100
        testScheduler.advanceUntilIdle()
        assertEquals(100, viewModel.uiState.value.scrubValueMl)
        assertEquals(100, prefs.state.value.scrubValueMl)

        viewModel.onScrubDrag(9999f)
        testScheduler.advanceUntilIdle()
        assertEquals(500, viewModel.uiState.value.scrubValueMl)

        viewModel.onScrubDrag(-9999f)
        testScheduler.advanceUntilIdle()
        assertEquals(10, viewModel.uiState.value.scrubValueMl)
    }

    @Test
    fun `tap logs selected feed type and undo removes it`() = runTest {
        val events = mutableListOf<UndoSnackbar>()
        backgroundScope.launch { viewModel.undoSnackbarEvents.collect { events.add(it) } }

        viewModel.onSelectFeedType(FeedType.PUMPED)
        viewModel.onScrubDrag(60f) // 60 -> 120
        testScheduler.advanceUntilIdle()

        viewModel.onTapLogMilk(120)
        testScheduler.advanceUntilIdle()

        val saved = repository.observeFeeds().value.single()
        assertEquals(120, saved.amountMl)
        assertEquals(FeedType.PUMPED, saved.feedType)

        events.last().onUndo?.invoke()
        testScheduler.advanceUntilIdle()
        assertTrue(repository.observeFeeds().value.isEmpty())
    }

    @Test
    fun `diaper tap logs entry and undo removes it`() = runTest {
        val events = mutableListOf<UndoSnackbar>()
        backgroundScope.launch { viewModel.undoSnackbarEvents.collect { events.add(it) } }

        viewModel.onLogDiaper(DiaperType.BOTH, "Both")
        testScheduler.advanceUntilIdle()
        assertEquals(DiaperType.BOTH, repository.observeDiapers().value.single().type)

        events.last().onUndo?.invoke()
        testScheduler.advanceUntilIdle()
        assertTrue(repository.observeDiapers().value.isEmpty())
    }

    @Test
    fun `sleep toggle starts and stops active sleep session`() = runTest {
        viewModel.onToggleSleep()
        testScheduler.advanceUntilIdle()
        val active = repository.observeSleepSessions().value.single()
        assertTrue(active.isActive)

        viewModel.onToggleSleep()
        testScheduler.advanceUntilIdle()
        assertNotNull(repository.observeSleepSessions().value.single().endTimestamp)
    }

    @Test
    fun `breast timer tracks side switches and saves lastBreastSide`() = runTest {
        viewModel.onBreastSidePress(BreastSide.LEFT)
        testScheduler.advanceUntilIdle()
        assertNotNull(prefs.state.value.activeBreastTimer)
        assertEquals(BreastSide.LEFT, prefs.state.value.activeBreastTimer?.activeSide)

        viewModel.onBreastSidePress(BreastSide.RIGHT)
        testScheduler.advanceUntilIdle()
        assertEquals(BreastSide.RIGHT, prefs.state.value.activeBreastTimer?.activeSide)

        viewModel.onBreastDiscard()
        testScheduler.advanceUntilIdle()
        assertNull(prefs.state.value.activeBreastTimer)
    }

    @Test
    fun `delete from sheet emits undo that restores original feed`() = runTest {
        val events = mutableListOf<UndoSnackbar>()
        backgroundScope.launch { viewModel.undoSnackbarEvents.collect { events.add(it) } }

        viewModel.onTapLogMilk(80)
        testScheduler.advanceUntilIdle()
        val feed = repository.observeFeeds().value.single()
        events.clear()

        viewModel.onEntryTap(SheetTarget.Feed(feed))
        viewModel.onDeleteFromSheet()
        testScheduler.advanceUntilIdle()

        assertTrue(repository.observeFeeds().value.isEmpty())
        assertNull(viewModel.uiState.value.sheetTarget)

        events.single().onUndo?.invoke()
        testScheduler.advanceUntilIdle()
        assertEquals(feed.id, repository.observeFeeds().value.single().id)
    }

    @Test
    fun `history filter updates state`() = runTest {
        viewModel.onHistoryFilterChange(HistoryFilter.SLEEP)
        testScheduler.advanceUntilIdle()
        assertEquals(HistoryFilter.SLEEP, viewModel.uiState.value.historyFilter)
    }
}
