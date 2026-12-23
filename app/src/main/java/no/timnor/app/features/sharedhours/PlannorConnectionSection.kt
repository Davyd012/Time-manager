package no.timnor.app.features.sharedhours

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.features.shared_hours.presentation.PlannorProfileCard
import no.timnor.app.shared.features.shared_hours.presentation.PlannorHint
import no.timnor.app.shared.features.shared_hours.presentation.plannorHintAnchor
import no.timnor.app.core.repository.SharedWriteStatus
import no.timnor.app.shared.features.shared_hours.presentation.PlannorPrivacyDisclosure
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.timnor.app.R
import no.timnor.app.core.repository.PlannorConnectionFailure
import no.timnor.app.core.repository.PlannorSession
import no.timnor.app.shared.ui.theme.timnorSpacing

enum class PlannorSettingsDestination { Account, Projects, ShareTime, CreateTime, AllocationsReview }

@Composable
fun PlannorConnectionSection(
    viewModel: PlannorConnectionViewModel,
    destination: PlannorSettingsDestination,
    modifier: Modifier = Modifier,
    onConnectRequired: () -> Unit = {},
    onOpenProjects: () -> Unit = {},
    onCreateTime: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
        val session = state.session
        when {
            destination == PlannorSettingsDestination.Account && session == null -> SignInForm(state, viewModel)
            session == null -> {
                Text(stringResource(R.string.plannor_connect_required))
                Button(onClick = onConnectRequired, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.plannor_connection_title))
                }
            }
            destination == PlannorSettingsDestination.Account -> AccountDetails(
                session, state, viewModel::signOut, onOpenProjects, onCreateTime,
            )
            destination == PlannorSettingsDestination.CreateTime -> CreateSharedTimeForm(state, viewModel)
        }
        val signingIn = destination == PlannorSettingsDestination.Account && session == null
        if (state.loading && !signingIn) CircularProgressIndicator()
        if (!signingIn) state.error?.let { error ->
            Text(stringResource(error.toStringResource()), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }
        if (state.projectError) {
            Text(stringResource(R.string.plannor_error_projects), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = viewModel::refreshProjects, enabled = !state.loading) {
                Text(stringResource(R.string.entry_retry))
            }
        }
    }
}

@Composable
private fun SignInForm(state: PlannorConnectionUiState, viewModel: PlannorConnectionViewModel) {
    no.timnor.app.shared.features.shared_hours.presentation.PlannorSignInForm(
        identifier = state.identifier, password = state.password, loading = state.loading,
        onIdentifierChange = viewModel::setIdentifier, onPasswordChange = viewModel::setPassword,
        onSignIn = viewModel::signIn,
        errorMessage = state.error?.let { stringResource(it.toStringResource()) },
    )
}

@Composable
private fun AccountDetails(session: PlannorSession, state: PlannorConnectionUiState,
    onSignOut: () -> Unit, onOpenProjects: () -> Unit, onCreateTime: () -> Unit) {
    var confirmSignOut by remember { mutableStateOf(false) }
    val selectedCount = state.projects.count { it.selected && !it.archived }
    PlannorProfileCard(session.username, selectedCount)
    Button(onClick = onOpenProjects, modifier = Modifier.fillMaxWidth()) {
        Icon(painterResource(R.drawable.baseline_work_outline_24), contentDescription = null,
            modifier = Modifier.padding(end = MaterialTheme.timnorSpacing.small).size(24.dp))
        Text(stringResource(R.string.settings_projects_title))
    }
    OutlinedButton(onClick = onCreateTime, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.plannor_share_time_title))
    }
    if (!state.loading && state.error == null && !state.projectError && !state.allocationError &&
        !state.entryError && state.sharedWorkNeedsReview == 0 && state.sharedWriteResult?.let { it.status == SharedWriteStatus.SYNCED && it.projectTimeConfirmed } == true) {
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().then(plannorHintAnchor(PlannorHint.Sync))) {
            Text(stringResource(R.string.entry_write_success), color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(MaterialTheme.timnorSpacing.medium))
        }
    }
    PlannorPrivacyDisclosure()
    TextButton(onClick = { confirmSignOut = true }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.plannor_sign_out), color = if (state.loading)
            MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
    }
    if (confirmSignOut) {
        AlertDialog(onDismissRequest = { confirmSignOut = false }, title = { Text(stringResource(R.string.plannor_sign_out)) },
            text = { Text(stringResource(R.string.plannor_sign_out_confirmation)) },
            confirmButton = { TextButton(onClick = { confirmSignOut = false; onSignOut() }) { Text(stringResource(R.string.plannor_sign_out)) } },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text(stringResource(R.string.plannor_import_cancel)) } })
    }
}

