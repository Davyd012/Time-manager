package no.timnor.app.core.repository

import no.timnor.app.shared.features.shared_hours.domain.PersonalTimeEntry
import no.timnor.app.shared.features.shared_hours.domain.ProjectTimeAllocation
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOperation
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOutcome
import no.timnor.app.shared.features.shared_hours.domain.SharedTimeOutboxItem

/** Relocate only an exclusively owned, fully allocated entry. Never delete first and re-create. */
fun relocationRequest(
    intent: SharedWorkIntent,
    baseline: SharedWorkBaseline,
    entry: PersonalTimeEntry?,
    allocations: List<ProjectTimeAllocation>,
    key: String,
): SharedTimeOutboxItem? {
    val target = intent.relocationTargetProjectId ?: return null
    val current = entry ?: return null
    val allocation = allocations.singleOrNull() ?: return null
    if (intent.deleted || intent.durationSeconds <= 0 || current.accountId != intent.accountId ||
        current.sourceWorkId != intent.sourceId || current.serverId != baseline.entryId ||
        current.revision != baseline.entryRevision || current.durationSeconds != baseline.entryDurationSeconds ||
        current.workDate != baseline.entryWorkDate || current.privateNote != baseline.entryPrivateNote ||
        current.allocatedSeconds != current.durationSeconds || allocation.accountId != intent.accountId ||
        allocation.entryId != current.serverId || allocation.allocationId != baseline.allocationId ||
        allocation.revision != baseline.allocationRevision || allocation.workDate != current.workDate || allocation.projectId != baseline.allocationProjectId ||
        allocation.taskId != baseline.allocationTaskId || allocation.durationSeconds != current.durationSeconds ||
        allocation.durationSeconds != baseline.allocationDurationSeconds ||
        (baseline.allocationSnapshots.isNotEmpty() && baseline.allocationSnapshots.singleOrNull()?.sharedNote != allocation.sharedNote)
    ) return null
    return SharedTimeOutboxItem(
        accountId = intent.accountId,
        operation = SharedTimeOperation.RELOCATE,
        outcome = SharedTimeOutcome.PENDING,
        entryId = current.serverId, entryRevision = current.revision,
        allocationId = allocation.allocationId, allocationRevision = allocation.revision,
        projectId = target, taskId = intent.taskId, sourceId = intent.sourceId,
        workDate = intent.workDate, durationSeconds = intent.durationSeconds,
        privateNote = intent.privateNote.ifBlank { null }, sharedNote = allocation.sharedNote,
        atomicIdempotencyKey = key,
    )
}

fun relocatedBaseline(
    command: SharedTimeOutboxItem,
    baseline: SharedWorkBaseline,
    entry: PersonalTimeEntry?,
    allocations: List<ProjectTimeAllocation>,
): SharedWorkBaseline? {
    if (command.operation != SharedTimeOperation.RELOCATE ||
        command.outcome != SharedTimeOutcome.SUCCEEDED || command.projectId <= 0) return null
    val current = entry ?: return null
    val allocation = allocations.singleOrNull() ?: return null
    if (current.accountId != command.accountId || current.serverId != baseline.entryId ||
        current.sourceWorkId != command.sourceId || current.revision != command.entryRevision ||
        current.revision != baseline.entryRevision + 1 || current.workDate != command.workDate ||
        current.privateNote != command.privateNote || current.durationSeconds != command.durationSeconds ||
        current.allocatedSeconds != current.durationSeconds || allocation.accountId != command.accountId ||
        allocation.entryId != current.serverId || allocation.allocationId != baseline.allocationId ||
        allocation.revision != (baseline.allocationRevision ?: return null) + 1 ||
        allocation.projectId != command.projectId || allocation.workDate != current.workDate || allocation.taskId != command.taskId ||
        allocation.durationSeconds != current.durationSeconds || allocation.sharedNote != command.sharedNote
    ) return null
    return SharedWorkBaseline(
        entryId = current.serverId, entryRevision = current.revision,
        allocationId = allocation.allocationId, allocationRevision = allocation.revision,
        entryDurationSeconds = current.durationSeconds, allocationDurationSeconds = allocation.durationSeconds,
        allocationTaskId = allocation.taskId, allocationTracksEntry = true,
        entryWorkDate = current.workDate, entryPrivateNote = current.privateNote,
        allocationProjectId = allocation.projectId,
        allocationSnapshots = listOf(SharedWorkAllocationSnapshot(
            allocation.allocationId, allocation.revision, allocation.projectId, allocation.taskId,
            allocation.durationSeconds, allocation.sharedNote,
        )),
    )
}
