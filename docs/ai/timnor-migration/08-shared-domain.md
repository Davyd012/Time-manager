# 08 — Share a small pure domain slice

Prerequisite: task 07 complete. Review the task 06 decision record and architecture guidance.

Choose one coherent platform-independent model or calculation and its tests. Move it to common code with the smallest necessary API changes; connect Android to the shared implementation. Do not move Android types or modify persistence formats. Verify the same behavior on Android and compile/test the target. Repeat in separate sessions for further independent pure slices, recording each in the handoff.

Exit when the agreed pure domain scope is shared, its focused tests pass, Android remains functional, and both targets compile. If a slice reveals platform or data coupling, defer it to the relevant later task rather than expanding the session.
