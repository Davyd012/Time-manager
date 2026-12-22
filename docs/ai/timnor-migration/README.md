# Timnor migration: session index

Run **one numbered task per fresh session**, in order. Do not combine tasks. Each file is a self-contained session prompt; read this index and `HANDOFF.md` first. Task boundaries are designed to keep sessions small, but cannot guarantee a particular context length. If a task grows too large, stop at a safe checkpoint, document what remains, and resume that same task in a fresh session. Never skip an unfinished task.

Start each session with:

> Read `AGENTS.md`, `CAVEMAN.md`, `docs/ai/timnor-migration/README.md`, `docs/ai/timnor-migration/HANDOFF.md`, and task `NN`. Implement only that task. Preserve all existing user changes. Follow its gates and update the handoff before stopping.

Use Windows Command Prompt syntax for all commands. Apply relevant `docs/ai` guidance. Inspect current files and `git status` before editing; the initial working tree already contains user changes, including backup and stopwatch work. Do not reset, discard, overwrite, or commit other work without explicit authorization. Do not assume the initial observations below remain current.

## Order

| Task | Session outcome |
| --- | --- |
| [01](01-baseline.md) | Inventory, baseline checks and release/distribution decisions |
| [02](02-identity.md) | Visible Timnor name and identity inventory |
| [03](03-package.md) | Kotlin package and Android namespace |
| [04](04-application-id.md) | Application ID decision and safe transition |
| [05](05-android-acceptance.md) | Android rename acceptance and data verification |
| [06](06-kmp-assessment.md) | Choose target and assess KMP compatibility |
| [07](07-kmp-foundation.md) | Introduce a minimal shared module |
| [08](08-shared-domain.md) | Move a small, pure domain slice |
| [09](09-shared-time.md) | Shared date/time strategy and migration |
| [10](10-platform-boundaries.md) | Define and isolate platform services |
| [11](11-shared-persistence.md) | Persistence strategy and safe data migration |
| [12](12-shared-state.md) | Share feature state and business logic incrementally |
| [13](13-compose-foundation.md) | Compose Multiplatform foundation and resources |
| [14](14-compose-screens.md) | Share UI incrementally |
| [15](15-target-platform.md) | Implement the agreed additional platform |
| [16](16-final-acceptance.md) | Cross-platform acceptance and remaining release work |

Tasks 08, 09, 11, 12, 14 and 15 may need multiple **sequential** sessions. Their documents define small slices and stopping rules; update the handoff after each slice and do not advance until the task's exit criteria are met. If a prerequisite cannot be met, record the blocker and do independent work only within the current task. Ask the user when a decision or external environment is required; do not invent an answer.

## Completion contract

Each session must update `HANDOFF.md` with: task/slice and status; decisions and evidence; files changed; exact checks and results; unrun checks and reason; data/compatibility impact; next specific action; and blockers. Report the same essentials to the user. Run only relevant checks and stop when they pass; do not mask failures. Use existing tests and add focused coverage where data migration or behavior needs it. Do not mark a task complete with unmet required checks; document environment limitations honestly.

No new branding assets, publishing, app-store changes, domain registration, or release signing are authorized by this plan. Plan or report these separately. Never claim availability or ownership of `timnor.no`; `no.timnor.app` is the requested identifier, subject to the distribution gate.
