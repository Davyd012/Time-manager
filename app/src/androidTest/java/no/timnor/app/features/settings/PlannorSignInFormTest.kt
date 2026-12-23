package no.timnor.app.features.settings

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import no.timnor.app.shared.features.shared_hours.presentation.PlannorSignInForm
import no.timnor.app.shared.ui.theme.TimnorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlannorSignInFormTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun formRequiresBothCredentialsAndSubmitsOnce() {
        var identifier by mutableStateOf("")
        var password by mutableStateOf("")
        var submits by mutableStateOf(0)
        composeRule.setContent {
            TimnorTheme(darkTheme = true) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlannorSignInForm(identifier, password, submits > 0,
                        { identifier = it }, { password = it }, { submits++ })
                }
            }
        }
        val button = composeRule.onNode(hasText("Koble til Plannor") or hasText("Connect to Plannor"))
        button.assertIsNotEnabled()
        composeRule.onNode(hasText("Brukernavn eller e-post") or hasText("Username or email"))
            .performScrollTo().performTextInput("demo@example.com")
        button.assertIsNotEnabled()
        composeRule.onNode(hasText("Passord") or hasText("Password"))
            .performScrollTo().performTextInput("test-only")
        button.performScrollTo().assertIsEnabled().performClick()
        composeRule.runOnIdle { assertEquals(1, submits) }
    }
}
