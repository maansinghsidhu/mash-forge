package com.northfield.mashforge.ui.screens

import android.app.Activity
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
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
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
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.domain.model.HopUse
import com.northfield.mashforge.ui.MashForgeUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoilColorStep(
    state: MashForgeUiState,
    onAddHop: (String, Double, Double, Int, HopUse) -> Unit,
    onRemoveHop: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportBeerXml: () -> Unit,
    onExportPdf: (Activity) -> Unit,
    onOpenPro: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var showAddHopDialog by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Tinseth IBU & Morey SRM Card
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
                    text = stringResource(R.string.boil_heading),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricPill(
                        label = stringResource(R.string.metric_est_og),
                        value = "%.3f".format(state.boilSummary.estimatedOg),
                        modifier = Modifier.testTag("metric_est_og"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_tinseth_ibu),
                        value = "${state.boilSummary.totalIbu}",
                        modifier = Modifier.testTag("metric_tinseth_ibu"),
                    )
                    MetricPill(
                        label = stringResource(R.string.metric_morey_srm),
                        value = "${state.boilSummary.moreySrm}",
                        modifier = Modifier.testTag("metric_morey_srm"),
                    )
                    MetricPill(stringResource(R.string.metric_ebc), "${state.boilSummary.ebc}")
                }
            }
        }

        // Hop Schedule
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
                            R.string.hop_schedule_heading,
                            state.activeRecipe.hopSchedule.size,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedButton(
                        onClick = { showAddHopDialog = true },
                        modifier = Modifier.testTag("btn_add_hop"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(
                            text = stringResource(R.string.btn_add_hop),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                state.activeRecipe.hopSchedule.forEach { hop ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hop.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${hop.weightGrams} g · ${hop.alphaAcidPercent}% AA · " +
                                    "${hop.boilMinutes}m (${hop.use.name})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onRemoveHop(hop.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.cd_remove_item, hop.name),
                            )
                        }
                    }
                }
            }
        }

        // Export & Spec Sheet Card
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
                    text = stringResource(R.string.brew_sheet_export_heading),
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier.testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Text(
                            text = stringResource(R.string.btn_csv_report),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = onExportBeerXml,
                        modifier = Modifier.testTag("btn_export_beerxml"),
                    ) {
                        Text(stringResource(R.string.btn_beerxml))
                    }
                    Button(
                        onClick = {
                            if (state.entitlement.tier == AppTier.PRO && activity != null) {
                                onExportPdf(activity)
                            } else {
                                onOpenPro()
                            }
                        },
                        modifier = Modifier.testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                        Text(
                            text = if (state.entitlement.tier == AppTier.PRO) {
                                stringResource(R.string.btn_pdf_sheet)
                            } else {
                                stringResource(R.string.btn_pro_pdf)
                            },
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }
    }

    if (showAddHopDialog) {
        AddHopDialog(
            onDismiss = { showAddHopDialog = false },
            onAdd = { name, grams, alpha, mins, use ->
                onAddHop(name, grams, alpha, mins, use)
                showAddHopDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHopDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Double, Double, Int, HopUse) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var grams by rememberSaveable { mutableStateOf("28.0") }
    var alpha by rememberSaveable { mutableStateOf("11.0") }
    var mins by rememberSaveable { mutableStateOf("15") }
    var use by rememberSaveable { mutableStateOf(HopUse.BOIL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_hop_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_hop_variety)) },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = grams,
                        onValueChange = { grams = it },
                        label = { Text(stringResource(R.string.label_weight_g)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = alpha,
                        onValueChange = { alpha = it },
                        label = { Text(stringResource(R.string.label_aa_percent)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = mins,
                        onValueChange = { mins = it },
                        label = { Text(stringResource(R.string.label_minutes_short)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HopUse.entries.forEach { hopUse ->
                        FilterChip(
                            selected = use == hopUse,
                            onClick = { use = hopUse },
                            label = { Text(hopUse.name) },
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
                        grams.toDoubleOrNull() ?: 28.0,
                        alpha.toDoubleOrNull() ?: 10.0,
                        mins.toIntOrNull() ?: 15,
                        use,
                    )
                },
            ) {
                Text(stringResource(R.string.btn_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        },
    )
}
