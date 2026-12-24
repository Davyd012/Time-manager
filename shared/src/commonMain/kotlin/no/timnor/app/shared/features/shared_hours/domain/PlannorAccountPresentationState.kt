package no.timnor.app.shared.features.shared_hours.domain

import no.timnor.app.core.repository.SharedWorkSyncStatus
import no.timnor.app.core.repository.SharedWriteStatus

enum class AccountSyncPhase { Hidden, Syncing, Failed, Review, Pending, Ready }

data class AccountSyncPresentation(
    val phase: AccountSyncPhase,
    val reviewCount: Int = 0,
    val showConfirmedHint: Boolean = false,
) {
    val canRetry: Boolean get() = phase in setOf(AccountSyncPhase.Failed, AccountSyncPhase.Review, AccountSyncPhase.Pending)
}

fun accountSyncPresentation(syncing: Boolean, status: SharedWorkSyncStatus?): AccountSyncPresentation {
    if (syncing) return AccountSyncPresentation(AccountSyncPhase.Syncing)
    if (status == null) return AccountSyncPresentation(AccountSyncPhase.Hidden)
    val pending = status.writes.any { it.status != SharedWriteStatus.SYNCED }
    return when {
        status.failed -> AccountSyncPresentation(AccountSyncPhase.Failed)
        status.needsReview > 0 -> AccountSyncPresentation(AccountSyncPhase.Review, status.needsReview)
        pending -> AccountSyncPresentation(AccountSyncPhase.Pending)
        else -> AccountSyncPresentation(AccountSyncPhase.Ready,
            showConfirmedHint = status.writes.any { it.status == SharedWriteStatus.SYNCED && it.projectTimeConfirmed })
    }
}

/** New local projects are created only for currently selectable, not-yet-linked remote projects. */
fun PlannorProjectSelection.canAddToTimnor(): Boolean =
    available && selected && !archived && linkedLocalProjectId == null
