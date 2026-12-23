package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import no.timnor.app.shared.features.shared_hours.domain.PlannorAccountUiState
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.plannor_account_context
import no.timnor.app.shared.generated.resources.plannor_account_no_link
import no.timnor.app.shared.generated.resources.plannor_account_projects
import no.timnor.app.shared.generated.resources.plannor_profile_empty_projects
import no.timnor.app.shared.generated.resources.plannor_profile_link_project
import no.timnor.app.shared.generated.resources.plannor_profile_linked_project
import no.timnor.app.shared.generated.resources.plannor_link_24
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.info
import no.timnor.app.shared.generated.resources.refresh
import no.timnor.app.shared.generated.resources.plannor_account_add_project
import no.timnor.app.shared.generated.resources.plannor_account_refresh
import no.timnor.app.shared.generated.resources.plannor_account_sign_out
import no.timnor.app.shared.generated.resources.plannor_account_error_credentials
import no.timnor.app.shared.generated.resources.plannor_account_error_network
import no.timnor.app.shared.generated.resources.plannor_account_error_server
import no.timnor.app.shared.generated.resources.plannor_account_error_storage
import no.timnor.app.shared.generated.resources.plannor_account_error_rate_limited
import no.timnor.app.shared.generated.resources.plannor_account_project_checked
import no.timnor.app.shared.generated.resources.plannor_account_project_unchecked
import no.timnor.app.shared.generated.resources.plannor_account_project_unavailable
import no.timnor.app.shared.generated.resources.plannor_account_sync_error
import no.timnor.app.shared.generated.resources.plannor_account_sync_pending
import no.timnor.app.shared.generated.resources.plannor_account_sync_review
import no.timnor.app.shared.generated.resources.plannor_account_sync_retry
import no.timnor.app.shared.generated.resources.plannor_account_sync_success
import no.timnor.app.shared.generated.resources.plannor_account_syncing
import no.timnor.app.core.repository.SharedWriteStatus
import no.timnor.app.core.repository.SharedWorkReviewSummary
import no.timnor.app.core.repository.SharedWorkResolution
import no.timnor.app.core.repository.SharedWorkSyncCoordinator
import no.timnor.app.shared.features.shared_hours.domain.PlannorProjectSelection
import no.timnor.app.shared.domain.time.formatStopwatchTime
import no.timnor.app.shared.generated.resources.plannor_account_review_title
import no.timnor.app.shared.generated.resources.plannor_account_review_local
import no.timnor.app.shared.generated.resources.plannor_account_review_remote
import no.timnor.app.shared.generated.resources.plannor_account_review_missing
import no.timnor.app.shared.generated.resources.plannor_account_review_changed
import no.timnor.app.shared.generated.resources.plannor_account_review_allocations_changed
import no.timnor.app.shared.generated.resources.plannor_account_review_access_removed
import no.timnor.app.shared.generated.resources.plannor_account_review_conflict
import no.timnor.app.shared.generated.resources.plannor_account_review_keep_local
import no.timnor.app.shared.generated.resources.plannor_account_review_keep_timnor
import no.timnor.app.shared.generated.resources.plannor_account_review_use_plannor
import no.timnor.app.shared.generated.resources.plannor_account_review_share_again
import no.timnor.app.shared.generated.resources.plannor_account_review_local_note
import no.timnor.app.shared.generated.resources.plannor_account_review_remote_note
import no.timnor.app.shared.generated.resources.plannor_account_review_separate_note
import no.timnor.app.shared.generated.resources.plannor_account_review_retry_deletion
import no.timnor.app.shared.generated.resources.plannor_account_review_leave_remote
import no.timnor.app.shared.generated.resources.plannor_account_review_dismiss
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun PlannorAccountSection(
    state: PlannorAccountUiState,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    onRetrySync: () -> Unit,
    onProjectSelected: (Int, Boolean) -> Unit,
    onProjectLinked: (Int, Int?) -> Unit,
    onAddProjectToTimnor: (Int) -> Unit,
    onKeepLocalOnly: (Int) -> Unit,
    onResolveSharedWork: (Int, SharedWorkResolution) -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorMessage = state.error?.let { error ->
        stringResource(
                    when (error) {
                        no.timnor.app.core.repository.PlannorConnectionFailure.CREDENTIALS_OR_ACCOUNT,
                        no.timnor.app.core.repository.PlannorConnectionFailure.SESSION_EXPIRED -> Res.string.plannor_account_error_credentials
                        no.timnor.app.core.repository.PlannorConnectionFailure.RATE_LIMITED -> Res.string.plannor_account_error_rate_limited
                        no.timnor.app.core.repository.PlannorConnectionFailure.SERVER -> Res.string.plannor_account_error_server
                        no.timnor.app.core.repository.PlannorConnectionFailure.STORAGE -> Res.string.plannor_account_error_storage
                        no.timnor.app.core.repository.PlannorConnectionFailure.NETWORK -> Res.string.plannor_account_error_network
                    },
                )
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
    ) {
        if (state.session == null) {
            PlannorSignInForm(state.identifier, state.password, state.loading,
                onIdentifierChange, onPasswordChange, onSignIn, errorMessage)
        } else {
            PlannorProfileCard(state.session.username, state.projects.count { it.selected && !it.archived })
            if (state.loading) CircularProgressIndicator()
            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            state.syncStatus?.let { sync ->
                val pending = sync.writes.any { it.status == SharedWriteStatus.PENDING ||
                    it.status == SharedWriteStatus.UNKNOWN || it.status == SharedWriteStatus.ACCESS_REVOKED ||
                    it.status == SharedWriteStatus.CONFLICT || it.status == SharedWriteStatus.REJECTED }
                val statusText = when {
                    state.syncing -> stringResource(Res.string.plannor_account_syncing)
                    sync.failed -> stringResource(Res.string.plannor_account_sync_error)
                    sync.needsReview > 0 -> stringResource(Res.string.plannor_account_sync_review, sync.needsReview)
                    pending -> stringResource(Res.string.plannor_account_sync_pending)
                    else -> stringResource(Res.string.plannor_account_sync_success)
                }
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(MaterialTheme.timnorSpacing.medium),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
                            verticalAlignment = Alignment.CenterVertically) {
                            val attention = sync.failed || sync.needsReview > 0 || pending
                            val tint = if (sync.failed || sync.needsReview > 0) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            if (state.syncing) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Icon(painterResource(if (attention) Res.drawable.info else Res.drawable.done), null,
                                modifier = Modifier.size(20.dp), tint = tint)
                            Text(statusText, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = tint)
                        }
                        if (!state.syncing && (sync.failed || sync.needsReview > 0 || pending)) {
                            TextButton(onClick = onRetrySync, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(Res.string.plannor_account_sync_retry))
                            }
                        }
                    }
                }
            }
            if (state.reviewItems.isNotEmpty()) {
                Text(stringResource(Res.string.plannor_account_review_title), style = MaterialTheme.typography.titleSmall)
                state.reviewItems.forEach { review ->
                    SharedWorkReviewCard(review, !state.loading, onKeepLocalOnly, onResolveSharedWork)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.plannor_account_projects), style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onRefresh, enabled = !state.loading) {
                    Icon(painterResource(Res.drawable.refresh),
                        contentDescription = stringResource(Res.string.plannor_account_refresh))
                }
            }
            if (state.projects.isEmpty() && !state.loading && errorMessage == null) {
                Text(stringResource(Res.string.plannor_profile_empty_projects),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            state.projects.forEach { project ->
                PlannorAccountProjectCard(
                    project = project,
                    localProjectNames = state.localProjects.associate { it.id to it.name },
                    enabled = !state.loading,
                    onSelected = { onProjectSelected(project.projectId, it) },
                    onLinked = { onProjectLinked(project.projectId, it) },
                    onAddToTimnor = { onAddProjectToTimnor(project.projectId) },
                )
            }
            PlannorPrivacyDisclosure()
            TextButton(onClick = onSignOut, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.plannor_account_sign_out), color = if (state.loading)
                    MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun SharedWorkReviewCard(
    review: SharedWorkReviewSummary,
    enabled: Boolean,
    onKeepLocalOnly: (Int) -> Unit,
    onResolve: (Int, SharedWorkResolution) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.timnorSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.extraSmall),
        ) {
            Text(review.localWorkDate, style = MaterialTheme.typography.titleSmall)
            val reviewMessage = when (review.reason) {
                SharedWorkSyncCoordinator.REVIEW_REMOTE_ENTRY_MISSING -> null
                SharedWorkSyncCoordinator.REVIEW_REMOTE_ENTRY_CHANGED -> Res.string.plannor_account_review_changed
                SharedWorkSyncCoordinator.REVIEW_REMOTE_ALLOCATIONS_CHANGED ->
                    Res.string.plannor_account_review_allocations_changed
                SharedWorkSyncCoordinator.REVIEW_ACCESS_REMOVED -> Res.string.plannor_account_review_access_removed
                else -> Res.string.plannor_account_review_conflict
            }
            reviewMessage?.let {
                Text(
                    stringResource(it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (review.reason == SharedWorkSyncCoordinator.REVIEW_ACCESS_REMOVED)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(
                    Res.string.plannor_account_review_local,
                    formatStopwatchTime(review.localDurationSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (review.remoteDurationSeconds == null || review.remoteWorkDate == null) {
                Text(stringResource(Res.string.plannor_account_review_missing), style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    stringResource(
                        Res.string.plannor_account_review_remote,
                        review.remoteWorkDate,
                        formatStopwatchTime(review.remoteDurationSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()),
                        review.remoteAllocationCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            review.localPrivateNote.takeIf(String::isNotBlank)?.let {
                Text(stringResource(Res.string.plannor_account_review_local_note, it), style = MaterialTheme.typography.bodySmall)
            }
            review.remotePrivateNote?.takeIf(String::isNotBlank)?.let {
                Text(stringResource(Res.string.plannor_account_review_remote_note, it), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                stringResource(Res.string.plannor_account_review_separate_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (review.reason == SharedWorkSyncCoordinator.REVIEW_ACCESS_REMOVED) {
                TextButton(
                    onClick = {
                        if (review.localDeleted) onResolve(review.localWorkId, SharedWorkResolution.KEEP_LOCAL_ONLY)
                        else onKeepLocalOnly(review.localWorkId)
                    },
                    enabled = enabled,
                ) {
                    Text(
                        stringResource(
                            if (review.localDeleted) Res.string.plannor_account_review_leave_remote
                            else Res.string.plannor_account_review_keep_local,
                        ),
                    )
                }
            } else if (review.localDeleted) {
                if (!review.remoteAllocationsComplete && review.remoteDurationSeconds != null) {
                    TextButton(onClick = {
                        onResolve(review.localWorkId, SharedWorkResolution.KEEP_LOCAL_ONLY)
                    }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_leave_remote))
                    }
                } else if (review.remoteDurationSeconds == null || review.remoteWorkDate == null) {
                    TextButton(onClick = {
                        onResolve(review.localWorkId, SharedWorkResolution.KEEP_LOCAL_ONLY)
                    }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_dismiss))
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                        TextButton(onClick = {
                            onResolve(review.localWorkId, SharedWorkResolution.KEEP_TIMNOR)
                        }, enabled = enabled) {
                            Text(stringResource(Res.string.plannor_account_review_retry_deletion))
                        }
                        TextButton(onClick = {
                            onResolve(review.localWorkId, SharedWorkResolution.KEEP_LOCAL_ONLY)
                        }, enabled = enabled) {
                            Text(stringResource(Res.string.plannor_account_review_leave_remote))
                        }
                    }
                }
            } else if (review.remoteDurationSeconds == null || review.remoteWorkDate == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                    TextButton(onClick = {
                        onResolve(review.localWorkId, SharedWorkResolution.SHARE_AGAIN)
                    }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_share_again))
                    }
                    TextButton(onClick = { onKeepLocalOnly(review.localWorkId) }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_keep_local))
                    }
                }
            } else if (!review.remoteAllocationsComplete) {
                TextButton(onClick = { onKeepLocalOnly(review.localWorkId) }, enabled = enabled) {
                    Text(stringResource(Res.string.plannor_account_review_keep_local))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                    TextButton(onClick = {
                        onResolve(review.localWorkId, SharedWorkResolution.KEEP_TIMNOR)
                    }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_keep_timnor))
                    }
                    if (review.managedAllocationPresent && review.projectId == review.remoteProjectId) {
                        TextButton(onClick = {
                            onResolve(review.localWorkId, SharedWorkResolution.USE_PLANNOR)
                        }, enabled = enabled) {
                            Text(stringResource(Res.string.plannor_account_review_use_plannor))
                        }
                    }
                    TextButton(onClick = { onKeepLocalOnly(review.localWorkId) }, enabled = enabled) {
                        Text(stringResource(Res.string.plannor_account_review_keep_local))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannorAccountProjectCard(
    project: PlannorProjectSelection,
    localProjectNames: Map<Int, String>,
    enabled: Boolean,
    onSelected: (Boolean) -> Unit,
    onLinked: (Int?) -> Unit,
    onAddToTimnor: () -> Unit,
) {
    var expanded by remember(project.projectId) { mutableStateOf(false) }
    val linkedName = project.linkedLocalProjectId?.let(localProjectNames::get)
    val displayName = if (project.available) project.name else stringResource(Res.string.plannor_account_project_unavailable)
    val selectionLabel = stringResource(
        if (project.selected) Res.string.plannor_account_project_checked else Res.string.plannor_account_project_unchecked,
        displayName,
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.timnorSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.extraSmall),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = project.selected,
                    onCheckedChange = onSelected,
                    enabled = enabled && !project.archived,
                    modifier = Modifier.semantics { contentDescription = selectionLabel },
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(displayName, style = MaterialTheme.typography.titleSmall)
                    val context = if (project.available) listOfNotNull(project.organizationName, project.contextLabel)
                        .filter(String::isNotBlank)
                        .joinToString(" · ") else ""
                    if (context.isNotBlank()) {
                        Text(
                            stringResource(Res.string.plannor_account_context, context),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.extraSmall)) {
                if (linkedName == null && project.selected && !project.archived) {
                    Button(onClick = onAddToTimnor, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.plannor_account_add_project))
                    }
                }
                OutlinedButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                    Icon(painterResource(Res.drawable.plannor_link_24), contentDescription = null,
                        modifier = Modifier.padding(end = MaterialTheme.timnorSpacing.small).size(20.dp))
                    Text(if (linkedName == null) stringResource(Res.string.plannor_profile_link_project)
                        else stringResource(Res.string.plannor_profile_linked_project, linkedName),
                        modifier = Modifier.weight(1f))
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.plannor_account_no_link)) },
                        onClick = { expanded = false; onLinked(null) },
                    )
                    localProjectNames.toList().sortedBy { it.second.lowercase() }.forEach { (localId, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = { expanded = false; onLinked(localId) },
                        )
                    }
                }
            }
        }
    }
}
