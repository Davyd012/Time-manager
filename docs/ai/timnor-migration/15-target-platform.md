# 15 — Complete the agreed target

Prerequisite: task 14 complete. Implement only the target agreed in task 06. One platform capability per session; retain a checklist in the handoff.

Provide real platform entry points and implementations for persistence, stopwatch and lifecycle, notifications, file selection, backup/restore, sharing and spreadsheet export as applicable. Verify the documented background behavior and limitations with platform documentation and actual testing. Do not assume Android foreground-service behavior exists on another OS. Preserve backup interchange compatibility and explicitly report any unsupported feature; do not silently remove functionality.

Build and test on the actual target toolchain, then exercise each capability on a suitable device or simulator. For iOS, use an available macOS/Xcode environment. Record commands, environment, results and remaining limitations. Exit only when the agreed feature scope is implemented and verified; environment or scope gaps remain blockers, not successful completion.
