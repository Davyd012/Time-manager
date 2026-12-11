package no.timnor.app.shared.features.root.presentation.newProject.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import no.timnor.app.shared.domain.project.MAX_HOURLY_RATE_ORE
import no.timnor.app.shared.domain.project.formatPayAmount
import no.timnor.app.shared.generated.resources.project_custom_weekend_rate
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.invalid_hourly_rate
import no.timnor.app.shared.generated.resources.project_hourly_rate
import no.timnor.app.shared.generated.resources.project_hourly_rate_unit
import no.timnor.app.shared.generated.resources.project_weekend_rate
import no.timnor.app.shared.domain.project.parseHourlyRateOre
import no.timnor.app.shared.generated.resources.project_payment_optional
import no.timnor.app.shared.platform.locale.localizedDecimalSeparator
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProjectHourlyRateField(
    rate: String?,
    weekendRate: String?,
    isError: Boolean,
    onRateChange: (String?) -> Unit,
    onWeekendRateChange: (String?) -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MaterialTheme.timnorSpacing.small),
        ) {
            RateSwitch(
                title = stringResource(Res.string.project_payment_optional),
                style = MaterialTheme.typography.titleMedium,
                checked = rate != null,
                onCheckedChange = { onRateChange(if (it) "" else null) },
            )
            if (rate != null) {
                RateSwitch(
                    title = stringResource(Res.string.project_custom_weekend_rate),
                    style = MaterialTheme.typography.bodyMedium,
                    checked = weekendRate != null,
                    onCheckedChange = { onWeekendRateChange(if (it) "" else null) },
                )
                ProjectRateInputs(rate, weekendRate, isError, onRateChange, onWeekendRateChange)
            }
        }
    }
}

@Composable
private fun RateSwitch(title: String, style: TextStyle, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ).minimumInteractiveComponentSize(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), style = style)
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ProjectRateInputs(
    rate: String,
    weekendRate: String?,
    isError: Boolean,
    onRateChange: (String) -> Unit,
    onWeekendRateChange: (String) -> Unit,
) {
    val regularLabel = stringResource(Res.string.project_hourly_rate)
    val weekendLabel = stringResource(Res.string.project_weekend_rate)
    val unit = stringResource(Res.string.project_hourly_rate_unit)
    val spacing = MaterialTheme.timnorSpacing
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyLarge
    fun textWidth(text: String) = with(density) { textMeasurer.measure(text, style = style).size.width.toDp() }
    val longestValue = formatPayAmount(MAX_HOURLY_RATE_ORE.toLong(), localizedDecimalSeparator().toString())
    val fieldWidth = maxOf(
        textWidth(regularLabel),
        textWidth(weekendLabel),
        textWidth(longestValue) + textWidth(unit) + spacing.extraSmall,
    ) + spacing.medium * 2
    val fields: @Composable (Modifier) -> Unit = { modifier ->
        RateInput(rate, regularLabel, unit, isError, onRateChange, modifier)
        if (weekendRate != null) RateInput(weekendRate, weekendLabel, unit, isError, onWeekendRateChange, modifier)
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = spacing.small)) {
        if (weekendRate != null && maxWidth >= fieldWidth * 2 + spacing.small) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                fields(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                fields(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RateInput(
    rate: String,
    label: String,
    unit: String,
    showError: Boolean,
    onRateChange: (String) -> Unit,
    modifier: Modifier,
) {
    val decimalSeparator = localizedDecimalSeparator()
    var input by remember { mutableStateOf(TextFieldValue(rate.replace('.', decimalSeparator))) }
    val focusManager = LocalFocusManager.current
    val invalid = showError && parseHourlyRateOre(rate) == null
    OutlinedTextField(
        value = input,
        onValueChange = {
            input = it
            onRateChange(it.text)
        },
        modifier = modifier,
        label = { Text(label) },
        suffix = { Text(unit) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        singleLine = true,
        isError = invalid,
        supportingText = if (invalid) {
            { Text(stringResource(Res.string.invalid_hourly_rate)) }
        } else null,
    )
}
