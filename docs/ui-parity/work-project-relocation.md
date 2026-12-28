# Moving registered hours between Timnor and Plannor

## Client behavior

Changing an existing time registration's project is a move, never a second local
row. The shared home and month editor use Material 3 confirmation dialogs for
crossing storage boundaries, with Norwegian/English resources. Cancel preserves
the draft for further editing (no network request). Local-to-local saves normally.
Cloud-to-cloud is submitted without an extra dialog, but requires atomic server
relocation. Cross-account and unconfirmed moves are rejected in persistence.
Rows with pending synchronization must settle first. A pending relocation keeps its
existing local ID and is not applied a second time. The sync indicator and review
screen expose retry, and no legacy delete-first cloud project transfer is allowed.
No server endpoint is called for a purely local move.

Local-to-cloud uses the existing atomic create+allocate endpoint, with the local
row and intent persisted in the same storage mutation. Android uses the historical
source-ID identity for an existing offline row; known prior historical imports are
not duplicated. A previously imported entry requires review, and should be
allocated through its existing identity rather than creating a second entry.

Cloud-to-local stores the local row first and requests an atomic deletion of the
exclusive, fully allocated cloud entry; it only drops local sync bookkeeping on
a successful command and complete owner snapshot showing the entry removed.
Cloud-to-cloud preserves both server IDs and revisions: no separate delete and
create. Private note stays owner-private. Existing project-shared note remains
unchanged. Split/multiple allocations, a missing or stale baseline, access loss,
changed remote state and mismatched responses are review cases. Do not deploy
the relocation client to production before the server contract is deployed
and its integration tests pass. A missing endpoint is a recoverable failed
command, not a completed sync.

## Required backend work (new proposed endpoint, not deployed)

`POST /me/time-entries/{entryId}/relocate` under the same API prefix as the
existing owner-only time-entry endpoints. JSON:

```json
{
  "idempotencyKey": "opaque-command-uuid",
  "sourceId": "existing-stable-source-id",
  "expectedEntryRevision": 4,
  "allocationId": "existing-allocation-id",
  "expectedAllocationRevision": 3,
  "targetProjectId": 9,
  "taskId": null,
  "durationSeconds": 5400,
  "workDate": "2026-12-22",
  "privateNote": "owner-only note"
}
```

For cloud-to-local, `targetProjectId: null` instead of a numeric ID; omit
taskId, durationSeconds, workDate, and privateNote. The client already
durably saved those values locally. For cloud-to-cloud, return the existing
`ApiEnvelope<RemoteTimeEntry>` shape, same entry ID and source ID, owner ID,
updated date, duration, allocatedSeconds, private note (owner only), entry
revision incremented exactly once. Preserve allocation ID, increment its
revision once, update its project/task/duration/date; preserve shared note.
For cloud-to-local, return HTTP 204 after committing removal of the entry
and its only allocation from active queries, with appropriate audit tombstone.
No partial success.

Use one DB transaction with locked entry/allocation rows.
* Authorize the authenticated owner, source-project and destination-project
  access and task membership; deny cross-account requests, invalid destinations
  and archived/inaccessible destinations. Do not accept client-supplied owner IDs.
* Check entry and allocation revisions, source identity, positive duration,
  exclusive full allocation and approval/payroll/locked state. Reject split
  allocations rather than removing records held by other projects. Apply existing
  date/range/payroll rules. No automatic reassignment of task to another project.
* Store idempotency key + normalized request hash + exact successful result in
  the same transaction. Repeated identical keys return the original response
  (including after removal); a different body under the same key returns 409.
  Never treat a retry as a new move. Check idempotency before stale-revision checks.
* Recompute aggregates/project summaries and append change-feed events for both
  source and destination projects. For deletion, publish tombstones. Keep private
  note out of project projections and public change feeds.
* Use 403 for forbidden access; 409 for revision/locked/multi-allocation conflict;
  422 for validation. No mutation on any failure. Ensure timeout/retry is safe.
* Existing create+allocate must enforce unique active (owner, sourceId) and
  idempotency, including old historical-import IDs. For a previously imported
  unallocated entry, expose/reuse its identity through an explicit allocation
  flow; do not create a duplicate. A new move back to cloud after a confirmed
  removal must be allowed as a new active entry, not replay the old create.
* Ensure the owner full snapshot and project change cursors observe the committed
  transaction, even when the client reconnects on a different device.

## Release gate / end-to-end tests

- Local A → local B: same local ID, no request. Local → cloud: cancel/no request;
  confirm/one create; retry after lost response; verify owner/project totals.
- Cloud → cloud: same entry/allocation IDs, both project feeds updated, one
  mutation, task reset/validated, duration and private note preserved.
- Cloud → local: retain row and historical work data; transaction removes only
  authorized, unlocked exclusive allocation/entry. Offline/restart/lost response
  keeps pending marker; duplicate requests replay same result.
- Test stale revisions, two devices, revoked access, archived/locked/approved
  time, multiple allocations, historical import, duplicate key/body change,
  sign-out/reconnect, app restart, and relocation response mismatch.
- Test both mobile platforms, home/month, small screen, 200% font, light/dark,
  and keyboard. Live backend/device tests remain required.
