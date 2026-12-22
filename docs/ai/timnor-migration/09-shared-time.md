# 09 — Shared date and time

Prerequisite: task 08 complete. Existing code uses `java.time` in models, UI and storage; inspect actual conversions and persisted values before editing.

Select compatible shared time APIs based on task 06, and document the mapping of local dates, instants, offsets, time zones and formatted values. Migrate one bounded slice per session. Preserve existing database and backup representations or implement explicit, tested conversions. Cover month/year boundaries, leap days, time zones and daylight-saving transitions as relevant to the affected behavior. Do not silently reinterpret existing work entries.

Run focused tests and both target builds for each slice. Record remaining usages and compatibility evidence in the handoff. Exit when time-related shared code required for the agreed target is migrated and old stored data and backups are verified.
