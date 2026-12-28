package no.timnor.app.core.repository

import no.timnor.app.shared.data.persistence.WorkProjectMove
import no.timnor.app.shared.data.persistence.workProjectMove
import no.timnor.app.shared.features.shared_hours.domain.PersonalTimeEntry
import no.timnor.app.shared.features.shared_hours.domain.ProjectTimeAllocation
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOperation
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOutcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SharedWorkRelocationTest {
    private val intent = SharedWorkIntent(
        accountId = 7, localWorkId = 30, sourceId = "stable", createKey = "create",
        projectId = 9, localProjectId = 3, localVersion = 2, workDate = "2026-12-22",
        durationSeconds = 5400, privateNote = "private", queuedVersion = 1,
        relocationTargetProjectId = 9,
    )
    private val baseline = SharedWorkBaseline(
        entryId = "entry", entryRevision = 4, allocationId = "allocation", allocationRevision = 3,
        entryDurationSeconds = 5400, allocationDurationSeconds = 5400, allocationTracksEntry = true,
        entryWorkDate = intent.workDate, entryPrivateNote = intent.privateNote, allocationProjectId = 8,
    )
    private val entry = PersonalTimeEntry(7, "entry", intent.workDate, 5400, 5400, 4, "private", "stable")
    private val allocation = ProjectTimeAllocation(7, "allocation", "entry", 8, null, intent.workDate, 5400, null, 3)

    @Test fun storageBoundaryCases() {
        assertEquals(WorkProjectMove.NONE, workProjectMove(false, true, true))
        assertEquals(WorkProjectMove.NONE, workProjectMove(true, false, false))
        assertEquals(WorkProjectMove.TO_CLOUD, workProjectMove(true, false, true))
        assertEquals(WorkProjectMove.TO_LOCAL, workProjectMove(true, true, false))
        assertEquals(WorkProjectMove.BETWEEN_CLOUD, workProjectMove(true, true, true))
    }

    @Test fun commandPreservesIdAndRevisionAndPrivateNote() {
        val request = assertNotNull(relocationRequest(intent, baseline, entry, listOf(allocation), "key"))
        assertEquals(SharedTimeOperation.RELOCATE, request.operation)
        assertEquals("entry", request.entryId)
        assertEquals("allocation", request.allocationId)
        assertEquals(4, request.entryRevision)
        assertEquals(3, request.allocationRevision)
        assertEquals(9, request.projectId)
        assertEquals("key", request.atomicIdempotencyKey)
        assertEquals("private", request.privateNote)
        assertNull(request.sharedNote)
        assertEquals(request, relocationRequest(intent, baseline, entry, listOf(allocation), "key"))
        assertEquals(0, relocationRequest(intent.copy(relocationTargetProjectId = 0),
            baseline, entry, listOf(allocation), "local")?.projectId)
    }

    @Test fun refusesAmbiguityAndConcurrentChanges() {
        for (candidate in listOf(null, entry.copy(accountId = 8), entry.copy(sourceWorkId = "wrong"),
                entry.copy(revision = 5), entry.copy(allocatedSeconds = 2700), entry.copy(privateNote = "remote"))) {
            assertNull(relocationRequest(intent, baseline, candidate, listOf(allocation), "key"))
        }
        for (allocations in listOf(emptyList(), listOf(allocation, allocation.copy(allocationId = "other")),
                listOf(allocation.copy(projectId = 99)), listOf(allocation.copy(revision = 4)),
                listOf(allocation.copy(durationSeconds = 2700)))) {
            assertNull(relocationRequest(intent, baseline, entry, allocations, "key"))
        }
    }

    @Test fun onlyVerifiedAtomicResultRebases() {
        val request = assertNotNull(relocationRequest(intent, baseline, entry, listOf(allocation), "key"))
        val result = request.copy(outcome = SharedTimeOutcome.SUCCEEDED, entryRevision = 5)
        val moved = allocation.copy(projectId = 9, revision = 4)
        assertNull(relocatedBaseline(request, baseline, entry.copy(revision = 5), listOf(moved)))
        assertNull(relocatedBaseline(result, baseline, entry, listOf(moved)))
        assertNull(relocatedBaseline(result, baseline, entry.copy(revision = 5), listOf(allocation)))
        assertNull(relocatedBaseline(result, baseline, entry.copy(revision = 5), listOf(moved.copy(allocationId = "new"))))
        val confirmed = assertNotNull(relocatedBaseline(result, baseline, entry.copy(revision = 5), listOf(moved)))
        assertEquals("entry", confirmed.entryId)
        assertEquals("allocation", confirmed.allocationId)
        assertEquals(9, confirmed.allocationProjectId)
        assertEquals(5400L, confirmed.entryDurationSeconds)
        assertEquals(5, confirmed.entryRevision)
    }
}
