package no.timnor.app.core.database.project

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import no.timnor.app.shared.domain.work.WeeklyWorkSchedule

class WeeklyWorkScheduleConverter {
    @TypeConverter
    fun encode(schedule: WeeklyWorkSchedule?): String? =
        schedule?.let { Json.encodeToString(WeeklyWorkSchedule.serializer(), it) }

    @TypeConverter
    fun decode(schedule: String?): WeeklyWorkSchedule? =
        schedule?.let { Json.decodeFromString(WeeklyWorkSchedule.serializer(), it) }
}
