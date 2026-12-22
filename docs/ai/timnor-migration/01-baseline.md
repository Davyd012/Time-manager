# 01 — Baseline and decisions

## Scope

Inspect project instructions, source sets, build, tests, exported Room schemas, database names, backup contract and working tree. Record current Android IDs, label, signing, versions and key user flows. Run an appropriate baseline build and existing tests using the Gradle wrapper; identify available emulator/device and screenshot infrastructure. Do not fix unrelated failures.

Determine whether the old application ID has been published, distributed, or has data that must be retained. Establish the intended next platform and available build environment. Use repository evidence where available; ask the user for facts that cannot be inferred. Record the distinction between confirmed facts and assumptions.

## Exit gate

Baseline results and unresolved questions are in `HANDOFF.md`. Task 02 can proceed while distribution and target decisions are pending; tasks 04 and 06 cannot pass their respective decision gates without them. Do not change code, IDs, dependencies or persisted formats in this task.
