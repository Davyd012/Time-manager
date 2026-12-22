# 14 — Share screens incrementally

Prerequisite: task 13 complete. Work on one screen or a small coherent component group per session.

Move eligible UI, navigation integration and resources into shared code following the accepted design and architecture. Use stateless composables and event callbacks where appropriate; isolate platform pickers, sharing and other integrations. Preserve labels, localization, accessibility, theme and interaction behavior. Do not redesign the app during migration.

For each slice, compile both targets, run relevant tests, and visually compare Android against the baseline; verify target rendering where its environment exists. Record completed screens, remaining screens and any platform differences in the handoff. Exit only when the agreed shared UI scope is complete and validated.
