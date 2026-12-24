package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.icon_add
import no.timnor.app.shared.generated.resources.plannor_close_24
import no.timnor.app.shared.generated.resources.plannor_help_24
import no.timnor.app.shared.generated.resources.plannor_hint_help
import no.timnor.app.shared.generated.resources.project_add
import no.timnor.app.shared.generated.resources.work_edit_title
import no.timnor.app.shared.generated.resources.work_entry_help
import no.timnor.app.shared.generated.resources.work_form_close
import no.timnor.app.shared.generated.resources.work_project_hint
import no.timnor.app.shared.generated.resources.work_title
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkEntryHeader(
    dateHeader: String,
    isEditing: Boolean,
    canClose: Boolean,
    onClose: () -> Unit,
) {
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val spacing = MaterialTheme.timnorSpacing
    val title = stringResource(if (isEditing) Res.string.work_edit_title else Res.string.work_title)
    Row(
        modifier = Modifier.fillMaxWidth().testTag("work-entry-header"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            if (dateHeader.isNotBlank()) {
                Text(dateHeader, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!isEditing) {
            IconButton(onClick = { showHelp = true }, modifier = Modifier.testTag("work-entry-help")) {
                Icon(painterResource(Res.drawable.plannor_help_24),
                    stringResource(Res.string.plannor_hint_help), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onClose, enabled = canClose, modifier = Modifier.testTag("work-entry-close")) {
            Icon(painterResource(Res.drawable.plannor_close_24), stringResource(Res.string.work_form_close))
        }
    }
    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text(title) },
            text = { Text(stringResource(Res.string.work_entry_help)) },
            confirmButton = { TextButton(onClick = { showHelp = false }) { Text(stringResource(Res.string.done)) } },
        )
    }
}

@Composable
internal fun WorkEntryProjectHeader(onCreateProject: () -> Unit) {
    val spacing = MaterialTheme.timnorSpacing
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f) < spacing.extraLarge * 8
        if (stacked) {
            Column {
                ProjectHeading()
                AddProjectButton(onCreateProject)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                Column(Modifier.weight(1f)) { ProjectHeading() }
                AddProjectButton(onCreateProject)
            }
        }
    }
}

@Composable
private fun ProjectHeading() {
    Text(stringResource(Res.string.work_project_hint), style = MaterialTheme.typography.labelLarge)
}

@Composable
private fun AddProjectButton(onCreateProject: () -> Unit) {
    TextButton(onClick = onCreateProject) {
        Icon(painterResource(Res.drawable.icon_add), contentDescription = null)
        Text(stringResource(Res.string.project_add), modifier = Modifier.padding(start = MaterialTheme.timnorSpacing.extraSmall))
    }
}
