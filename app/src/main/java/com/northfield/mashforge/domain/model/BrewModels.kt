package com.northfield.mashforge.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class WaterIonProfile(
    val id: String,
    val name: String,
    val calciumPpm: Double,
    val magnesiumPpm: Double,
    val sodiumPpm: Double,
    val chloridePpm: Double,
    val sulfatePpm: Double,
    val bicarbonatePpm: Double,
)

@Serializable
enum class GrainCategory {
    BASE,
    CRYSTAL_CARAMEL,
    ROASTED,
    ACIDULATED,
}

@Serializable
data class GrainAddition(
    val id: String,
    val name: String,
    val weightKg: Double,
    val lovibond: Double,
    val extractPotentialPpg: Double = 36.0,
    val category: GrainCategory = GrainCategory.BASE,
)

@Serializable
enum class HopUse {
    BOIL,
    WHIRLPOOL,
    DRY_HOP,
}

@Serializable
data class HopAddition(
    val id: String,
    val name: String,
    val weightGrams: Double,
    val alphaAcidPercent: Double,
    val boilMinutes: Int,
    val use: HopUse = HopUse.BOIL,
)

@Serializable
data class SaltAndAcidPlan(
    val gypsumGrams: Double,
    val calciumChlorideGrams: Double,
    val epsomGrams: Double,
    val lacticAcid88Ml: Double,
    val phosphoricAcid10Ml: Double,
    val resultingProfile: WaterIonProfile,
    val residualAlkalinityCaCo3: Double,
    val predictedMashPh: Double,
    val sulfateToChlorideRatio: Double,
    val balanceDescriptor: String,
)

@Serializable
data class MashInfusionResult(
    val waterToGrainRatioLPerKg: Double,
    val strikeTempC: Double,
    val mashWaterLiters: Double,
    val spargeWaterLiters: Double,
    val totalMashVolumeLiters: Double,
)

@Serializable
data class BoilColorSummary(
    val estimatedOg: Double,
    val totalIbu: Double,
    val moreySrm: Double,
    val ebc: Double,
    val srmHex: Long,
)

@Serializable
data class RefractometerReading(
    val originalBrix: Double,
    val finalBrix: Double,
    val wortCorrectionFactor: Double = 1.04,
    val rawHydrometerSg: Double = 1.012,
    val sampleHydrometerTempC: Double = 20.0,
    val calibratedHydrometerTempC: Double = 20.0,
)

@Serializable
data class RefractometerResult(
    val originalGravitySg: Double,
    val correctedFinalGravitySg: Double,
    val abvPercent: Double,
    val apparentAttenuationPercent: Double,
    val caloriesPer355Ml: Double,
    val tempCorrectedHydrometerSg: Double,
)

@Serializable
enum class BrewStepKind {
    STRIKE,
    MASH_REST,
    SPARGE,
    BOIL_START,
    HOP_ADDITION,
    CHILL,
}

@Serializable
data class BrewTimerStep(
    val id: String,
    val kind: BrewStepKind,
    val title: String,
    val targetTempC: Double,
    val durationMinutes: Int,
    val detail: String,
)

@Serializable
data class BrewRecipe(
    val id: String,
    val name: String,
    val styleName: String,
    val batchVolumeLiters: Double,
    val boilVolumeLiters: Double,
    val boilMinutes: Int,
    val grainBill: List<GrainAddition>,
    val hopSchedule: List<HopAddition>,
    val sourceWater: WaterIonProfile,
    val targetSulfateBalance: Double,
    val targetCalciumPpm: Double,
    val targetMashPh: Double,
    val usePhosphoricAcid: Boolean = false,
    val mashTargetTempC: Double,
    val grainTempC: Double,
    val mashThicknessLPerKg: Double,
    val mashTunLossC: Double = 1.0,
    val targetOriginalBrix: Double = 13.5,
    val measuredFinalBrix: Double = 6.8,
    val wortCorrectionFactor: Double = 1.04,
    val updatedAtEpochMs: Long = 0L,
    val isPreset: Boolean = false,
)

@Serializable
data class WaterAndGrainExtraction(
    val sourceName: String,
    val calciumPpm: Double,
    val magnesiumPpm: Double,
    val sodiumPpm: Double,
    val chloridePpm: Double,
    val sulfatePpm: Double,
    val bicarbonatePpm: Double,
    val extractedGrains: List<GrainAddition> = emptyList(),
    val providerLabel: String = "Offline Parser",
    val notes: String = "",
)
