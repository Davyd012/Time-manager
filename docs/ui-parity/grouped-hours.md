# Grouped recorded hours

Home and Month View share the redesigned recorded-hours list. Each start hour appears as a heading (for example, 18:00), followed by one full-width card per entry. An entry crossing into another hour remains under its start hour. The list uses stable entry keys, 16 dp scroll content insets, 8 dp item spacing, and a subtle 4 dp marker on Home. Changing the selected day resets the list's scroll position.

The cards use the existing Material 3 surface and foreground roles, preserve editing, exact Home time ranges, pay, descriptions and shared-hour sync status. Identical linked/local names show a short Plannor badge; different linked names wrap. The project and duration use a row when the effective text width permits, otherwise a vertical stack. No persistence, sync, or API changes.

## Verification

- Common tests cover chronological groups, overlapping and overnight entries, empty input, and hour labels.
- Android UI regressions cover group heading placement, insets and full-width cards, narrow 200% text, scroll to later entries, pay, a long distinct cloud-project name, and pending sync feedback.
- Focused offline Kotlin/JVM harness using the actual grouping source and JVM date/storage substitutes passed 3,006 checks. The affected Compose files compiled against cached older Android Compose libraries with API stubs for unrelated app services/resources. This is not the pinned native build.
- Twelve contrast checks (six pairs per theme) passed, and Norwegian/English resource XML parsed with indexed plural placeholders.
- Native Android and iOS build and device acceptance remain outstanding. The pinned Gradle 9.5.0 download failed with a network-unreachable error. No APK or BuildShare enqueue.

Before release, run the platform commands in `docs/ai/timnor-migration/PLATFORM-BUILDS.md`, then verify Home and Month View at 320/390 dp, 100/150/200% font scale, light/dark, day switching after scrolling, tapping the final card, long names, and the copy-hours action. Existing server-side sync release gates remain unchanged.
