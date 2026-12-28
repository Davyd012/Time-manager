package no.timnor.app.features.root

import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.ExperimentalTestApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.data.persistence.TimnorDataSnapshot
import no.timnor.app.shared.data.persistence.TimnorPersistence
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.features.root.presentation.stopwatch.TimnorStopwatchScreen
import no.timnor.app.shared.platform.stopwatch.StopwatchPlatform
import no.timnor.app.shared.platform.stopwatch.StopwatchSnapshot
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class SharedProjectGestureTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun projectMenuOpensEditor() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()
        openProjectAction("Rediger")
        composeRule.onNodeWithTag("project-editor").assertExists()
        composeRule.onNodeWithText("Rediger prosjekt").assertIsDisplayed()
        composeRule.onNodeWithText("Lagre endringer").assertIsDisplayed()
        composeRule.onNodeWithText("Egen helgesats").assertDoesNotExist()
        composeRule.onNodeWithText("Betaling (valgfritt)").performClick()
        composeRule.onNodeWithText("Egen helgesats").performClick()
        composeRule.onNodeWithText("Helgesats").assertExists()
        composeRule.onNodeWithText("Lagre endringer").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").performClick()
        composeRule.onNodeWithText("Fortsett å redigere").performClick()
        composeRule.onNodeWithTag("project-editor").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").performClick()
        composeRule.onNodeWithText("Forkast").performClick()
        composeRule.onNodeWithTag("project-editor").assertDoesNotExist()
    }

    @Test
    fun projectEditorSavesAndRestoresIndependentWeekdays() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        openSchedule()

        for (weekday in 1..7) {
            val day = composeRule.onNodeWithTag("project-day-$weekday").performScrollTo()
            if (weekday >= 6) day.assertIsOff().performClick()
            day.assertIsOn()
            editHoursAndMinutes("project-start-$weekday", hour = weekday, minute = 10 + weekday)
            editHoursAndMinutes("project-duration-$weekday", hour = weekday, minute = 20 + weekday)
        }
        val saturday = composeRule.onNodeWithTag("project-day-6")
        saturday.performScrollTo().performClick()
        composeRule.onNodeWithTag("project-start-6").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("project-duration-6").performScrollTo().assertIsNotEnabled()
        repeat(2) { composeRule.onNodeWithText("Vanlig arbeidstid").performScrollTo().performClick() }
        saturday.performScrollTo().assertIsOff().performClick()
        composeRule.onNodeWithTag("project-start-6").performScrollTo().assertTextEquals("06:16")
        composeRule.onNodeWithTag("project-duration-6").performScrollTo().assertTextEquals("6 t 26 min")
        composeRule.onNodeWithText("Lagre endringer").performClick()
        composeRule.onNodeWithTag("project-editor").assertDoesNotExist()
        openSchedule()
        for (weekday in 1..7) {
            composeRule.onNodeWithTag("project-day-$weekday").performScrollTo().assertIsOn()
            composeRule.onNodeWithTag("project-start-$weekday").performScrollTo()
                .assertTextEquals("0$weekday:${10 + weekday}")
            composeRule.onNodeWithTag("project-duration-$weekday").performScrollTo()
                .assertTextEquals("$weekday t ${20 + weekday} min")
        }
        composeRule.onNodeWithTag("project-day-7").performScrollTo().performClick()
        composeRule.onNodeWithText("Lagre endringer").performClick()
        openSchedule()
        composeRule.onNodeWithTag("project-day-7").performScrollTo().assertIsOff()
    }

    private fun openSchedule() {
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()
        openProjectAction("Rediger")
        composeRule.onNodeWithText("Vanlig arbeidstid").performScrollTo().performClick()
    }

    private fun editHoursAndMinutes(tag: String, hour: Int, minute: Int) {
        composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("duration-manual-toggle").performClick()
        composeRule.onNodeWithTag("duration-hours-input").performTextReplacement(hour.toString())
        composeRule.onNodeWithTag("duration-minutes-input").performTextReplacement(minute.toString())
        composeRule.onNodeWithTag("duration-confirm").performClick()
    }

    @Test
    fun createProjectEditorShowsTitleAndSaveAction() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithContentDescription("Legg til prosjekt").performClick()

        composeRule.onNodeWithText("Nytt prosjekt").assertIsDisplayed()
        composeRule.onNodeWithText("Lagre").assertIsDisplayed()
    }

    @Test
    fun swipingProjectLeftDoesNotDeleteIt() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()
        composeRule.onNodeWithTag("stopwatch-project-1").performTouchInput {
            swipe(Offset(width * 0.9f, center.y), Offset(width * 0.05f, center.y))
        }
        composeRule.onNodeWithTag("stopwatch-project-1").assertIsDisplayed()
    }

    @Test
    fun projectExposesAccessibleEditAndDeleteActions() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()

        openProjectAction("Rediger")

        composeRule.onNodeWithTag("project-editor").assertExists()
    }

    @Test
    fun deleteRequiresConfirmationAndCancelPreservesProject() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()

        openProjectAction("Slett")
        composeRule.onNodeWithText("Slette prosjekt?").assertIsDisplayed()
        composeRule.onNodeWithText("Avbryt").performClick()
        composeRule.onNodeWithTag("stopwatch-project-1").assertIsDisplayed()
        openProjectAction("Slett")
        composeRule.onNodeWithText("Slett").performClick()

        composeRule.waitUntil(5_000) { viewModel.state.value.projects.isEmpty() }
    }

    @Test
    fun failedConfirmedDeleteKeepsProjectAndShowsStorageError() {
        val viewModel = TimnorHomeViewModel(ProjectPersistence(failDelete = true), ProjectStopwatch())
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()
        openProjectAction("Slett")
        composeRule.onNodeWithText("Slett").performClick()

        composeRule.waitUntil(5_000) { viewModel.state.value.error != null }
        composeRule.onNodeWithTag("stopwatch-project-1").assertIsDisplayed()
        composeRule.onNodeWithText("Kunne ikke lagre endringene").assertIsDisplayed()
    }

    @Test
    fun projectPickerDoesNotAddSeparateManagementActionAbsentFromLegacy() {
        val viewModel = createViewModel()
        showStopwatch(viewModel)
        composeRule.onNodeWithTag("stopwatch-project-picker").performClick()

        composeRule.onNodeWithText("Administrer prosjekter").assertDoesNotExist()
    }

    private fun openProjectAction(action: String) {
        composeRule.onNodeWithContentDescription("Handlinger for Test").performClick()
        composeRule.onNodeWithText(action).performClick()
    }

    private fun createViewModel() = TimnorHomeViewModel(ProjectPersistence(), ProjectStopwatch())

    private fun showStopwatch(viewModel: TimnorHomeViewModel) {
        composeRule.setContent {
            val state by viewModel.state.collectAsState()
            TimnorTheme(darkTheme = false) {
                TimnorStopwatchScreen(state = state, viewModel = viewModel)
            }
        }
        composeRule.waitUntil(5_000) { viewModel.state.value.projects.isNotEmpty() }
    }
}

