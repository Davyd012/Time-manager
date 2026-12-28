package no.timnor.app.features.root

import androidx.activity.ComponentActivity
import android.os.SystemClock
import android.view.MotionEvent
import android.view.InputDevice
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.data.persistence.TimnorDataSnapshot
import no.timnor.app.shared.data.persistence.TimnorPersistence
import no.timnor.app.shared.domain.time.utcEpochSecondsFromLocalDateTime
import no.timnor.app.shared.domain.work.workDayCopies
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.features.root.presentation.home.TimnorHomeScreen
import no.timnor.app.shared.features.root.presentation.projects.TimnorProjectsScreen
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class SharedWorkEntryTest {
    @Test
    fun projectShortcutOpensTodaysEntryWithTappedProjectAndSearchCanChangeIt() {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        val projects = listOf(StoredProject("", "First", 1), StoredProject("", "Second", 2))
        val model = TimnorHomeViewModel(WorkPersistence(yesterday, projects = projects), IdleStopwatch(), yesterday)
        composeRule.setContent {
            val state by model.state.collectAsState()
            TimnorTheme(darkTheme = false) { TimnorProjectsScreen(state, model) }
        }
        composeRule.waitUntil(5_000) { model.state.value.projects.size == 2 }
        composeRule.onNodeWithTag("project-hub-log-2").performClick()
        composeRule.runOnIdle {
            assertEquals(2, model.state.value.workProjectId)
            assertEquals(today.toString(), model.state.value.workDate)
            assertEquals(yesterday, model.state.value.selectedCalendarDate)
        }
        composeRule.onNodeWithTag("project-selector-2").assertIsSelected().performClick()
        composeRule.onNodeWithTag("work-project-search").performTextReplacement("First")
        composeRule.onNodeWithTag("project-search-1").performClick()
        composeRule.runOnIdle { assertEquals(1, model.state.value.workProjectId) }
        composeRule.onNodeWithTag("save-work").assertIsNotEnabled()
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun copyActionFollowsTheSelectedDayAndDisappearsAfterSaving() {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        val viewModel = TimnorHomeViewModel(WorkPersistence(yesterday), IdleStopwatch(), today)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        val copyButton = composeRule.onNodeWithTag("home-copy-hours")
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        copyButton.assertDoesNotExist()
        composeRule.runOnIdle { viewModel.selectCalendarDate(yesterday) }
        copyButton.assertIsDisplayed()
        val buttonBounds = copyButton.fetchSemanticsNode().boundsInRoot
        val entryBounds = composeRule.onNodeWithTag("work-entry-1").fetchSemanticsNode().boundsInRoot
        val homeBounds = composeRule.onNodeWithTag("home-calendar-gesture-surface").fetchSemanticsNode().boundsInRoot
        assertTrue(buttonBounds.top >= entryBounds.bottom)
        assertTrue(buttonBounds.bottom > homeBounds.bottom - buttonBounds.height)
        copyButton.performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.works.size == 2 }
        copyButton.assertDoesNotExist()
        composeRule.runOnIdle { viewModel.deleteWork(viewModel.state.value.works.single { it.id != 1 }) }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.size == 1 }
        copyButton.assertIsDisplayed()
    }

    @Test
    fun sharedWorkDeletionRequiresConfirmation() {
        val date = LocalDate(2026, 11, 10)
        val persistence = WorkPersistence(date)
        val viewModel = TimnorHomeViewModel(persistence, IdleStopwatch(), date,
            observeSharedWorkIds = { flowOf(setOf(1)) })
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() && 1 in viewModel.state.value.sharedWorkIds }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Slette registrering?").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").performClick()
        assertEquals(1, viewModel.state.value.works.size)
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Slett").performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isEmpty() }
        assertEquals(true, persistence.sharedDeletionConfirmed)
    }

    @Test
    fun existingWorkOpensEditorAndCanBeDeleted() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithText("Rediger timer").assertIsDisplayed()
        composeRule.onNodeWithTag("work-entry-sheet-drag-handle", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onAllNodesWithText("Avbryt").assertCountEquals(0)
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Fjern", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("delete-work")
            .assertWidthIsEqualTo(56.dp)
            .assertHeightIsEqualTo(56.dp)
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Slette registrering?").assertIsDisplayed()
        composeRule.onNodeWithText("Slett").performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isEmpty() }
        composeRule.onNodeWithTag("delete-work").assertDoesNotExist()
    }

    @Test
    fun compactNewEntryHeaderHasCloseAndOptionalHelp() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(EmptyPersistence(), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = true) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.onNodeWithText("Legg til timer").performClick()
        composeRule.onNodeWithTag("work-entry-header").assertIsDisplayed()
        composeRule.onNodeWithTag("work-entry-close").assertIsDisplayed()
        composeRule.onNodeWithTag("work-entry-help").performClick()
        composeRule.onNodeWithText("Velg prosjekt og dato. Legg inn varighet eller sluttid, og trykk Lagre.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Ferdig").performClick()
        composeRule.onNodeWithTag("save-work").assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithTag("work-entry-close").performScrollTo().performClick()
        composeRule.onNodeWithTag("work-entry-header").assertDoesNotExist()
    }

    @Test
    fun largeTextEditorKeepsSaveAndDeleteReachable() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                TimnorTheme(darkTheme = true) {
                    TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
                }
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-entry-close").assertIsDisplayed()
        composeRule.onNodeWithTag("work-start-time-picker-field").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("work-end-time-picker-field").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("save-work").assertIsDisplayed().assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Slette registrering?").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").performClick()
        assertEquals(1, viewModel.state.value.works.size)
    }

    @Test
    fun homeWorkRowShowsLegacyProjectMarker() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }

        composeRule.onNodeWithTag("work-entry-project-marker-1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun homeEmptyStateOpensEditorWithoutProjectsLikeLegacy() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(EmptyPersistence(), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }

        composeRule.onNodeWithText("Legg til timer").performClick()

        composeRule.onNodeWithText("Registrer timer").assertIsDisplayed()
    }

    @Test
    fun projectChoicesExposeSelectionAndKeepSelectedProjectVisible() {
        val date = LocalDate(2026, 11, 10)
        val projects = listOf(
            StoredProject(description = "", name = "Test", id = 1),
            StoredProject(description = "", name = "Second", id = 2),
        )
        val viewModel = TimnorHomeViewModel(
            WorkPersistence(date, projects = projects),
            IdleStopwatch(),
            date,
        )
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()

        composeRule.onNodeWithTag("project-selector-1")
            .assertIsSelected()
        composeRule.onNodeWithTag("project-selector-2")
            .assertIsNotSelected()
            .performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.workProjectId == 2 }
        composeRule.onNodeWithTag("project-selector-2").assertIsSelected()
    }

    @Test
    fun homeWorkRowShowsLegacyDurationLabel() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }

        composeRule.onNodeWithTag("work-entry-duration-1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun spreadsheetDialogForwardsSelectedYearMonthAndProjectSubset() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        var exported: Triple<Int, Int, Set<Int>?>? = null
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(
                    state = state,
                    viewModel = viewModel,
                    homeReselectionCount = 0,
                    onMonthView = {},
                    onExportSpreadsheet = { year, month, projects ->
                        exported = Triple(year, month, projects)
                    },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Eksporter Excel").performClick()
        composeRule.onNodeWithTag("month-export-header-icon").assertIsDisplayed()
        val expectedYear = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault()).year - 1
        composeRule.onNodeWithTag("month-export-previous-year").performClick()
        composeRule.onNodeWithTag("month-export-option-0").performClick()
        composeRule.onNodeWithTag("month-export-project-1").performClick()
        composeRule.onNodeWithText("Eksporter").performClick()

        assertEquals(Triple(expectedYear, 1, setOf(1)), exported)
        composeRule.onNodeWithTag("month-export-year").assertDoesNotExist()
    }

    @Test
    fun failedConfirmedDeleteKeepsEditorAndShowsStorageError() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date, failDelete = true), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-description").performScrollTo().performTextReplacement("unsaved draft")
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Slette registrering?").assertIsDisplayed()
        composeRule.onNodeWithText("Slett").performClick()

        composeRule.waitUntil(5_000) { viewModel.state.value.error != null }
        composeRule.onNodeWithTag("delete-work").assertIsDisplayed().assertIsDisplayed()
        composeRule.onNodeWithTag("work-entry-error").performScrollTo().assertIsDisplayed()
        assertEquals(1, viewModel.state.value.works.size)
        assertEquals("unsaved draft", viewModel.state.value.workDescription)
    }

    @Test
    fun closingChangedWorkCanKeepEditingOrDiscardWithoutSaving() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        val original = viewModel.state.value.works.single().description
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-description").performScrollTo().performTextReplacement("Not saved")
        composeRule.onNodeWithTag("work-entry-close").performScrollTo().performClick()
        composeRule.onNodeWithText("Fortsett å redigere").performClick()
        assertEquals("Not saved", viewModel.state.value.workDescription)
        composeRule.onNodeWithTag("work-entry-close").performScrollTo().performClick()
        composeRule.onNodeWithText("Forkast").performClick()
        composeRule.onNodeWithTag("save-work").assertDoesNotExist()
        assertEquals(original, viewModel.state.value.works.single().description)
    }

    @Test
    fun existingWorkChangesCanBeSaved() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-description").performScrollTo().performTextReplacement("Updated")
        composeRule.onNodeWithTag("save-work").assertIsDisplayed().performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.works.single().description == "Updated" }
        composeRule.onNodeWithTag("save-work").assertDoesNotExist()
    }

    @Test
    fun singleDatePickerAppliesSelectionBeforeDismissal() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-date-picker-field").performScrollTo().performClick()
        composeRule.onNodeWithText("OK").assertIsDisplayed()
        composeRule.onNodeWithText("Sunday, November 15, 2026", useUnmergedTree = true)
            .performClick()
            .assertIsSelected()

        composeRule.waitUntil(5_000) { viewModel.state.value.workDate == "2026-11-15" }
        composeRule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun startTimePickerOpensAtMidnightAndAppliesAfterConfirmation() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()

        composeRule.onNodeWithTag("work-start-time-picker-field").performScrollTo().performClick()
        assertEquals("07:00", viewModel.state.value.workStartTime)
        composeRule.onNodeWithText("Ferdig").performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.workStartTime == "00:00" }
    }

    @Test
    fun durationWheelsScrollWithoutMovingTheSheetAndApplyOnConfirmation() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-duration-picker-field").performScrollTo().performClick()
        composeRule.onNodeWithTag("duration-hours-wheel").performScrollTo().performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("duration-minutes-wheel").performScrollTo().performTouchInput { swipeUp() }

        assertEquals("1", viewModel.state.value.workHours)
        assertEquals("0", viewModel.state.value.workMinutes)
        composeRule.onNodeWithTag("duration-confirm").performClick()
        composeRule.waitUntil(5_000) {
            (viewModel.state.value.workHours.toIntOrNull() ?: 0) > 1 &&
                (viewModel.state.value.workMinutes.toIntOrNull() ?: 0) > 0
        }
        composeRule.onNodeWithTag("work-duration-picker-field").assertExists()
    }

    @Test
    fun durationManualEntryRejectsMoreThan24Hours() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-duration-picker-field").performScrollTo().performClick()
        composeRule.onNodeWithTag("duration-manual-toggle").performClick()
        composeRule.onNodeWithTag("duration-hours-input").performTextReplacement("25")
        composeRule.onNodeWithTag("duration-confirm").assertIsNotEnabled()
        composeRule.onNodeWithTag("duration-hours-input").performTextReplacement("24")
        composeRule.onNodeWithTag("duration-minutes-input").performTextReplacement("1")
        composeRule.onNodeWithTag("duration-confirm").assertIsNotEnabled()
        composeRule.onNodeWithTag("duration-minutes-input").performTextReplacement("0")
        composeRule.onNodeWithTag("duration-manual-toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("duration-hours-wheel").assertExists()
        composeRule.onNodeWithTag("duration-confirm").assertIsEnabled().performClick()
        composeRule.waitUntil(5_000) { viewModel.state.value.workHours == "24" && viewModel.state.value.workMinutes == "0" }
    }

    @Test
    fun tappingOutsideDurationPickerReturnsToWorkFormWithoutApplying() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = true) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithTag("work-duration-picker-field").performScrollTo().performClick()
        composeRule.onNodeWithTag("duration-manual-toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("duration-manual-toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("duration-preset-120").performClick()

        val metrics = composeRule.activity.resources.displayMetrics
        val sheetTop = composeRule.onNodeWithTag("duration-picker-content").fetchSemanticsNode().boundsInWindow.top
        val safeTop = 48f * metrics.density
        assumeTrue("The display must have a visible scrim above the picker", sheetTop > safeTop + 24f * metrics.density)
        val tapY = (safeTop + sheetTop) / 2f
        val now = SystemClock.uptimeMillis()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, metrics.widthPixels / 2f, tapY, 0)
        val up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, metrics.widthPixels / 2f, tapY, 0)
        down.source = InputDevice.SOURCE_TOUCHSCREEN
        up.source = InputDevice.SOURCE_TOUCHSCREEN
        try {
            instrumentation.uiAutomation.injectInputEvent(down, true)
            instrumentation.uiAutomation.injectInputEvent(up, true)
        } finally {
            down.recycle()
            up.recycle()
        }
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTag("duration-confirm").fetchSemanticsNodes().isEmpty() }
        composeRule.onNodeWithTag("duration-confirm").assertDoesNotExist()
        composeRule.onNodeWithTag("work-duration-picker-field").assertExists()
        assertEquals("1", viewModel.state.value.workHours)
    }

    @Test
    fun existingWorkKeepsLegacyPeriodRegistrationOption() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()

        composeRule.onNodeWithText("Registrer flere dager").assertIsDisplayed().performClick()

        composeRule.onNodeWithText("Velg start- og sluttdato").assertIsDisplayed()
        composeRule.onNodeWithText("Periode").assertIsDisplayed()
        composeRule.onNodeWithText("Registrer flere dager").assertIsDisplayed()
    }

    @Test
    fun periodDatePickerUsesLegacyRangeTitle() {
        val date = LocalDate(2026, 11, 10)
        val viewModel = TimnorHomeViewModel(WorkPersistence(date), IdleStopwatch(), date)
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorHomeScreen(state = state, viewModel = viewModel, homeReselectionCount = 0, onMonthView = {})
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.works.isNotEmpty() }
        composeRule.onNodeWithTag("work-entry-1").performClick()
        composeRule.onNodeWithText("Registrer flere dager").performScrollTo().performClick()
        composeRule.onNodeWithText("Velg start- og sluttdato").performClick()

        composeRule.onNodeWithText("Velg datointervall").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").assertIsDisplayed()
        composeRule.onNodeWithText("Ferdig").assertIsDisplayed()
    }
}

