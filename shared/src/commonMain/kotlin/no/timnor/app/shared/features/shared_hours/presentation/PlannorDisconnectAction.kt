package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.plannor_account_sign_out
import no.timnor.app.shared.generated.resources.plannor_account_sign_out_confirmation
import no.timnor.app.shared.generated.resources.cancel
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlannorDisconnectAction(enabled: Boolean, onSignOut: () -> Unit) {
    var showConfirmation by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { showConfirmation = true }, enabled = enabled, modifier = Modifier.fillMaxWidth().testTag("plannor-disconnect")) {
        Text(stringResource(Res.string.plannor_account_sign_out), color = if (enabled)
            MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (showConfirmation) AlertDialog(
        onDismissRequest = { showConfirmation = false },
        title = { Text(stringResource(Res.string.plannor_account_sign_out)) },
        text = { Text(stringResource(Res.string.plannor_account_sign_out_confirmation)) },
        confirmButton = {
            TextButton(onClick = { showConfirmation = false; onSignOut() }, modifier = Modifier.testTag("plannor-disconnect-confirm")) {
                Text(stringResource(Res.string.plannor_account_sign_out), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { showConfirmation = false }, modifier = Modifier.testTag("plannor-disconnect-cancel")) { Text(stringResource(Res.string.cancel)) } },
    )
}
