package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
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
import no.timnor.app.shared.ui.theme.timnorDimensions
import androidx.compose.ui.semantics.semantics
import no.timnor.app.shared.features.shared_hours.domain.PlannorAccountUiState
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.move_work_review
import no.timnor.app.shared.generated.resources.move_work_retry
import no.timnor.app.shared.generated.resources.plannor_account_context
import no.timnor.app.shared.generated.resources.plannor_account_no_link
import no.timnor.app.shared.generated.resources.plannor_account_projects
import no.timnor.app.shared.generated.resources.plannor_profile_empty_projects
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.info
import no.timnor.app.shared.generated.resources.refresh
import no.timnor.app.shared.generated.resources.plannor_account_refresh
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
import no.timnor.app.shared.generated.resources.plannor_account_sync_check_complete
import no.timnor.app.shared.generated.resources.plannor_account_sync_success
import no.timnor.app.shared.generated.resources.plannor_account_syncing
import no.timnor.app.shared.features.shared_hours.domain.AccountSyncPhase
import no.timnor.app.shared.features.shared_hours.domain.AccountSyncPresentation
import no.timnor.app.shared.features.shared_hours.domain.accountSyncPresentation
import no.timnor.app.shared.features.shared_hours.domain.canAddToTimnor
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
    val spacing = MaterialTheme.timnorSpacing
    val session = state.session
    val sync = accountSyncPresentation(state.syncing, state.syncStatus)
    val localProjectNames = remember(state.localProjects) { state.localProjects.associate { it.id to it.name } }
    val hintProjectId = state.projects.firstOrNull { it.available && !it.archived && it.linkedLocalProjectId == null }?.projectId
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        if (session == null) {
            item(key = "sign-in") {
                PlannorSignInForm(state.identifier, state.password, state.loading,
                    onIdentifierChange, onPasswordChange, onSignIn, errorMessage)
            }
        } else {
            item(key = "profile") {
                PlannorProfileCard(session.username, state.projects.count { it.selected && !it.archived })
            }
            if (state.loading) item(key = "loading") { CircularProgressIndicator() }
            if (errorMessage != null) item(key = "error") {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            if (sync.phase != AccountSyncPhase.Hidden) item(key = "sync") {
                AccountSyncCard(sync, onRetrySync)
            }
            if (state.reviewItems.isNotEmpty()) {
                item(key = "review-header") {
                    Text(stringResource(Res.string.plannor_account_review_title), style = MaterialTheme.typography.titleSmall)
                }
                items(state.reviewItems, key = { "review-${it.localWorkId}" }) { review ->
                    SharedWorkReviewCard(review, !state.loading, onKeepLocalOnly, onResolveSharedWork)
                }
            }
            item(key = "projects-header") {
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
            }
            items(state.projects, key = { "project-${it.projectId}" }) { project ->
                PlannorAccountProjectCard(
                    project = project,
                    localProjectNames = localProjectNames,
                    enabled = !state.loading,
                    onSelected = { onProjectSelected(project.projectId, it) },
                    onLinked = { onProjectLinked(project.projectId, it) },
                    onAddToTimnor = { onAddProjectToTimnor(project.projectId) },
                    hintEnabled = project.projectId == hintProjectId && !state.loading && errorMessage == null,
                )
            }
            item(key = "privacy") { PlannorPrivacyDisclosure() }
            item(key = "sign-out") { PlannorDisconnectAction(!state.loading, onSignOut) }
        }
    }
}

@Composable
private fun AccountSyncCard(state: AccountSyncPresentation, onRetry: () -> Unit) {
    val text = when (state.phase) {
        AccountSyncPhase.Hidden -> return
        AccountSyncPhase.Syncing -> stringResource(Res.string.plannor_account_syncing)
        AccountSyncPhase.Failed -> stringResource(Res.string.plannor_account_sync_error)
        AccountSyncPhase.Review -> stringResource(Res.string.plannor_account_sync_review, state.reviewCount)
        AccountSyncPhase.Pending -> stringResource(Res.string.plannor_account_sync_pending)
        AccountSyncPhase.Ready -> stringResource(if (state.showConfirmedHint) Res.string.plannor_account_sync_success
            else Res.string.plannor_account_sync_check_complete)
    }
    val spacing = MaterialTheme.timnorSpacing
    val dimensions = MaterialTheme.timnorDimensions
    val colors = MaterialTheme.colorScheme
    val tint = if (state.phase == AccountSyncPhase.Failed || state.phase == AccountSyncPhase.Review) colors.error
        else colors.onSurfaceVariant
    Surface(color = colors.surfaceContainerLow, shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().then(plannorHintAnchor(PlannorHint.Sync, enabled = state.showConfirmedHint))) {
        Column(Modifier.padding(spacing.medium), verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalAlignment = Alignment.CenterVertically) {
                if (state.phase == AccountSyncPhase.Syncing) {
                    CircularProgressIndicator(Modifier.size(dimensions.mediumIcon), strokeWidth = dimensions.progressStrokeWidth)
                } else {
                    Icon(painterResource(if (state.canRetry) Res.drawable.info else Res.drawable.done), null,
                        modifier = Modifier.size(dimensions.mediumIcon), tint = tint)
                }
                Text(text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = tint)
            }
            if (state.canRetry) TextButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.plannor_account_sync_retry))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
                SharedWorkSyncCoordinator.REVIEW_RELOCATION -> Res.string.move_work_review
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
            if (review.reason == SharedWorkSyncCoordinator.REVIEW_RELOCATION) {
                TextButton(onClick = { onResolve(review.localWorkId, SharedWorkResolution.KEEP_TIMNOR) },
                    enabled = enabled) { Text(stringResource(Res.string.move_work_retry)) }
            } else if (review.reason == SharedWorkSyncCoordinator.REVIEW_ACCESS_REMOVED) {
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
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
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
                FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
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
                FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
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
    hintEnabled: Boolean = false,
) {
    var expanded by remember(project.projectId) { mutableStateOf(false) }
    val linkedName = project.linkedLocalProjectId?.let(localProjectNames::get)
    val displayName = if (project.available) project.name else stringResource(Res.string.plannor_account_project_unavailable)
    val selectionLabel = stringResource(
        if (project.selected) Res.string.plannor_account_project_checked else Res.string.plannor_account_project_unchecked,
        displayName,
    )
    Card(modifier = Modifier.fillMaxWidth().then(plannorHintAnchor(PlannorHint.ProjectActions,
        enabled = hintEnabled && !expanded))) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.timnorSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.extraSmall),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = project.selected,
                    onCheckedChange = onSelected,
                    enabled = enabled && (project.selected || project.available && !project.archived),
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
            Box(Modifier.fillMaxWidth()) {
                PlannorProjectActions(
                    projectName = displayName,
                    linkedName = linkedName,
                    isLinked = project.linkedLocalProjectId != null,
                    showAdd = project.canAddToTimnor(),
                    enabled = enabled && (project.available && !project.archived || project.linkedLocalProjectId != null),
                    onAdd = onAddToTimnor,
                    onOpenLink = { expanded = true },
                )
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.plannor_account_no_link)) },
                        onClick = { expanded = false; onLinked(null) },
                    )
                    localProjectNames.toList().sortedBy { it.second.lowercase() }.filter { project.available && !project.archived }.forEach { (localId, name) ->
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
