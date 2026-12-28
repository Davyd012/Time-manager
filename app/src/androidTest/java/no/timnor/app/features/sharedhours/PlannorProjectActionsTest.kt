package no.timnor.app.features.sharedhours

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.features.shared_hours.presentation.PlannorProjectActions
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PlannorProjectActionsTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test fun linkedBadgeIsStatusAndEditIsTheOnlyAction() {
        var edited = 0
        var added = 0
        composeRule.setContent {
            TimnorTheme(darkTheme = true) {
                PlannorProjectActions("Verksted", "Verksted", true, true, true, { added++ }, { edited++ })
            }
        }
        composeRule.onNodeWithTag("plannor-project-linked").assertIsDisplayed()
        composeRule.onNodeWithTag("plannor-project-add").assertDoesNotExist()
        composeRule.onNodeWithTag("plannor-project-link").assertDoesNotExist()
        composeRule.onNodeWithTag("plannor-project-edit").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertEquals(1, edited); assertEquals(0, added) }
    }

    @Test fun addAndLinkRemainSeparateAndWrapAtLargeFont() {
        var added = 0
        var linked = 0
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                TimnorTheme(darkTheme = false) {
                    Box(Modifier.width(280.dp)) {
                        PlannorProjectActions("Vedlikehold", null, false, true, true, { added++ }, { linked++ })
                    }
                }
            }
        }
        val add = composeRule.onNodeWithTag("plannor-project-add").assertIsDisplayed()
        val link = composeRule.onNodeWithTag("plannor-project-link").assertIsDisplayed()
        val addBounds = add.fetchSemanticsNode().boundsInRoot
        val linkBounds = link.fetchSemanticsNode().boundsInRoot
        assertTrue("large labels should wrap to separate rows", addBounds.bottom <= linkBounds.top)
        add.performClick()
        composeRule.runOnIdle { assertEquals(1, added); assertEquals(0, linked) }
        link.performClick()
        composeRule.runOnIdle { assertEquals(1, added); assertEquals(1, linked) }
    }

    @Test fun unselectedProjectKeepsItsLinkActionAndLoadingDisablesIt() {
        composeRule.setContent {
            TimnorTheme(darkTheme = true) {
                PlannorProjectActions("Kveldsarbeid", null, false, false, false, {}, {})
            }
        }
        composeRule.onNodeWithTag("plannor-project-add").assertDoesNotExist()
        composeRule.onNodeWithTag("plannor-project-link").assertIsDisplayed().assertIsNotEnabled()
    }
}
