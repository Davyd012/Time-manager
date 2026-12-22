# 03 — Kotlin package and Android namespace

Prerequisite: task 02 complete. The application ID is deliberately independent of this task.

Audit references that depend on package or namespace, including manifest components, generated `R`/`BuildConfig`, tests, scripts, screenshot tooling, serialization and Room schema locations. Refactor Kotlin package declarations, imports, source/test paths and Android namespace to `no.timnor.app`, preserving behavior. Preserve the existing application ID and debug suffix. Keep historical exported Room schemas and add any required compatible schema location without rewriting migration history. Check generated class references and relative manifest names.

Build Android and run relevant unit, instrumented and screenshot checks available in the environment. Verify that persisted data and old backup fixtures remain readable; document any checks requiring a device. Record every compatibility-sensitive identifier and the result in the handoff. If a safe refactor cannot be verified, leave the task incomplete and explain why.
