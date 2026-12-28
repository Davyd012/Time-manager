package no.timnor.app.shared.features.shared_hours.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import no.timnor.app.core.repository.SharedWorkSyncStatus
import no.timnor.app.core.repository.SharedWriteResult
import no.timnor.app.core.repository.SharedWriteStatus

class PlannorAccountPresentationStateTest {
    @Test
    fun syncStateIsExplicitEvenWithoutPreviousStatus() {
        assertEquals(AccountSyncPhase.Hidden, accountSyncPresentation(false, null).phase)
        assertEquals(AccountSyncPhase.Syncing, accountSyncPresentation(true, null).phase)
        assertEquals(AccountSyncPhase.Ready, accountSyncPresentation(false, SharedWorkSyncStatus()).phase)
        assertFalse(accountSyncPresentation(false, SharedWorkSyncStatus()).showConfirmedHint)
    }

    @Test
    fun successHintRequiresConfirmedAllocationAndNoUnresolvedWrites() {
        val confirmed = SharedWriteResult("confirmed", SharedWriteStatus.SYNCED, projectTimeConfirmed = true)
        assertTrue(accountSyncPresentation(false, SharedWorkSyncStatus(listOf(confirmed))).showConfirmedHint)
        for (status in SharedWriteStatus.entries.filterNot { it == SharedWriteStatus.SYNCED }) {
            val unresolved = SharedWriteResult("pending", status, projectTimeConfirmed = true)
            val result = accountSyncPresentation(false, SharedWorkSyncStatus(listOf(confirmed, unresolved)))
            assertEquals(AccountSyncPhase.Pending, result.phase)
            assertTrue(result.canRetry)
            assertFalse(result.showConfirmedHint)
        }
        val ordinary = SharedWriteResult("ordinary", SharedWriteStatus.SYNCED)
        assertFalse(accountSyncPresentation(false, SharedWorkSyncStatus(listOf(ordinary))).showConfirmedHint)
        assertEquals(AccountSyncPhase.Failed, accountSyncPresentation(false,
            SharedWorkSyncStatus(listOf(confirmed), failed = true)).phase)
        val review = accountSyncPresentation(false, SharedWorkSyncStatus(listOf(confirmed), needsReview = 2))
        assertEquals(AccountSyncPhase.Review, review.phase)
        assertEquals(2, review.reviewCount)
        assertFalse(review.showConfirmedHint)
        assertFalse(accountSyncPresentation(true, SharedWorkSyncStatus(listOf(confirmed))).showConfirmedHint)
    }

    @Test
    fun addActionIsAvailableOnlyForSelectableUnlinkedProjects() {
        val base = PlannorProjectSelection(accountId = 1, projectId = 1, name = "Test", refreshedAtUtc = "test")
        for (selected in listOf(false, true)) for (available in listOf(false, true))
            for (archived in listOf(false, true)) for (linked in listOf(null, 9)) {
                val project = base.copy(selected = selected, available = available, archived = archived, linkedLocalProjectId = linked)
                assertEquals(selected && available && !archived && linked == null, project.canAddToTimnor())
            }
    }
}
