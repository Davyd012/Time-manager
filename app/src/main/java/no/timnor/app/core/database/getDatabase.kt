package no.timnor.app.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS `shared_hours_record` (
                `accountId` INTEGER NOT NULL,
                `recordType` TEXT NOT NULL,
                `recordKey` TEXT NOT NULL,
                `payloadJson` TEXT NOT NULL,
                `updatedAtUtc` TEXT NOT NULL,
                PRIMARY KEY(`accountId`, `recordType`, `recordKey`)
            )""".trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_shared_hours_record_accountId_recordType` " +
                "ON `shared_hours_record` (`accountId`, `recordType`)",
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Project` ADD COLUMN `hourlyRateOre` INTEGER")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Work` ADD COLUMN `appliedHourlyRateOre` INTEGER")
        db.execSQL(
            """UPDATE `Work` SET `appliedHourlyRateOre` = (
                SELECT `hourlyRateOre` FROM `Project` WHERE `Project`.`id` = `Work`.`project`
            )""".trimIndent(),
        )
        db.execSQL("ALTER TABLE `Project` ADD COLUMN `weekendHourlyRateOre` INTEGER")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Work` ADD COLUMN `enteredEndMinute` INTEGER")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Project ADD COLUMN weeklySchedule TEXT")
    }
}

fun getDatabase(context: Context): Database =
    Room.databaseBuilder<Database>(
        context.applicationContext,
        context.getDatabasePath("work.db").absolutePath,
    ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6).build()