private class WorkPersistence(
    date: LocalDate,
    private val failDelete: Boolean = false,
    private val projects: List<StoredProject> = listOf(StoredProject(description = "", name = "Test", id = 1)),
) : TimnorPersistence {
    var sharedDeletionConfirmed = false
    private val project = projects.first()
    private val works = MutableStateFlow(
        listOf(
            StoredWork(
                description = "Entry",
                dateEpochSeconds = utcEpochSecondsFromLocalDateTime(LocalDateTime(date, LocalTime(7, 0))),
                project = project.id,
                task = 0,
                time = 3_600,
                id = 1,
            ),
        ),
    )
    override fun observeProjects(): Flow<List<StoredProject>> = flowOf(projects)
    override fun observeWorks(startEpochSeconds: Long, endEpochSeconds: Long, projectIds: List<Int>): Flow<List<StoredWork>> = works
    override suspend fun snapshotAll() = TimnorDataSnapshot(projects, works.value)
    override suspend fun hoursForRange(startEpochSeconds: Long, endEpochSeconds: Long, projectIds: List<Int>) = 0
    override suspend fun upsertProject(project: StoredProject) = Unit
    override suspend fun deleteProject(project: StoredProject) = Unit
    override suspend fun upsertWork(work: StoredWork) { works.value = works.value.map { if (it.id == work.id) work else it } }
    override suspend fun upsertWorks(works: List<StoredWork>) = Unit
    override suspend fun copyWorkDay(source: LocalDate, destination: LocalDate): Int {
        val copies = workDayCopies(source, destination, projects, works.value)
        val lastId = works.value.maxOfOrNull(StoredWork::id) ?: 0
        works.value += copies.mapIndexed { index, work -> work.copy(id = lastId + index + 1) }
        return copies.size
    }

    override suspend fun deleteWork(work: StoredWork) {
        if (failDelete) error("Delete failed")
        works.value = works.value.filterNot { it.id == work.id }
    }
    override suspend fun deleteWork(work: StoredWork, sharedDeletionConfirmed: Boolean) {
        this.sharedDeletionConfirmed = sharedDeletionConfirmed
        deleteWork(work)
    }
    override suspend fun replaceAll(projects: List<StoredProject>, works: List<StoredWork>) = Unit
}
