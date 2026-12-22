# 06 — KMP target and compatibility assessment

Prerequisite: task 05 complete. **Gate:** user has selected the next target (iOS, desktop, or another explicitly named platform) and the intended scope. Record build and test environment availability; do not assume iOS can be validated on Windows.

Inventory actual dependencies and classify each by common and platform support. Investigate mutually compatible stable versions of Kotlin, AGP, Gradle, Compose Multiplatform, Room, KSP, lifecycle, navigation, Lottie and test tooling using current primary documentation. Do not assume a version upgrade or Room 3 is required. Review Android-specific foreground services, notifications, file APIs, sharing, Apache POI, `java.time`, resources and navigation. Identify behavioral differences and platform constraints.

Write a concise migration decision record in this folder: target and scope, dependency/version compatibility evidence with links, proposed module/source-set boundaries, data and backup strategy, platform behavior, testing environments and risks. Reconcile proposed changes with project architecture guidance; if guidance must evolve, propose a precise update before implementing it. Split large tasks into sequential slices in the handoff. No production code or dependency changes in this task.

Exit when the target, architecture and validation strategy are concrete enough to implement. Missing user decisions or required environments remain explicit blockers.
