package com.northfield.mashforge.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.mashforge.MashForgeApplication
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.data.billing.EntitlementState
import com.northfield.mashforge.data.billing.ProProductInfo
import com.northfield.mashforge.data.cloud.CloudSyncState
import com.northfield.mashforge.data.export.BrewPdfExporter
import com.northfield.mashforge.data.local.BrewSessionEntity
import com.northfield.mashforge.data.prefs.AppPreferences
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.export.ExportFormatter
import com.northfield.mashforge.domain.model.BoilColorSummary
import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.BrewTimerStep
import com.northfield.mashforge.domain.model.GrainAddition
import com.northfield.mashforge.domain.model.GrainCategory
import com.northfield.mashforge.domain.model.HopAddition
import com.northfield.mashforge.domain.model.HopUse
import com.northfield.mashforge.domain.model.MashInfusionResult
import com.northfield.mashforge.domain.model.PresetData
import com.northfield.mashforge.domain.model.RefractometerReading
import com.northfield.mashforge.domain.model.RefractometerResult
import com.northfield.mashforge.domain.model.SaltAndAcidPlan
import com.northfield.mashforge.domain.model.WaterAndGrainExtraction
import com.northfield.mashforge.domain.model.WaterIonProfile
import com.northfield.mashforge.nativebridge.BrewDayWidget
import com.northfield.mashforge.nativebridge.BrewTimerNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BrewLabStep(val index: Int, val shortLabel: String) {
    WATER(0, "Water"),
    MASH(1, "Mash"),
    BOIL(2, "Boil"),
    GRAVITY(3, "ABV"),
}

data class TimerUiState(
    val isRunning: Boolean = false,
    val activeStepIndex: Int = 0,
    val remainingSeconds: Int = 60 * 60,
    val steps: List<BrewTimerStep> = emptyList(),
)

data class AiScannerState(
    val isParsing: Boolean = false,
    val rawText: String = "",
    val lastExtraction: WaterAndGrainExtraction? = null,
    val errorMessage: String? = null,
)

