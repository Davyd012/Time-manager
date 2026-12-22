# 12 — Share feature state and business logic

Prerequisite: task 11 complete. Follow architecture guidance and the accepted KMP decision record.

Choose one feature per session. Move its platform-independent state, repository contracts and business logic to common code; use supported lifecycle APIs where appropriate, or keep a platform adapter if needed. Maintain typed navigation boundaries and avoid platform types in common code. Integrate Android first, then compile/test the agreed target. Preserve state and observable behavior.

Use existing tests and focused behavior tests with fakes where needed. Record each completed feature and those remaining. Exit when the agreed set of feature logic is shared and checks pass; avoid an all-at-once rewrite.