internal class ProjectPersistence(
    private val failDelete: Boolean = false,
    private val works: List<StoredWork> = emptyList(),
) : TimnorPersistence {
    private val projects = MutableStateFlow(listOf(StoredProject(description = "", name = "Test", id = 1)))
    override fun observeProjects(): Flow<List<StoredProject>> = projects
    override fun observeWorks(startEpochSeconds: Long, endEpochSeconds: Long, projectIds: List<Int>): Flow<List<StoredWork>> =
        flowOf(works)
    override suspend fun snapshotAll() = TimnorDataSnapshot(projects.value, works)
    override suspend fun hoursForRange(startEpochSeconds: Long, endEpochSeconds: Long, projectIds: List<Int>) = 0
    override suspend fun upsertProject(project: StoredProject) {
        projects.update { current -> current.filterNot { it.id == project.id } + project }
    }
    override suspend fun deleteProject(project: StoredProject) {
        if (failDelete) error("Delete failed")
        projects.value = projects.value.filterNot { it.id == project.id }
    }
    override suspend fun upsertWork(work: StoredWork) = Unit
    override suspend fun upsertWorks(works: List<StoredWork>) = Unit
    override suspend fun copyWorkDay(source: kotlinx.datetime.LocalDate, destination: kotlinx.datetime.LocalDate): Int =
        error("Copy is not supported by this fixture")

    override suspend fun deleteWork(work: StoredWork) = Unit
    override suspend fun replaceAll(projects: List<StoredProject>, works: List<StoredWork>) = Unit
}

private class ProjectStopwatch : StopwatchPlatform {
    override val state = MutableStateFlow(StopwatchSnapshot())
    override fun start() = Unit
    override fun pause() = Unit
    override fun cancel() = Unit
    override fun timerSaved() = Unit
    override fun selectProject(projectId: Int) = Unit
}
