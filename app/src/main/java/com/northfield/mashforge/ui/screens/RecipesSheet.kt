package com.northfield.mashforge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.R
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.WaterIonProfile

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipesAndMatrixScreen(
    recipes: List<BrewRecipe>,
    activeRecipeId: String,
    waterProfiles: List<WaterIonProfile>,
    tier: AppTier,
    onSelectRecipe: (String) -> Unit,
    onCreateRecipe: (String, String, Double) -> Boolean,
    onImportBeerXml: (String) -> Boolean,
    onOpenPro: () -> Unit,
    onBack: () -> Unit,
) {
    var showNewDialog by rememberSaveable { mutableStateOf(false) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.recipes_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_recipes_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { showNewDialog = true },
                    modifier = Modifier.testTag("btn_new_recipe"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(
                        text = stringResource(R.string.btn_new_batch),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                OutlinedButton(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.testTag("btn_import_beerxml"),
                ) {
                    Text(stringResource(R.string.btn_import_beerxml))
                }
            }

            recipes.forEach { recipe ->
                val isSelected = recipe.id == activeRecipeId
                Surface(
                    onClick = {
                        onSelectRecipe(recipe.id)
                        onBack()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_card_${recipe.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${recipe.styleName} · ${recipe.batchVolumeLiters} L · " +
                                    "Target pH ${recipe.targetMashPh}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.cd_active_recipe),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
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
                            text = stringResource(R.string.water_matrix_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (tier != AppTier.PRO) {
                            TextButton(onClick = onOpenPro) {
                                Text(stringResource(R.string.btn_pro_matrix))
                            }
                        }
                    }
                    if (tier == AppTier.PRO) {
                        waterProfiles.take(6).forEach { wp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = wp.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "Ca ${wp.calciumPpm.toInt()} · SO₄ ${wp.sulfatePpm.toInt()} · " +
                                        "Cl ${wp.chloridePpm.toInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.water_matrix_upsell),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showNewDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        var style by rememberSaveable { mutableStateOf("American IPA") }
        var volume by rememberSaveable { mutableStateOf("20.0") }
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text(stringResource(R.string.dialog_new_batch_title)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.label_batch_name)) },
                        singleLine = true,
                        modifier = Modifier.testTag("input_new_recipe_name"),
                    )
                    OutlinedTextField(
                        value = style,
                        onValueChange = { style = it },
                        label = { Text(stringResource(R.string.label_bjcp_style)) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = volume,
                        onValueChange = { volume = it },
                        label = { Text(stringResource(R.string.label_batch_volume_l)) },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val created = onCreateRecipe(name, style, volume.toDoubleOrNull() ?: 20.0)
                        showNewDialog = false
                        if (created) onBack() else onOpenPro()
                    },
                    modifier = Modifier.testTag("btn_confirm_new_recipe"),
                ) {
                    Text(stringResource(R.string.btn_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewDialog = false }) { Text(stringResource(R.string.btn_cancel)) }
            },
        )
    }

    if (showImportDialog) {
        var xmlText by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(stringResource(R.string.dialog_import_beerxml_title)) },
            text = {
                OutlinedTextField(
                    value = xmlText,
                    onValueChange = { xmlText = it },
                    label = { Text(stringResource(R.string.label_paste_beerxml)) },
                    minLines = 4,
                    maxLines = 8,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onImportBeerXml(xmlText)) {
                            showImportDialog = false
                            onBack()
                        }
                    },
                ) {
                    Text(stringResource(R.string.btn_import))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(stringResource(R.string.btn_cancel)) }
            },
        )
    }
}
