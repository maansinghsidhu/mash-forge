package com.northfield.mashforge.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.R
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.model.WaterIonProfile
import com.northfield.mashforge.ui.AiScannerState
import com.northfield.mashforge.ui.MashForgeUiState
import com.northfield.mashforge.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterLabStep(
    state: MashForgeUiState,
    onSelectWaterProfile: (WaterIonProfile) -> Unit,
    onUpdateCustomWater: (WaterIonProfile) -> Unit,
    onUpdateTargetPh: (Double) -> Unit,
    onTogglePhosphoric: (Boolean) -> Unit,
    onAiInputText: (String) -> Unit,
    onRunAiParse: (String?, Bitmap?) -> Unit,
    onApplyAiResult: () -> Unit,
    onOpenPro: () -> Unit,
) {
    val context = LocalContext.current
    var showCustomWaterDialog by rememberSaveable { mutableStateOf(false) }
    var showAiScannerDialog by rememberSaveable { mutableStateOf(false) }
    val isMetric = state.preferences.useMetricUnits

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val bitmap = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
            if (bitmap != null) {
                onRunAiParse(null, bitmap)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Source Water Profile Selector
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.water_source_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    TextButton(
                        onClick = { showCustomWaterDialog = true },
                        modifier = Modifier.testTag("btn_edit_water_ions"),
                    ) {
                        Text(stringResource(R.string.btn_edit_ions))
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.waterProfiles.take(6).forEach { profile ->
                        FilterChip(
                            selected = state.activeRecipe.sourceWater.id == profile.id,
                            onClick = { onSelectWaterProfile(profile) },
                            label = { Text(profile.name) },
                            modifier = Modifier.testTag("water_chip_${profile.id}"),
                        )
                    }
                }

                val src = state.activeRecipe.sourceWater
                Text(
                    text = stringResource(
                        R.string.water_source_ppm_summary,
                        src.calciumPpm.toInt(),
                        src.magnesiumPpm.toInt(),
                        src.sodiumPpm.toInt(),
                        src.chloridePpm.toInt(),
                        src.sulfatePpm.toInt(),
                        src.bicarbonatePpm.toInt(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Pro AI Water Report & Grain Scanner Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = stringResource(R.string.ai_scanner_title),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = if (state.entitlement.tier == AppTier.PRO) {
                                stringResource(R.string.ai_scanner_desc_pro)
                            } else {
                                stringResource(R.string.ai_scanner_desc_free)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = {
                            if (state.entitlement.tier == AppTier.PRO) {
                                showAiScannerDialog = !showAiScannerDialog
                            } else {
                                onOpenPro()
                            }
                        },
                        modifier = Modifier.testTag("btn_open_ai_scanner"),
                    ) {
                        val label =
                            if (state.entitlement.tier != AppTier.PRO) {
                                stringResource(R.string.btn_scanner_pro)
                            } else if (showAiScannerDialog) {
                                stringResource(R.string.btn_scanner_hide)
                            } else {
                                stringResource(R.string.btn_scanner_scan)
                            }
                        Text(label)
                    }
                }

                if (showAiScannerDialog && state.entitlement.tier == AppTier.PRO) {
                    AiWaterScannerPanel(
                        aiState = state.aiScanner,
                        onInputChange = onAiInputText,
                        onPickImage = { imagePicker.launch("image/*") },
                        onRunSample = {
                            onRunAiParse(
                                "Denver Marston Report: Ca 34 ppm, Mg 9 ppm, Na 22 ppm, " +
                                    "Cl 27 ppm, SO4 52 ppm, HCO3 78 ppm",
                                null,
                            )
                        },
                        onRunParse = { onRunAiParse(null, null) },
                        onApply = {
                            onApplyAiResult()
                            showAiScannerDialog = false
                        },
                    )
                }
            }
        }

        // Salt & Acid Additions Result Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_salt_additions"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.water_solver_heading),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.water_ra_format,
                            state.saltPlan.residualAlkalinityCaCo3.toString(),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                // Target Mash pH stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.water_target_ph_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateTargetPh(state.activeRecipe.targetMashPh - 0.05) },
                            modifier = Modifier.testTag("btn_ph_minus"),
                        ) { Text("-") }
                        Text(
                            text = "${"%.2f".format(state.activeRecipe.targetMashPh)}",
                            style = TabularMetricStyle,
                        )
                        OutlinedButton(
                            onClick = { onUpdateTargetPh(state.activeRecipe.targetMashPh + 0.05) },
                            modifier = Modifier.testTag("btn_ph_plus"),
                        ) { Text("+") }
                    }
                }

                // Acid selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.activeRecipe.usePhosphoricAcid) {
                            stringResource(R.string.acid_phosphoric_10)
                        } else {
                            stringResource(R.string.acid_lactic_88)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = state.activeRecipe.usePhosphoricAcid,
                        onCheckedChange = onTogglePhosphoric,
                        modifier = Modifier.testTag("toggle_phosphoric_acid"),
                    )
                }

                // Salt Addition Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val gypsumText = if (isMetric) {
                        "${state.saltPlan.gypsumGrams} g"
                    } else {
                        "${BrewChemistryEngine.gramsToOunces(state.saltPlan.gypsumGrams)} oz"
                    }
                    val cacl2Text = if (isMetric) {
                        "${state.saltPlan.calciumChlorideGrams} g"
                    } else {
                        "${BrewChemistryEngine.gramsToOunces(state.saltPlan.calciumChlorideGrams)} oz"
                    }
                    val epsomText = if (isMetric) {
                        "${state.saltPlan.epsomGrams} g"
                    } else {
                        "${BrewChemistryEngine.gramsToOunces(state.saltPlan.epsomGrams)} oz"
                    }

                    MetricPill(
                        stringResource(R.string.metric_gypsum),
                        gypsumText,
                        Modifier.testTag("metric_gypsum"),
                    )
                    MetricPill(
                        stringResource(R.string.metric_cacl2),
                        cacl2Text,
                        Modifier.testTag("metric_cacl2"),
                    )
                    MetricPill(
                        stringResource(R.string.metric_epsom),
                        epsomText,
                        Modifier.testTag("metric_epsom"),
                    )
                    if (state.activeRecipe.usePhosphoricAcid) {
                        MetricPill(
                            label = stringResource(R.string.metric_phosphoric_10),
                            value = "${state.saltPlan.phosphoricAcid10Ml} mL",
                            modifier = Modifier.testTag("metric_acid"),
                        )
                    } else {
                        MetricPill(
                            label = stringResource(R.string.metric_lactic_88),
                            value = "${state.saltPlan.lacticAcid88Ml} mL",
                            modifier = Modifier.testTag("metric_acid"),
                        )
                    }
                }
            }
        }
    }

    if (showCustomWaterDialog) {
        EditWaterIonsDialog(
            initial = state.activeRecipe.sourceWater,
            onDismiss = { showCustomWaterDialog = false },
            onSave = { updated ->
                onUpdateCustomWater(updated)
                showCustomWaterDialog = false
            },
        )
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EditWaterIonsDialog(
    initial: WaterIonProfile,
    onDismiss: () -> Unit,
    onSave: (WaterIonProfile) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial.name) }
    var ca by rememberSaveable { mutableStateOf(initial.calciumPpm.toString()) }
    var mg by rememberSaveable { mutableStateOf(initial.magnesiumPpm.toString()) }
    var na by rememberSaveable { mutableStateOf(initial.sodiumPpm.toString()) }
    var cl by rememberSaveable { mutableStateOf(initial.chloridePpm.toString()) }
    var so4 by rememberSaveable { mutableStateOf(initial.sulfatePpm.toString()) }
    var hco3 by rememberSaveable { mutableStateOf(initial.bicarbonatePpm.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_edit_water_title)) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_profile_name)) },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IonField("Ca²⁺", ca, { ca = it }, Modifier.weight(1f))
                    IonField("Mg²⁺", mg, { mg = it }, Modifier.weight(1f))
                    IonField("Na⁺", na, { na = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IonField("Cl⁻", cl, { cl = it }, Modifier.weight(1f))
                    IonField("SO₄²⁻", so4, { so4 = it }, Modifier.weight(1f))
                    IonField("HCO₃⁻", hco3, { hco3 = it }, Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            val defaultCustomName = stringResource(R.string.default_custom_water_name)
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            id = "custom_${System.currentTimeMillis()}",
                            name = name.trim().take(50).ifBlank { defaultCustomName },
                            calciumPpm = ca.toDoubleOrNull()?.coerceIn(0.0, 600.0) ?: initial.calciumPpm,
                            magnesiumPpm = mg.toDoubleOrNull()?.coerceIn(0.0, 200.0) ?: initial.magnesiumPpm,
                            sodiumPpm = na.toDoubleOrNull()?.coerceIn(0.0, 300.0) ?: initial.sodiumPpm,
                            chloridePpm = cl.toDoubleOrNull()?.coerceIn(0.0, 600.0) ?: initial.chloridePpm,
                            sulfatePpm = so4.toDoubleOrNull()?.coerceIn(0.0, 1000.0) ?: initial.sulfatePpm,
                            bicarbonatePpm = hco3.toDoubleOrNull()?.coerceIn(0.0, 600.0) ?: initial.bicarbonatePpm,
                        ),
                    )
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_save_water_ions"),
            ) {
                Text(stringResource(R.string.btn_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        },
    )
}

