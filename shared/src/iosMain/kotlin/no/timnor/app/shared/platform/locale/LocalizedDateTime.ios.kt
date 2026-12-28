package no.timnor.app.shared.platform.locale

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSLocale
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.format_locale_identifier
import no.timnor.app.shared.generated.resources.pay_decimal_separator
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun formatLocalizedDateTime(instant: Instant): String {
    val language = stringResource(Res.string.format_locale_identifier)
    val formatter = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = language)
    }
    formatter.dateStyle = NSDateFormatterMediumStyle
    formatter.timeStyle = NSDateFormatterMediumStyle
    return formatter.stringFromDate(instant.toNSDate())
}

@Composable
actual fun formatLocalizedWeekday(date: LocalDate): String {
    val language = stringResource(Res.string.format_locale_identifier)
    val formatter = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = language)
    }
    val weekday = formatter.weekdaySymbols.get((date.dayOfWeek.ordinal + 1) % 7) as? String ?: return ""
    return weekday.replaceFirstChar { character ->
        if (character.isLowerCase()) character.titlecase() else character.toString()
    }
}

@Composable
actual fun localizedDecimalSeparator(): Char =
    stringResource(Res.string.pay_decimal_separator).single()
