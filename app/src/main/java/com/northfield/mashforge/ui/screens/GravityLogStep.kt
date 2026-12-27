package com.northfield.mashforge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.R
import com.northfield.mashforge.ui.MashForgeUiState
import com.northfield.mashforge.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GravityLogStep(
    state: MashForgeUiState,
    onUpdateRefractometer: (Double?, Double?, Double?, Double?, Double?, Double?) -> Unit,
    onLogSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onExportCsv: () -> Unit,
) {
    var ogBrixText by rememberSaveable(state.activeRecipe.id) {
        mutableStateOf(state.refractometerReading.originalBrix.toString())
    }
    var fgBrixText by rememberSaveable(state.activeRecipe.id) {
        mutableStateOf(state.refractometerReading.finalBrix.toString())
    }
    var wcfText by rememberSaveable(state.activeRecipe.id) {
        mutableStateOf(state.refractometerReading.wortCorrectionFactor.toString())
    }
    var hydroSgText by rememberSaveable { mutableStateOf(state.refractometerReading.rawHydrometerSg.toString()) }
    var hydroTempText by rememberSaveable {
        mutableStateOf(state.refractometerReading.sampleHydrometerTempC.toString())
    }
    var notesText by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Sean Terrill Fermented Refractometer Correction Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_refractometer_lab"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.abv_heading),
                    style = MaterialTheme.typography.titleMedium,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ogBrixText,
                        onValueChange = { v ->
                            ogBrixText = v
                            v.toDoubleOrNull()?.let { onUpdateRefractometer(it, null, null, null, null, null) }
                        },
                        label = { Text(stringResource(R.string.label_og_brix)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_og_brix"),
                    )
                    OutlinedTextField(
                        value = fgBrixText,
                        onValueChange = { v ->
                            fgBrixText = v
                            v.toDoubleOrNull()?.let { onUpdateRefractometer(null, it, null, null, null, null) }
                        },
                        label = { Text(stringResource(R.string.label_fg_brix)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_fg_brix"),
                    )
                    OutlinedTextField(
                        value = wcfText,
                        onValueChange = { v ->
                            wcfText = v
                            v.toDoubleOrNull()?.let { onUpdateRefractometer(null, null, it, null, null, null) }
                        },
                        label = { Text(stringResource(R.string.label_wcf)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("input_wcf"),
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricPill(
                        label = stringResource(R.string.metric_original_sg),
                        value = "%.3f".format(state.refractometerResult.originalGravitySg),
                        modifier = Modifier.testTag("text_corrected_og"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_terrill_fg),
                        value = "%.3f".format(state.refractometerResult.correctedFinalGravitySg),
                        modifier = Modifier.testTag("text_corrected_fg"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_abv_percent),
                        value = "${state.refractometerResult.abvPercent}%",
                        modifier = Modifier.testTag("text_calculated_abv"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_attenuation),
                        value = "${state.refractometerResult.apparentAttenuationPercent}%",
                    )
                }
            }
        }

        // Hydrometer Temperature Compensation Card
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
                Text(
                    text = stringResource(R.string.hydrometer_heading),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = hydroSgText,
                        onValueChange = { v ->
                            hydroSgText = v
                            v.toDoubleOrNull()?.let { onUpdateRefractometer(null, null, null, it, null, null) }
                        },
                        label = { Text(stringResource(R.string.label_measured_sg)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = hydroTempText,
                        onValueChange = { v ->
                            hydroTempText = v
                            v.toDoubleOrNull()?.let { onUpdateRefractometer(null, null, null, null, it, null) }
                        },
                        label = { Text(stringResource(R.string.label_sample_temp_c)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.label_corrected),
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = "%.3f".format(state.refractometerResult.tempCorrectedHydrometerSg),
                            style = TabularMetricStyle,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        // Batch Session Log & Export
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
                Text(
                    text = stringResource(R.string.log_export_heading),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text(stringResource(R.string.label_session_note)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_session_notes"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            onLogSession(notesText)
                            notesText = ""
                        },
                        modifier = Modifier.testTag("btn_log_session"),
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                        Text(
                            text = stringResource(R.string.btn_log_batch),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier.testTag("btn_export_csv_gravity"),
                    ) {
                        Text(stringResource(R.string.btn_export_csv_sheet))
                    }
                }

                if (state.sessions.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_logged_batches),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.sessions.forEach { session ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("session_row_${session.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.recipeName, style = MaterialTheme.typography.titleSmall)
                                    val ogStr = "%.3f".format(session.originalGravitySg)
                                    val fgStr = "%.3f".format(session.correctedFinalGravitySg)
                                    Text(
                                        text = "OG $ogStr -> FG $fgStr · ${session.abvPercent}% ABV · " +
                                            "pH ${session.predictedMashPh}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                    if (session.notes.isNotBlank()) {
                                        Text(
                                            text = session.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteSession(session.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.cd_delete_session),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