@Composable
private fun IonField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiWaterScannerPanel(
    aiState: AiScannerState,
    onInputChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onRunSample: () -> Unit,
    onRunParse: () -> Unit,
    onApply: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = aiState.rawText,
            onValueChange = onInputChange,
            label = { Text(stringResource(R.string.label_paste_report)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_ai_report_text"),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedButton(onClick = onPickImage) {
                Text(stringResource(R.string.btn_pick_photo))
            }
            OutlinedButton(
                onClick = onRunSample,
                modifier = Modifier.testTag("btn_run_sample_ai"),
            ) {
                Text(stringResource(R.string.btn_sample_report))
            }
            Button(
                onClick = onRunParse,
                enabled = !aiState.isParsing,
                modifier = Modifier.testTag("btn_extract_ai"),
            ) {
                Text(stringResource(R.string.btn_extract))
            }
        }
        if (aiState.isParsing) {
            CircularProgressIndicator()
        }
        aiState.lastExtraction?.let { ext ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_extraction_result"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(ext.sourceName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Ca ${ext.calciumPpm} · Mg ${ext.magnesiumPpm} · Cl ${ext.chloridePpm} · " +
                            "SO₄ ${ext.sulfatePpm} · HCO₃ ${ext.bicarbonatePpm}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = ext.providerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Button(
                        onClick = onApply,
                        modifier = Modifier.testTag("btn_apply_ai_result"),
                    ) {
                        Text(stringResource(R.string.btn_apply_to_batch))
                    }
                }
            }
        }
        aiState.errorMessage?.let { err ->
            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
