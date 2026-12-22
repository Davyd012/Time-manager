# 04 — Application ID decision and transition

Prerequisite: task 03 complete. **Gate:** confirmed distribution status and the user's decision about any existing users and data. Do not guess.

If the user confirms that changing IDs is safe, set the production `applicationId` to `no.timnor.app` and retain `.debug`. If the old ID has users, present the consequences and a concrete backup/restore transition, then implement only the path the user explicitly chooses. Keeping the old ID while using the Timnor name and Kotlin package is a valid outcome. A changed ID creates a separate installation; it cannot automatically read the old app's private storage or update that app.

Review ID-derived authorities, intents, deep links, notification actions and build variants. Verify actual merged application IDs and build both variants. Where the ID changes and old installations exist, verify an old-version backup can be restored in the new installation, including representative projects and work entries; retain the old installation until verification. Document unsupported cases and avoid destructive actions. Record the decision, evidence, migration instructions and results in the handoff.
