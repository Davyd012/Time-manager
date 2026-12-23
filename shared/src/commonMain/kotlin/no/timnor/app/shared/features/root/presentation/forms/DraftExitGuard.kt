package no.timnor.app.shared.features.root.presentation.forms

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.draft_discard
import no.timnor.app.shared.generated.resources.draft_discard_body
import no.timnor.app.shared.generated.resources.draft_discard_title
import no.timnor.app.shared.generated.resources.draft_keep_editing
import org.jetbrains.compose.resources.stringResource

// Length prefixes keep different field combinations distinct and are saveable across rotation.
internal fun draftKey(vararg values: Any?): String = values.joinToString("") { value ->
    value?.toString()?.let { "${it.length}:$it" } ?: "-:"
}

@Composable
internal fun rememberDraftExitGuard(formId: Int?, draft: String, onClose: () -> Unit): DraftExitGuard {
    val baseline = rememberSaveable(formId) { draft }
    var confirm by rememberSaveable(formId) { mutableStateOf(false) }
    val dirty by rememberUpdatedState(baseline != draft)
    return DraftExitGuard(
        requestClose = { if (dirty) confirm = true else onClose() },
        allowHide = { if (dirty) { confirm = true; false } else true },
        showConfirmation = confirm,
        keepEditing = { confirm = false },
        discard = { confirm = false; onClose() },
    )
}

internal class DraftExitGuard(
    val requestClose: () -> Unit,
    val allowHide: () -> Boolean,
    val showConfirmation: Boolean,
    val keepEditing: () -> Unit,
    val discard: () -> Unit,
)

@Composable
internal fun DraftExitGuard.Confirmation() {
    if (!showConfirmation) return
    AlertDialog(
        onDismissRequest = keepEditing,
        title = { Text(stringResource(Res.string.draft_discard_title)) },
        text = { Text(stringResource(Res.string.draft_discard_body)) },
        dismissButton = { TextButton(onClick = keepEditing) { Text(stringResource(Res.string.draft_keep_editing)) } },
        confirmButton = { TextButton(onClick = discard) { Text(stringResource(Res.string.draft_discard)) } },
    )
}