data class MashForgeUiState(
    val recipes: List<BrewRecipe> = PresetData.starterRecipes,
    val waterProfiles: List<WaterIonProfile> = PresetData.waterProfiles,
    val activeRecipe: BrewRecipe = PresetData.starterRecipes.first(),
    val saltPlan: SaltAndAcidPlan = BrewChemistryEngine.solveSaltAndAcidAdditions(
        sourceWater = PresetData.starterRecipes.first().sourceWater,
        targetBalance01 = PresetData.starterRecipes.first().targetSulfateBalance,
        targetCalciumPpm = PresetData.starterRecipes.first().targetCalciumPpm,
        targetMashPh = PresetData.starterRecipes.first().targetMashPh,
        mashWaterLiters = 15.9,
        grains = PresetData.starterRecipes.first().grainBill,
        usePhosphoricAcid = false,
    ),
    val mashResult: MashInfusionResult = BrewChemistryEngine.computeStrikeWater(
        mashTargetTempC = 66.0,
        grainTempC = 20.0,
        totalGrainKg = 5.3,
        mashThicknessLPerKg = 3.0,
        mashTunLossC = 1.0,
        boilVolumeLiters = 24.5,
    ),
    val boilSummary: BoilColorSummary = BrewChemistryEngine.computeBoilIbuAndSrm(
        grains = PresetData.starterRecipes.first().grainBill,
        hops = PresetData.starterRecipes.first().hopSchedule,
        batchVolumeLiters = 20.0,
        boilVolumeLiters = 24.5,
    ),
    val refractometerReading: RefractometerReading = RefractometerReading(13.5, 6.5, 1.04),
    val refractometerResult: RefractometerResult = BrewChemistryEngine.computeRefractometerAbv(
        RefractometerReading(13.5, 6.5, 1.04),
    ),
    val sessions: List<BrewSessionEntity> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val products: List<ProProductInfo> = emptyList(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val selectedStep: BrewLabStep = BrewLabStep.WATER,
    val timerState: TimerUiState = TimerUiState(),
    val aiScanner: AiScannerState = AiScannerState(),
    val bannerMessage: String? = null,
    val exportedPreviewText: String? = null,
    val exportedPreviewTitle: String? = null,
)

class MashForgeViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val app = application as MashForgeApplication
    private val repository = app.mashForgeRepository
    private val prefsRepo = app.preferencesRepository
    private val entitlementRepo = app.entitlementRepository
    private val aiService = app.aiService
    private val cloudSyncRepo = app.cloudSyncRepository

    private val initialStep =
        BrewLabStep.entries.getOrNull(savedStateHandle.get<Int>(KEY_SELECTED_STEP) ?: 0)
            ?: BrewLabStep.WATER
    private val selectedStepFlow = MutableStateFlow(initialStep)
    private val refractometerFlow = MutableStateFlow(
        RefractometerReading(
            originalBrix = PresetData.starterRecipes.first().targetOriginalBrix,
            finalBrix = PresetData.starterRecipes.first().measuredFinalBrix,
            wortCorrectionFactor = PresetData.starterRecipes.first().wortCorrectionFactor,
        ),
    )
    private val timerRunningFlow = MutableStateFlow(false)
    private val timerRemainingFlow = MutableStateFlow(15 * 60)
    private val aiScannerFlow = MutableStateFlow(AiScannerState())
    private val bannerFlow = MutableStateFlow<String?>(null)
    private val exportPreviewFlow = MutableStateFlow<Pair<String, String>?>(null)

    private var timerJob: Job? = null

    val isDebugPreviewAllowed: Boolean
        get() = entitlementRepo.isDebugPreviewAllowed

    private val baseDataFlow = combine(
        repository.observeRecipes(),
        repository.observeWaterProfiles(),
        repository.observeBrewSessions(),
        prefsRepo.preferencesFlow,
        selectedStepFlow,
    ) { recipes, waters, sessions, prefs, step ->
        BaseSnapshot(
            recipes = recipes.ifEmpty { PresetData.starterRecipes },
            waterProfiles = waters.ifEmpty { PresetData.waterProfiles },
            sessions = sessions,
            prefs = prefs,
            step = step,
        )
    }

    private val auxiliaryFlow = combine(
        entitlementRepo.state,
        entitlementRepo.products,
        cloudSyncRepo.state,
        refractometerFlow,
        aiScannerFlow,
    ) { ent, products, sync, refr, ai ->
        AuxSnapshot(ent, products, sync, refr, ai)
    }

    private val chromeFlow = combine(
        timerRunningFlow,
        timerRemainingFlow,
        bannerFlow,
        exportPreviewFlow,
    ) { running, rem, banner, exportPair ->
        ChromeSnapshot(running, rem, banner, exportPair)
    }

    val uiState: StateFlow<MashForgeUiState> = combine(
        baseDataFlow,
        auxiliaryFlow,
        chromeFlow,
    ) { base, aux, chrome ->
        val active = base.recipes.find { it.id == base.prefs.activeRecipeId } ?: base.recipes.first()
        val totalGrainKg = active.grainBill.sumOf { it.weightKg }.coerceAtLeast(0.5)
        val mashResult = BrewChemistryEngine.computeStrikeWater(
            mashTargetTempC = active.mashTargetTempC,
            grainTempC = active.grainTempC,
            totalGrainKg = totalGrainKg,
            mashThicknessLPerKg = active.mashThicknessLPerKg,
            mashTunLossC = active.mashTunLossC,
            boilVolumeLiters = active.boilVolumeLiters,
        )
        val saltPlan = BrewChemistryEngine.solveSaltAndAcidAdditions(
            sourceWater = active.sourceWater,
            targetBalance01 = active.targetSulfateBalance,
            targetCalciumPpm = active.targetCalciumPpm,
            targetMashPh = active.targetMashPh,
            mashWaterLiters = mashResult.mashWaterLiters,
            grains = active.grainBill,
            usePhosphoricAcid = active.usePhosphoricAcid,
        )
        val boilSummary = BrewChemistryEngine.computeBoilIbuAndSrm(
            grains = active.grainBill,
            hops = active.hopSchedule,
            batchVolumeLiters = active.batchVolumeLiters,
            boilVolumeLiters = active.boilVolumeLiters,
        )
        val steps = BrewChemistryEngine.buildBrewSchedule(active, mashResult)
        val clampedStepIdx = base.prefs.activeBrewStepIndex.coerceIn(0, steps.lastIndex.coerceAtLeast(0))
        val refrResult = BrewChemistryEngine.computeRefractometerAbv(aux.refractometerReading)

        MashForgeUiState(
            recipes = base.recipes,
            waterProfiles = base.waterProfiles,
            activeRecipe = active,
            saltPlan = saltPlan,
            mashResult = mashResult,
            boilSummary = boilSummary,
            refractometerReading = aux.refractometerReading,
            refractometerResult = refrResult,
            sessions = base.sessions,
            preferences = base.prefs,
            entitlement = aux.entitlement,
            products = aux.products,
            cloudSync = aux.cloudSync,
            selectedStep = base.step,
            timerState = TimerUiState(
                isRunning = chrome.timerRunning,
                activeStepIndex = clampedStepIdx,
                remainingSeconds = chrome.timerRemaining,
                steps = steps,
            ),
            aiScanner = aux.aiScanner,
            bannerMessage = chrome.banner,
            exportedPreviewTitle = chrome.exportPreview?.first,
            exportedPreviewText = chrome.exportPreview?.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MashForgeUiState(),
    )

    fun selectStep(step: BrewLabStep) {
        selectedStepFlow.value = step
        savedStateHandle[KEY_SELECTED_STEP] = step.index
    }

    fun selectStepIndex(index: Int) {
        val step = BrewLabStep.entries.getOrNull(index) ?: BrewLabStep.WATER
        selectedStepFlow.value = step
        savedStateHandle[KEY_SELECTED_STEP] = step.index
    }

    fun selectRecipe(recipeId: String) {
        viewModelScope.launch {
            prefsRepo.setActiveRecipeId(recipeId)
            val chosen = uiState.value.recipes.find { it.id == recipeId }
            if (chosen != null) {
                refractometerFlow.value = RefractometerReading(
                    originalBrix = chosen.targetOriginalBrix,
                    finalBrix = chosen.measuredFinalBrix,
                    wortCorrectionFactor = chosen.wortCorrectionFactor,
                )
            }
            BrewDayWidget.updateAllWidgets(app)
        }
    }

    fun updateActiveRecipe(transform: (BrewRecipe) -> BrewRecipe) {
        val current = uiState.value.activeRecipe
        val updated = transform(current)
        viewModelScope.launch {
            repository.saveRecipe(updated)
            BrewDayWidget.updateAllWidgets(app)
        }
    }

    fun selectSourceWater(profile: WaterIonProfile) {
        updateActiveRecipe { it.copy(sourceWater = profile) }
    }

    fun updateWaterBalance(balance01: Double) {
        updateActiveRecipe { it.copy(targetSulfateBalance = balance01.coerceIn(0.0, 1.0)) }
    }

    fun updateTargetMashPh(ph: Double) {
        updateActiveRecipe { it.copy(targetMashPh = ph.coerceIn(4.90, 5.80)) }
    }

    fun updateTargetCalcium(ppm: Double) {
        updateActiveRecipe { it.copy(targetCalciumPpm = ppm.coerceIn(40.0, 200.0)) }
    }

    fun togglePhosphoricAcid(usePhosphoric: Boolean) {
        updateActiveRecipe { it.copy(usePhosphoricAcid = usePhosphoric) }
    }

    fun addGrain(name: String, weightKg: Double, lovibond: Double, category: GrainCategory) {
        val cleanName = name.trim().take(60).ifBlank { "Specialty Malt" }
        val newGrain = GrainAddition(
            id = "g_${System.currentTimeMillis()}",
            name = cleanName,
            weightKg = weightKg.coerceIn(0.05, 100.0),
            lovibond = lovibond.coerceIn(0.5, 650.0),
            category = category,
        )
        updateActiveRecipe { it.copy(grainBill = it.grainBill + newGrain) }
    }

    fun removeGrain(grainId: String) {
        updateActiveRecipe { recipe ->
            if (recipe.grainBill.size <= 1) {
                recipe
            } else {
                recipe.copy(grainBill = recipe.grainBill.filterNot { it.id == grainId })
            }
        }
    }

    fun addHop(name: String, weightGrams: Double, alphaAcid: Double, boilMinutes: Int, use: HopUse) {
        val cleanName = name.trim().take(50).ifBlank { "Aroma Hop" }
        val newHop = HopAddition(
            id = "h_${System.currentTimeMillis()}",
            name = cleanName,
            weightGrams = weightGrams.coerceIn(1.0, 2000.0),
            alphaAcidPercent = alphaAcid.coerceIn(1.0, 25.0),
            boilMinutes = boilMinutes.coerceIn(0, 120),
            use = use,
        )
        updateActiveRecipe { it.copy(hopSchedule = it.hopSchedule + newHop) }
    }

    fun removeHop(hopId: String) {
        updateActiveRecipe { recipe ->
            recipe.copy(hopSchedule = recipe.hopSchedule.filterNot { it.id == hopId })
        }
    }

    fun updateRefractometer(
        originalBrix: Double? = null,
        finalBrix: Double? = null,
        wcf: Double? = null,
        rawHydroSg: Double? = null,
        sampleTempC: Double? = null,
        calibTempC: Double? = null,
    ) {
        val cur = refractometerFlow.value
        val next = cur.copy(
            originalBrix = (originalBrix ?: cur.originalBrix).coerceIn(0.0, 40.0),
            finalBrix = (finalBrix ?: cur.finalBrix).coerceIn(0.0, 35.0),
            wortCorrectionFactor = (wcf ?: cur.wortCorrectionFactor).coerceIn(0.95, 1.15),
            rawHydrometerSg = (rawHydroSg ?: cur.rawHydrometerSg).coerceIn(0.980, 1.200),
            sampleHydrometerTempC = (sampleTempC ?: cur.sampleHydrometerTempC).coerceIn(0.0, 100.0),
            calibratedHydrometerTempC = (calibTempC ?: cur.calibratedHydrometerTempC).coerceIn(10.0, 30.0),
        )
        refractometerFlow.value = next
        updateActiveRecipe {
            it.copy(
                targetOriginalBrix = next.originalBrix,
                measuredFinalBrix = next.finalBrix,
                wortCorrectionFactor = next.wortCorrectionFactor,
            )
        }
    }

    fun logBrewSession(notes: String) {
        val state = uiState.value
        val isPro = state.entitlement.tier == AppTier.PRO
        if (!isPro && state.sessions.size >= 5) {
            bannerFlow.value = "Free tier supports up to 5 logged batches. Upgrade to Pro for unlimited logs."
            return
        }
        viewModelScope.launch {
            val entity = BrewSessionEntity(
                id = "sess_${System.currentTimeMillis()}",
                recipeId = state.activeRecipe.id,
                recipeName = state.activeRecipe.name,
                originalGravitySg = state.refractometerResult.originalGravitySg,
                correctedFinalGravitySg = state.refractometerResult.correctedFinalGravitySg,
                abvPercent = state.refractometerResult.abvPercent,
                predictedMashPh = state.saltPlan.predictedMashPh,
                moreySrm = state.boilSummary.moreySrm,
                notes = notes.trim().take(240),
                loggedAtEpochMs = System.currentTimeMillis(),
            )
            repository.logBrewSession(entity)
            bannerFlow.value = "Logged ${state.activeRecipe.name} (${state.refractometerResult.abvPercent}% ABV)"
        }
    }

    fun deleteBrewSession(id: String) {
        viewModelScope.launch {
            repository.deleteBrewSession(id)
        }
    }

    fun createNewRecipe(name: String, style: String, batchLiters: Double): Boolean {
        val state = uiState.value
        val customCount = state.recipes.count { !it.isPreset }
        if (state.entitlement.tier != AppTier.PRO && customCount >= 3) {
            bannerFlow.value = "Free tier includes 3 custom recipes. Upgrade to Pro for unlimited recipes."
            return false
        }
        val cleanName = name.trim().take(60).ifBlank { "Custom House Batch" }
        val cleanStyle = style.trim().take(50).ifBlank { "All-Grain Ale" }
        val vol = batchLiters.coerceIn(5.0, 200.0)
        val newRecipe = state.activeRecipe.copy(
            id = "rec_${System.currentTimeMillis()}",
            name = cleanName,
            styleName = cleanStyle,
            batchVolumeLiters = vol,
            boilVolumeLiters = vol + 4.5,
            isPreset = false,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveRecipe(newRecipe)
            prefsRepo.setActiveRecipeId(newRecipe.id)
            bannerFlow.value = "Created $cleanName"
        }
        return true
    }

    fun importBeerXml(xmlText: String): Boolean {
        val result = ExportFormatter.parseBeerXmlBounded(xmlText)
        return result.fold(
            onSuccess = { parsed ->
                viewModelScope.launch {
                    repository.saveRecipe(parsed)
                    prefsRepo.setActiveRecipeId(parsed.id)
                    bannerFlow.value = "Imported ${parsed.name}"
                }
                true
            },
            onFailure = { err ->
                bannerFlow.value = err.message ?: "Invalid BeerXML input."
                false
            },
        )
    }

    fun toggleTimer() {
        val state = uiState.value.timerState
        if (state.isRunning) {
            timerRunningFlow.value = false
            timerJob?.cancel()
            BrewTimerNotifier.dismiss(app)
        } else {
            val step = state.steps.getOrNull(state.activeStepIndex) ?: return
            val initialSecs = if (timerRemainingFlow.value <= 0) step.durationMinutes * 60 else timerRemainingFlow.value
            timerRemainingFlow.value = initialSecs
            timerRunningFlow.value = true
            BrewTimerNotifier.showStepTimerNotification(
                context = app,
                recipeName = uiState.value.activeRecipe.name,
                stepTitle = step.title,
                targetTempC = step.targetTempC,
                remainingSeconds = initialSecs,
            )
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (timerRunningFlow.value && timerRemainingFlow.value > 0) {
                    delay(1000L)
                    timerRemainingFlow.value = (timerRemainingFlow.value - 1).coerceAtLeast(0)
                }
                timerRunningFlow.value = false
            }
        }
    }

    fun advanceBrewStep() {
        val state = uiState.value
        val steps = state.timerState.steps
        if (steps.isEmpty()) return
        val next = (state.timerState.activeStepIndex + 1) % steps.size
        val nextStep = steps[next]
        timerRemainingFlow.value = nextStep.durationMinutes * 60
        viewModelScope.launch {
            prefsRepo.setActiveBrewStepIndex(next)
            if (state.timerState.isRunning) {
                BrewTimerNotifier.showStepTimerNotification(
                    context = app,
                    recipeName = state.activeRecipe.name,
                    stepTitle = nextStep.title,
                    targetTempC = nextStep.targetTempC,
                    remainingSeconds = nextStep.durationMinutes * 60,
                )
            }
            BrewDayWidget.updateAllWidgets(app)
        }
    }

    fun updateAiInputText(text: String) {
        aiScannerFlow.value = aiScannerFlow.value.copy(rawText = text, errorMessage = null)
    }

    fun runAiWaterReportParse(sampleOverride: String? = null, imageBitmap: Bitmap? = null) {
        val textToParse = sampleOverride ?: aiScannerFlow.value.rawText
        viewModelScope.launch {
            aiScannerFlow.value = aiScannerFlow.value.copy(
                rawText = textToParse,
                isParsing = true,
                errorMessage = null,
            )
            val extracted = runCatching {
                aiService.parseWaterOrGrainReport(textToParse, imageBitmap)
            }.getOrElse { err ->
                aiScannerFlow.value = aiScannerFlow.value.copy(
                    isParsing = false,
                    errorMessage = err.message ?: "Extraction failed.",
                )
                return@launch
            }
            aiScannerFlow.value = aiScannerFlow.value.copy(
                isParsing = false,
                lastExtraction = extracted,
                errorMessage = null,
            )
        }
    }

    fun applyAiExtraction() {
        val extracted = aiScannerFlow.value.lastExtraction ?: return
        val newWater = WaterIonProfile(
            id = "ai_${System.currentTimeMillis()}",
            name = extracted.sourceName,
            calciumPpm = extracted.calciumPpm,
            magnesiumPpm = extracted.magnesiumPpm,
            sodiumPpm = extracted.sodiumPpm,
            chloridePpm = extracted.chloridePpm,
            sulfatePpm = extracted.sulfatePpm,
            bicarbonatePpm = extracted.bicarbonatePpm,
        )
        viewModelScope.launch {
            repository.saveWaterProfile(newWater)
            updateActiveRecipe { recipe ->
                val updatedGrains = extracted.extractedGrains.ifEmpty { recipe.grainBill }
                recipe.copy(
                    sourceWater = newWater,
                    grainBill = updatedGrains,
                )
            }
            bannerFlow.value = "Applied ${newWater.name} (${extracted.providerLabel})"
        }
    }

    fun generateCsvExportPreview() {
        val s = uiState.value
        val csv = ExportFormatter.toCsvReport(
            recipe = s.activeRecipe,
            saltPlan = s.saltPlan,
            mashResult = s.mashResult,
            boilSummary = s.boilSummary,
            refractometerResult = s.refractometerResult,
        )
        exportPreviewFlow.value = "CSV Brew Sheet (${s.activeRecipe.name})" to csv
    }

    fun generateBeerXmlExportPreview() {
        val s = uiState.value
        val xml = ExportFormatter.toBeerXml(
            recipe = s.activeRecipe,
            saltPlan = s.saltPlan,
            mashResult = s.mashResult,
            boilSummary = s.boilSummary,
        )
        exportPreviewFlow.value = "BeerXML Export (${s.activeRecipe.name})" to xml
    }

    fun shareBrewPdf(activity: Activity) {
        val s = uiState.value
        if (s.entitlement.tier != AppTier.PRO) {
            bannerFlow.value = "Branded PDF Brew-Day Spec Sheets require MashForge Pro."
            return
        }
        viewModelScope.launch {
            val file = BrewPdfExporter.generateBrewSheetPdf(
                context = app,
                recipe = s.activeRecipe,
                saltPlan = s.saltPlan,
                mashResult = s.mashResult,
                boilSummary = s.boilSummary,
                refractometerResult = s.refractometerResult,
            )
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                activity.startActivity(Intent.createChooser(intent, "Share Brew-Day PDF Spec Sheet"))
            }.onFailure {
                bannerFlow.value = "PDF ready at ${file.name}"
            }
            bannerFlow.value = "Generated ${file.name}"
        }
    }

    fun dismissExportPreview() {
        exportPreviewFlow.value = null
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    fun setUseMetricUnits(metric: Boolean) {
        viewModelScope.launch { prefsRepo.setUseMetricUnits(metric) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun refreshEntitlements() {
        viewModelScope.launch { entitlementRepo.refreshEntitlements() }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        entitlementRepo.launchPurchase(activity, productId)
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { entitlementRepo.setDebugProPreview(enabled) }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudSyncRepo.signInWithGoogle(activity) }
    }

    fun signOut() {
        viewModelScope.launch { cloudSyncRepo.signOut() }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val res = cloudSyncRepo.syncNow()
            bannerFlow.value = res.getOrNull() ?: res.exceptionOrNull()?.message
        }
    }

    private data class BaseSnapshot(
        val recipes: List<BrewRecipe>,
        val waterProfiles: List<WaterIonProfile>,
        val sessions: List<BrewSessionEntity>,
        val prefs: AppPreferences,
        val step: BrewLabStep,
    )

    private data class AuxSnapshot(
        val entitlement: EntitlementState,
        val products: List<ProProductInfo>,
        val cloudSync: CloudSyncState,
        val refractometerReading: RefractometerReading,
        val aiScanner: AiScannerState,
    )

    private data class ChromeSnapshot(
        val timerRunning: Boolean,
        val timerRemaining: Int,
        val banner: String?,
        val exportPreview: Pair<String, String>?,
    )

    companion object {
        private const val KEY_SELECTED_STEP = "selected_brew_lab_step"
    }
}
