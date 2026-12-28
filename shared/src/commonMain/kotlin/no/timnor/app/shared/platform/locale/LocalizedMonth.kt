package no.timnor.app.shared.platform.locale

import androidx.compose.runtime.Composable
import kotlinx.datetime.Month
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.calendar_date_months
import org.jetbrains.compose.resources.stringArrayResource

/** Month name within a date; Russian uses the genitive instead of the standalone form. */
@Composable
internal fun dateMonthName(month: Month): String =
    stringArrayResource(Res.array.calendar_date_months)[month.ordinal]
