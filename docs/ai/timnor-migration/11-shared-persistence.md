# 11 — Persistence and data compatibility

Prerequisite: task 10 complete. Follow the persistence decision record; sharing Room is optional if a platform boundary better fits the supported targets.

Inventory actual database path, schema versions, migrations, converters, transactions and backup schema. Preserve the Android database filename and path, historical schemas and data. If moving Room to common code, configure supported Room/KSP/SQLite APIs for each target and implement platform-specific builders. Migrate in small sequential slices; do not combine a storage engine change with a schema redesign without a separate, explicit decision.

Test opening representative existing Android databases and migration from supported schemas, restoring old backups, and round-tripping representative project and work data. Verify target persistence where the toolchain is available. Never use destructive migration as a substitute for compatibility. Record schema and backup evidence; exit only when data safety checks pass.
