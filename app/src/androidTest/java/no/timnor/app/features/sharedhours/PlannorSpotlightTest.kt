package no.timnor.app.features.sharedhours

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.features.shared_hours.presentation.*
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlannorSpotlightTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun dismissalPersistsAndHelpReopensWithoutInvokingTheTarget() {
        val dismissed = mutableSetOf<String>()
        var submits = 0
        rule.setContent {
            TimnorTheme(darkTheme = true) {
                var generation by remember { mutableIntStateOf(0) }
                val state = remember(generation) {
                    PlannorSpotlightState({ it in dismissed }, { dismissed.add(it) })
                }
                PlannorSpotlightHost(state) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        PlannorSpotlightHelpButton()
                        Spacer(Modifier.height(90.dp))
                        Button(onClick = { submits++ },
                            modifier = plannorHintAnchor(PlannorHint.SignIn).testTag("sign-in-target")) {
                            Text("Logg inn")
                        }
                        Button(onClick = { generation++ }, modifier = Modifier.testTag("recreate-store")) {
                            Text("Recreate")
                        }
                    }
                }
            }
        }
        rule.waitUntil(5_000) { rule.onAllNodesWithTag("plannor-spotlight-done").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("plannor-spotlight-done").performClick()
        rule.onNodeWithTag("plannor-spotlight").assertDoesNotExist()
        rule.runOnIdle { assertEquals(setOf(PlannorHint.SignIn.key), dismissed); assertEquals(0, submits) }
        rule.onNodeWithTag("recreate-store").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("plannor-spotlight").assertDoesNotExist()
        rule.onNodeWithTag("plannor-spotlight-help").performClick()
        rule.onNodeWithTag("plannor-spotlight-close").performClick()
        rule.onNodeWithTag("plannor-spotlight").assertDoesNotExist()
        rule.runOnIdle { assertEquals(0, submits) }
    }
}
