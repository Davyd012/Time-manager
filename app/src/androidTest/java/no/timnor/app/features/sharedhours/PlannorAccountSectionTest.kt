package no.timnor.app.features.sharedhours

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import no.timnor.app.core.repository.PlannorSession
import no.timnor.app.shared.features.shared_hours.domain.PlannorAccountUiState
import no.timnor.app.shared.features.shared_hours.domain.PlannorProjectSelection
import no.timnor.app.shared.features.shared_hours.presentation.PlannorAccountSection
import no.timnor.app.shared.features.shared_hours.presentation.PlannorDisconnectAction
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlannorAccountSectionTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun syncingIsVisibleBeforeResultAndUnavailableProjectsCannotBeAdded() {
        val project = PlannorProjectSelection(1, 2, "Test", selected = true, refreshedAtUtc = "test", available = false)
        val state = PlannorAccountUiState(
            session = PlannorSession("fake", "fake", 1, "demo"),
            projects = listOf(project),
            syncing = true,
        )
        rule.setContent {
            TimnorTheme(darkTheme = false) {
                PlannorAccountSection(state, {}, {}, {}, {}, {}, {}, { _, _ -> }, { _, _ -> },
                    { error("Unavailable project must not be created") }, {}, { _, _ -> })
            }
        }
        rule.onNode(hasText("Synkroniserer…") or hasText("Syncing…")).assertIsDisplayed()
        rule.onNodeWithTag("plannor-project-add").assertDoesNotExist()
    }

    @Test fun disconnectCanBeCancelledBeforeExecuting() {
        var disconnected = 0
        rule.setContent {
            TimnorTheme(darkTheme = true) { PlannorDisconnectAction(true) { disconnected++ } }
        }
        rule.onNodeWithTag("plannor-disconnect").performClick()
        rule.onNodeWithTag("plannor-disconnect-cancel").performClick()
        rule.runOnIdle { assertEquals(0, disconnected) }
        rule.onNodeWithTag("plannor-disconnect").performClick()
        rule.onNodeWithTag("plannor-disconnect-confirm").performClick()
        rule.runOnIdle { assertEquals(1, disconnected) }
    }
}
