# 10 — Isolate platform services

Prerequisite: task 09 complete. Inspect real call sites and preserve existing behavior.

Define minimal interfaces for the agreed target's required platform operations, such as stopwatch lifecycle, notifications, document selection, sharing and spreadsheet export. Refactor one service boundary per session, retaining existing Android implementations and tests. Keep Android `Context`, `Uri`, services and file APIs out of common contracts. Do not introduce a second implementation that only pretends to work.

Explicitly document Android and target background timer semantics and differences; verify platform capabilities rather than promising equivalence. Validate Android behavior and target compilation after each slice. Exit when required boundaries are in place and the handoff lists remaining target implementations.
