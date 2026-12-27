package com.northfield.mashforge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.mashforge.R
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.ui.components.MashWaterVisualizerCanvas
import com.northfield.mashforge.ui.screens.BoilColorStep
import com.northfield.mashforge.ui.screens.GravityLogStep
import com.northfield.mashforge.ui.screens.MashStrikeStep
import com.northfield.mashforge.ui.screens.ProPaywallScreen
import com.northfield.mashforge.ui.screens.RecipesAndMatrixScreen
import com.northfield.mashforge.ui.screens.SettingsSyncScreen
import com.northfield.mashforge.ui.screens.WaterLabStep
import com.northfield.mashforge.ui.theme.MashForgeTheme

private enum class LabDestination {
    WORKBENCH,
    RECIPES,
    PRO_PAYWALL,
    SETTINGS_SYNC,
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MashForgeApp(viewModel: MashForgeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var destination by rememberSaveable { mutableStateOf(LabDestination.WORKBENCH) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    BackHandler(enabled = destination != LabDestination.WORKBENCH) {
        destination = LabDestination.WORKBENCH
    }

    MashForgeTheme(useDynamicColor = state.preferences.useDynamicColor) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            when (destination) {
                LabDestination.PRO_PAYWALL -> {
                    ProPaywallScreen(
                        entitlement = state.entitlement,
                        products = state.products,
                        isDebugPreviewAllowed = viewModel.isDebugPreviewAllowed,
                        onPurchase = viewModel::launchPurchase,
                        onRestorePurchases = viewModel::refreshEntitlements,
                        onToggleDebugPreview = viewModel::setDebugProPreview,
                        onBack = { destination = LabDestination.WORKBENCH },
                    )
                }

                LabDestination.SETTINGS_SYNC -> {
                    SettingsSyncScreen(
                        preferences = state.preferences,
                        entitlement = state.entitlement,
                        cloudSync = state.cloudSync,
                        isDebugPreviewAllowed = viewModel.isDebugPreviewAllowed,
                        onToggleMetric = viewModel::setUseMetricUnits,
                        onToggleDynamicColor = viewModel::setUseDynamicColor,
                        onToggleDebugPreview = viewModel::setDebugProPreview,
                        onGoogleSignIn = viewModel::signInWithGoogle,
                        onSignOut = viewModel::signOut,
                        onSyncNow = viewModel::syncCloudNow,
                        onOpenPro = { destination = LabDestination.PRO_PAYWALL },
                        onBack = { destination = LabDestination.WORKBENCH },
                    )
                }

                LabDestination.RECIPES -> {
                    RecipesAndMatrixScreen(
                        recipes = state.recipes,
                        activeRecipeId = state.activeRecipe.id,
                        waterProfiles = state.waterProfiles,
                        tier = state.entitlement.tier,
                        onSelectRecipe = viewModel::selectRecipe,
                        onCreateRecipe = viewModel::createNewRecipe,
                        onImportBeerXml = viewModel::importBeerXml,
                        onOpenPro = { destination = LabDestination.PRO_PAYWALL },
                        onBack = { destination = LabDestination.WORKBENCH },
                    )
                }

                LabDestination.WORKBENCH -> {
                    val isWidePane = LocalConfiguration.current.screenWidthDp >= 600
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            InstrumentHeaderBar(
                                recipeName = state.activeRecipe.name,
                                styleName = state.activeRecipe.styleName,
                                isPro = state.entitlement.tier == AppTier.PRO,
                                onOpenRecipes = { destination = LabDestination.RECIPES },
                                onOpenPro = { destination = LabDestination.PRO_PAYWALL },
                                onOpenSettings = { destination = LabDestination.SETTINGS_SYNC },
                            )
                        },
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 14.dp),
                        ) {
                            // 4-Stage Brew-Day Stepper Rail
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .testTag("stepper_rail"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                BrewLabStep.entries.forEach { step ->
                                    val stepLabel = when (step) {
                                        BrewLabStep.WATER -> stringResource(R.string.step_water)
                                        BrewLabStep.MASH -> stringResource(R.string.step_mash)
                                        BrewLabStep.BOIL -> stringResource(R.string.step_boil)
                                        BrewLabStep.GRAVITY -> stringResource(R.string.step_abv)
                                    }
                                    FilterChip(
                                        selected = state.selectedStep == step,
                                        onClick = { viewModel.selectStep(step) },
                                        label = {
                                            Text(
                                                text = stringResource(
                                                    R.string.step_tab_format,
                                                    step.index + 1,
                                                    stepLabel,
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier.testTag("step_tab_${step.shortLabel.lowercase()}"),
                                    )
                                }
                            }

                            if (isWidePane) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(0.44f)
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        MashWaterVisualizerCanvas(
                                            targetBalance01 = state.activeRecipe.targetSulfateBalance,
                                            saltPlan = state.saltPlan,
                                            boilSummary = state.boilSummary,
                                            onBalanceChange = viewModel::updateWaterBalance,
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(0.56f)
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        ActiveStepContent(
                                            state = state,
                                            viewModel = viewModel,
                                            onOpenPro = { destination = LabDestination.PRO_PAYWALL },
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    if (state.selectedStep == BrewLabStep.WATER ||
                                        state.selectedStep == BrewLabStep.BOIL
                                    ) {
                                        MashWaterVisualizerCanvas(
                                            targetBalance01 = state.activeRecipe.targetSulfateBalance,
                                            saltPlan = state.saltPlan,
                                            boilSummary = state.boilSummary,
                                            onBalanceChange = viewModel::updateWaterBalance,
                                        )
                                    }
                                    ActiveStepContent(
                                        state = state,
                                        viewModel = viewModel,
                                        onOpenPro = { destination = LabDestination.PRO_PAYWALL },
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (state.exportedPreviewText != null) {
                AlertDialog(
                    onDismissRequest = viewModel::dismissExportPreview,
                    title = {
                        Text(
                            state.exportedPreviewTitle
                                ?: stringResource(R.string.dialog_export_preview_title),
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .semantics { testTagsAsResourceId = true },
                        ) {
                            Text(
                                text = state.exportedPreviewText.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("text_export_preview_body"),
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = viewModel::dismissExportPreview,
                            modifier = Modifier
                                .semantics { testTagsAsResourceId = true }
                                .testTag("btn_close_export_preview"),
                        ) {
                            Text(stringResource(R.string.btn_done))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun InstrumentHeaderBar(
    recipeName: String,
    styleName: String,
    isPro: Boolean,
    onOpenRecipes: () -> Unit,
    onOpenPro: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("top_instrument_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = onOpenRecipes,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_recipe_drawer"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = stringResource(R.string.cd_recipes),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = recipeName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = styleName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Surface(
                onClick = onOpenPro,
                shape = RoundedCornerShape(12.dp),
                color = if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.testTag("btn_open_pro"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = stringResource(R.string.cd_mashforge_pro),
                        tint = if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPro) {
                            stringResource(R.string.badge_pro_active)
                        } else {
                            stringResource(R.string.btn_go_pro)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        color = if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("btn_open_settings"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_settings_sync),
                )
            }
        }
    }
}

@Composable
private fun ActiveStepContent(
    state: MashForgeUiState,
    viewModel: MashForgeViewModel,
    onOpenPro: () -> Unit,
) {
    when (state.selectedStep) {
        BrewLabStep.WATER -> {
            WaterLabStep(
                state = state,
                onSelectWaterProfile = viewModel::selectSourceWater,
                onUpdateCustomWater = viewModel::selectSourceWater,
                onUpdateTargetPh = viewModel::updateTargetMashPh,
                onTogglePhosphoric = viewModel::togglePhosphoricAcid,
                onAiInputText = viewModel::updateAiInputText,
                onRunAiParse = viewModel::runAiWaterReportParse,
                onApplyAiResult = viewModel::applyAiExtraction,
                onOpenPro = onOpenPro,
            )
        }

        BrewLabStep.MASH -> {
            MashStrikeStep(
                state = state,
                onUpdateMashTargetC = { temp ->
                    viewModel.updateActiveRecipe {
                        it.copy(mashTargetTempC = temp.coerceIn(50.0, 78.0))
                    }
                },
                onUpdateGrainTempC = { temp ->
                    viewModel.updateActiveRecipe {
                        it.copy(grainTempC = temp.coerceIn(0.0, 40.0))
                    }
                },
                onUpdateThickness = { ratio ->
                    viewModel.updateActiveRecipe {
                        it.copy(mashThicknessLPerKg = ratio.coerceIn(1.8, 5.5))
                    }
                },
                onAddGrain = viewModel::addGrain,
                onRemoveGrain = viewModel::removeGrain,
                onToggleTimer = viewModel::toggleTimer,
                onNextTimerStep = viewModel::advanceBrewStep,
            )
        }

        BrewLabStep.BOIL -> {
            BoilColorStep(
                state = state,
                onAddHop = viewModel::addHop,
                onRemoveHop = viewModel::removeHop,
                onExportCsv = viewModel::generateCsvExportPreview,
                onExportBeerXml = viewModel::generateBeerXmlExportPreview,
                onExportPdf = viewModel::shareBrewPdf,
                onOpenPro = onOpenPro,
            )
        }

        BrewLabStep.GRAVITY -> {
            GravityLogStep(
                state = state,
                onUpdateRefractometer = viewModel::updateRefractometer,
                onLogSession = viewModel::logBrewSession,
                onDeleteSession = viewModel::deleteBrewSession,
                onExportCsv = viewModel::generateCsvExportPreview,
            )
        }
    }
}
