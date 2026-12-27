package com.northfield.mashforge.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.R
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.model.GrainCategory
import com.northfield.mashforge.nativebridge.BrewTimerNotifier
import com.northfield.mashforge.ui.MashForgeUiState
import com.northfield.mashforge.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MashStrikeStep(
    state: MashForgeUiState,
    onUpdateMashTargetC: (Double) -> Unit,
    onUpdateGrainTempC: (Double) -> Unit,
    onUpdateThickness: (Double) -> Unit,
    onAddGrain: (String, Double, Double, GrainCategory) -> Unit,
    onRemoveGrain: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onNextTimerStep: () -> Unit,
) {
    val context = LocalContext.current
    val isMetric = state.preferences.useMetricUnits
    var showAddGrainDialog by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ ->
        onToggleTimer()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Palmer Strike Water Infusion Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_strike_infusion"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.mash_strike_heading),
                    style = MaterialTheme.typography.titleMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mash_target_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateMashTargetC(state.activeRecipe.mashTargetTempC - 1.0) },
                            modifier = Modifier.testTag("btn_mash_temp_minus"),
                        ) { Text("-") }
                        Text(
                            text = formatTemp(state.activeRecipe.mashTargetTempC, isMetric),
                            style = TabularMetricStyle,
                            modifier = Modifier.testTag("text_mash_target_temp"),
                        )
                        OutlinedButton(
                            onClick = { onUpdateMashTargetC(state.activeRecipe.mashTargetTempC + 1.0) },
                            modifier = Modifier.testTag("btn_mash_temp_plus"),
                        ) { Text("+") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mash_grain_temp_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateGrainTempC(state.activeRecipe.grainTempC - 1.0) },
                        ) { Text("-") }
                        Text(
                            text = formatTemp(state.activeRecipe.grainTempC, isMetric),
                            style = TabularMetricStyle,
                        )
                        OutlinedButton(
                            onClick = { onUpdateGrainTempC(state.activeRecipe.grainTempC + 1.0) },
                        ) { Text("+") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.mash_ratio_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateThickness(state.activeRecipe.mashThicknessLPerKg - 0.2) },
                        ) { Text("-") }
                        Text(
                            text = "${"%.1f".format(state.activeRecipe.mashThicknessLPerKg)}",
                            style = TabularMetricStyle,
                        )
                        OutlinedButton(
                            onClick = { onUpdateThickness(state.activeRecipe.mashThicknessLPerKg + 0.2) },
                        ) { Text("+") }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricPill(
                        label = stringResource(R.string.metric_strike_temp),
                        value = formatTemp(state.mashResult.strikeTempC, isMetric),
                        modifier = Modifier.testTag("text_strike_temp"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_mash_water),
                        value = formatVolume(state.mashResult.mashWaterLiters, isMetric),
                        modifier = Modifier.testTag("text_mash_water_vol"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_sparge_water),
                        value = formatVolume(state.mashResult.spargeWaterLiters, isMetric),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_tun_volume),
                        value = formatVolume(state.mashResult.totalMashVolumeLiters, isMetric),
                    )
                }
            }
        }

        // Brew-Day Stepper Timer + Notification Superpower
        val currentStep = state.timerState.steps.getOrNull(state.timerState.activeStepIndex)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val totalSteps = state.timerState.steps.size.coerceAtLeast(1)
                        Text(
                            text = stringResource(
                                R.string.brew_step_counter,
                                state.timerState.activeStepIndex + 1,
                                totalSteps,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = currentStep?.title ?: stringResource(R.string.brew_step_default),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = currentStep?.detail ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val mins = state.timerState.remainingSeconds / 60
                    val secs = state.timerState.remainingSeconds % 60
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = {
                            if (!state.timerState.isRunning &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !BrewTimerNotifier.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleTimer()
                            }
                        },
                        modifier = Modifier.testTag("btn_start_brew_timer"),
                    ) {
                        val timerIcon =
                            if (state.timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow
                        Icon(
                            imageVector = timerIcon,
                            contentDescription = null,
                        )
                        Text(
                            text = if (state.timerState.isRunning) {
                                stringResource(R.string.btn_pause_timer)
                            } else {
                                stringResource(R.string.btn_start_timer)
                            },
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = onNextTimerStep,
                        modifier = Modifier.testTag("btn_next_brew_step"),
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null)
                        Text(
                            text = stringResource(R.string.btn_next_step),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }

        // Grain Bill Editor
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.grain_bill_heading,
                            state.activeRecipe.grainBill.size,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedButton(
                        onClick = { showAddGrainDialog = true },
                        modifier = Modifier.testTag("btn_add_grain"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(
                            text = stringResource(R.string.btn_add_malt),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }

                state.activeRecipe.grainBill.forEach { grain ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(grain.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${grain.weightKg} kg · ${grain.lovibond}°L · ${grain.category.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (state.activeRecipe.grainBill.size > 1) {
                            IconButton(onClick = { onRemoveGrain(grain.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = stringResource(R.string.cd_remove_item, grain.name),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGrainDialog) {
        AddGrainDialog(
            onDismiss = { showAddGrainDialog = false },
            onAdd = { name, kg, lovibond, cat ->
                onAddGrain(name, kg, lovibond, cat)
                showAddGrainDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddGrainDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Double, Double, GrainCategory) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var kg by rememberSaveable { mutableStateOf("0.5") }
    var lov by rememberSaveable { mutableStateOf("40.0") }
    var category by rememberSaveable { mutableStateOf(GrainCategory.CRYSTAL_CARAMEL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_grain_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_malt_name)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_grain_name"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kg,
                        onValueChange = { kg = it },
                        label = { Text(stringResource(R.string.label_weight_kg)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = lov,
                        onValueChange = { lov = it },
                        label = { Text(stringResource(R.string.label_lovibond)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GrainCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.name) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        name,
                        kg.toDoubleOrNull() ?: 0.5,
                        lov.toDoubleOrNull() ?: 10.0,
                        category,
                    )
                },
                modifier = Modifier.testTag("btn_confirm_add_grain"),
            ) {
                Text(stringResource(R.string.btn_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        },
    )
}

fun formatTemp(tempC: Double, isMetric: Boolean): String =
    if (isMetric) {
        "${"%.1f".format(tempC)}°C"
    } else {
        "${BrewChemistryEngine.celsiusToFahrenheit(tempC)}°F"
    }

fun formatVolume(liters: Double, isMetric: Boolean): String =
    if (isMetric) {
        "${"%.1f".format(liters)} L"
    } else {
        "${BrewChemistryEngine.litersToGallons(liters)} gal"
    }
