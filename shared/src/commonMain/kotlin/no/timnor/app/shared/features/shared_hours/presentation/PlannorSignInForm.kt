package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.plannor_link_24
import no.timnor.app.shared.generated.resources.plannor_sign_in_heading
import no.timnor.app.shared.generated.resources.plannor_sign_in_description
import no.timnor.app.shared.generated.resources.plannor_account_identifier
import no.timnor.app.shared.generated.resources.plannor_account_password
import no.timnor.app.shared.generated.resources.plannor_hide_password
import no.timnor.app.shared.generated.resources.plannor_show_password
import no.timnor.app.shared.generated.resources.plannor_account_connect
import no.timnor.app.shared.generated.resources.plannor_sign_in_optional
import no.timnor.app.shared.generated.resources.plannor_profile_connecting
import no.timnor.app.shared.generated.resources.visibility
import no.timnor.app.shared.generated.resources.visibility_off
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Stateless credentials form shared by Android and iOS. The ViewModel owns the draft. */
@Composable
fun PlannorSignInForm(
    identifier: String,
    password: String,
    loading: Boolean,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val passwordFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var passwordVisible by remember { mutableStateOf(false) }
    val canSubmit = !loading && identifier.isNotBlank() && password.isNotEmpty()
    val submit = {
        if (canSubmit) {
            focusManager.clearFocus()
            keyboard?.hide()
            passwordVisible = false
            onSignIn()
        }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.medium, color = colors.primaryContainer) {
                Icon(painterResource(Res.drawable.plannor_link_24), contentDescription = null,
                    tint = colors.onPrimaryContainer, modifier = Modifier.padding(spacing.medium).size(MaterialTheme.timnorDimensions.standardIcon))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(stringResource(Res.string.plannor_sign_in_heading), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(Res.string.plannor_sign_in_description), style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant)
            }
        }
        OutlinedTextField(
            value = identifier, onValueChange = onIdentifierChange,
            label = { Text(stringResource(Res.string.plannor_account_identifier)) },
            singleLine = true, enabled = !loading, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false,
                imeAction = ImeAction.Next, keyboardType = KeyboardType.Email,
            ),
            keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }),
        )
        OutlinedTextField(
            value = password, onValueChange = onPasswordChange,
            label = { Text(stringResource(Res.string.plannor_account_password)) },
            singleLine = true, enabled = !loading, modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = !loading) {
                    Icon(
                        painterResource(if (passwordVisible) Res.drawable.visibility_off else Res.drawable.visibility),
                        contentDescription = stringResource(
                            if (passwordVisible) Res.string.plannor_hide_password else Res.string.plannor_show_password),
                    )
                }
            },
        )
        errorMessage?.let {
            Text(it, color = colors.error, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        Button(onClick = submit, enabled = canSubmit, modifier = Modifier.fillMaxWidth().then(plannorHintAnchor(PlannorHint.SignIn,
            enabled = !loading, auto = !loading && identifier.isBlank() && password.isEmpty() && errorMessage == null))
            .testTag("plannor-sign-in")) {
            if (loading) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = LocalContentColor.current, modifier = Modifier.size(MaterialTheme.timnorDimensions.mediumIcon), strokeWidth = MaterialTheme.timnorDimensions.progressStrokeWidth)
                    Text(stringResource(Res.string.plannor_profile_connecting))
                }
            } else {
                Text(stringResource(Res.string.plannor_account_connect))
            }
        }
        Text(stringResource(Res.string.plannor_sign_in_optional), style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant)
        PlannorPrivacyDisclosure()
    }
}
