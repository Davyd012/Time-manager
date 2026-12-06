package no.timnor.app.core.database.project

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import no.timnor.app.shared.domain.work.WeeklyWorkSchedule

@Entity
data class Project(
    val description: String = "",
    val name: String = "",
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hourlyRateOre: Int? = null,
    val weekendHourlyRateOre: Int? = null,
    @field:TypeConverters(WeeklyWorkScheduleConverter::class)
    val weeklySchedule: WeeklyWorkSchedule? = null,
)