@Composable
private fun CreateSharedTimeForm(state: PlannorConnectionUiState, viewModel: PlannorConnectionViewModel) {
    val projects = state.projects.filter { it.selected && !it.archived }
    Text(stringResource(R.string.plannor_share_time_privacy), style = MaterialTheme.typography.bodyMedium)
    if (projects.isEmpty()) Text(stringResource(R.string.entry_no_selected_project), color = MaterialTheme.colorScheme.onSurfaceVariant)
    projects.forEach { project ->
        TextButton(onClick = { viewModel.selectSharedProject(project.projectId) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (state.sharedProjectId == project.projectId) R.string.plannor_share_target_selected else R.string.plannor_share_target, project.name))
        }
    }
    if (projects.isNotEmpty()) {
        TaskPicker(state, viewModel)
        SharedWorkDateControl(state.sharedWorkDate, viewModel::setSharedWorkDate)
        SharedDurationControl(state.sharedMinutes, viewModel::setSharedMinutes)
        OutlinedTextField(value = state.privateNote, onValueChange = viewModel::setPrivateNote,
            label = { Text(stringResource(R.string.plannor_private_note)) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.sharedNote, onValueChange = viewModel::setSharedNote,
            label = { Text(stringResource(R.string.plannor_shared_note)) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth())
        if (state.pendingDirectCreate) {
            Text(stringResource(R.string.entry_pending), color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = viewModel::retryPendingWrites, enabled = !state.loading) { Text(stringResource(R.string.plannor_retry_shared_time)) }
        }
        Button(onClick = viewModel::createSharedTime,
            enabled = !state.loading && !state.pendingDirectCreate && state.sharedMinutes.toLongOrNull()?.let { it > 0 } == true,
            colors = ButtonDefaults.buttonColors(disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.plannor_create_shared_time)) }
    }
    WriteResult(state, viewModel::retryPendingWrites)
}

@Composable
private fun TaskPicker(state: PlannorConnectionUiState, viewModel: PlannorConnectionViewModel) {
    var expanded by remember(state.sharedProjectId) { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        OutlinedButton(onClick = { expanded = true }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
            Text(state.tasks.firstOrNull { it.id == state.sharedTaskId }?.headline ?: stringResource(R.string.plannor_task_optional))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.plannor_task_optional)) }, onClick = { viewModel.selectSharedTask(null); expanded = false })
            state.tasks.forEach { task ->
                DropdownMenuItem(text = { Text(task.headline) }, onClick = { viewModel.selectSharedTask(task.id); expanded = false })
            }
        }
    }
}

private fun PlannorConnectionFailure.toStringResource(): Int = when (this) {
    PlannorConnectionFailure.CREDENTIALS_OR_ACCOUNT -> R.string.plannor_error_credentials
    PlannorConnectionFailure.RATE_LIMITED -> R.string.plannor_error_rate_limited
    PlannorConnectionFailure.SERVER -> R.string.plannor_error_server
    PlannorConnectionFailure.STORAGE -> R.string.plannor_error_storage
    PlannorConnectionFailure.NETWORK, PlannorConnectionFailure.SESSION_EXPIRED -> R.string.plannor_error_network
}
