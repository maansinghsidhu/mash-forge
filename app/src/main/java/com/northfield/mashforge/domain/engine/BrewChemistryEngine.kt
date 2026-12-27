package com.northfield.mashforge.domain.engine

import com.northfield.mashforge.domain.model.BoilColorSummary
import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.BrewStepKind
import com.northfield.mashforge.domain.model.BrewTimerStep
import com.northfield.mashforge.domain.model.GrainAddition
import com.northfield.mashforge.domain.model.GrainCategory
import com.northfield.mashforge.domain.model.HopAddition
import com.northfield.mashforge.domain.model.HopUse
import com.northfield.mashforge.domain.model.MashInfusionResult
import com.northfield.mashforge.domain.model.RefractometerReading
import com.northfield.mashforge.domain.model.RefractometerResult
import com.northfield.mashforge.domain.model.SaltAndAcidPlan
import com.northfield.mashforge.domain.model.WaterIonProfile
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

object BrewChemistryEngine {

    private const val LITERS_PER_GALLON = 3.785411784
    private const val LBS_PER_KG = 2.20462262185
    private const val GYPSUM_CA_PPM_PER_G_PER_L = 232.8
    private const val GYPSUM_SO4_PPM_PER_G_PER_L = 557.7
    private const val CACL2_CA_PPM_PER_G_PER_L = 272.6
    private const val CACL2_CL_PPM_PER_G_PER_L = 482.3
    private const val EPSOM_MG_PPM_PER_G_PER_L = 98.6
    private const val EPSOM_SO4_PPM_PER_G_PER_L = 389.7
    private const val LACTIC_88_CACO3_MG_PER_ML = 565.0
    private const val PHOSPHORIC_10_CACO3_MG_PER_ML = 53.5

    fun alkalinityAsCaCo3(bicarbonatePpm: Double): Double =
        bicarbonatePpm.coerceAtLeast(0.0) * (50.0 / 61.017)

    fun residualAlkalinityCaCo3(
        alkalinityCaCo3: Double,
        calciumPpm: Double,
        magnesiumPpm: Double,
    ): Double = alkalinityCaCo3 - (calciumPpm.coerceAtLeast(0.0) / 3.5 + magnesiumPpm.coerceAtLeast(0.0) / 7.0)

    fun distilledMashPh(grains: List<GrainAddition>): Double {
        val totalKg = grains.sumOf { it.weightKg.coerceAtLeast(0.0) }
        if (totalKg <= 0.0) return 5.65
        val weightedPh = grains.sumOf { grain ->
            val w = grain.weightKg.coerceAtLeast(0.0)
            val l = grain.lovibond.coerceAtLeast(0.5)
            val grainDiPh = when (grain.category) {
                GrainCategory.BASE -> (5.72 - l * 0.011).coerceIn(5.30, 5.75)
                GrainCategory.CRYSTAL_CARAMEL -> (5.32 - l * 0.0075).coerceIn(4.45, 5.30)
                GrainCategory.ROASTED -> (4.76 - l * 0.0009).coerceIn(4.30, 4.85)
                GrainCategory.ACIDULATED -> 3.45
            }
            w * grainDiPh
        }
        return (weightedPh / totalKg).coerceIn(4.20, 6.20)
    }

    fun predictMashPh(
        grains: List<GrainAddition>,
        resultingWater: WaterIonProfile,
        mashWaterLiters: Double,
        lacticAcid88Ml: Double,
        phosphoricAcid10Ml: Double,
    ): Double {
        val safeMashWater = mashWaterLiters.coerceAtLeast(1.0)
        val totalGrainKg = grains.sumOf { it.weightKg.coerceAtLeast(0.0) }.coerceAtLeast(0.5)
        val baseAlkalinity = alkalinityAsCaCo3(resultingWater.bicarbonatePpm)
        val lacticEq = lacticAcid88Ml.coerceAtLeast(0.0) * LACTIC_88_CACO3_MG_PER_ML
        val phosEq = phosphoricAcid10Ml.coerceAtLeast(0.0) * PHOSPHORIC_10_CACO3_MG_PER_ML
        val acidNeutralizationPpm = (lacticEq + phosEq) / safeMashWater
        val effectiveAlkalinity = baseAlkalinity - acidNeutralizationPpm
        val ra = residualAlkalinityCaCo3(
            alkalinityCaCo3 = effectiveAlkalinity,
            calciumPpm = resultingWater.calciumPpm,
            magnesiumPpm = resultingWater.magnesiumPpm,
        )
        val thicknessScale = ((safeMashWater / totalGrainKg) / 3.0).coerceIn(0.6, 1.6)
        val deltaPh = (ra / 50.0) * 0.084 * thicknessScale
        return (distilledMashPh(grains) + deltaPh).coerceIn(4.10, 6.60)
    }

    fun targetRatioFromBalance(balance01: Double): Double {
        val clamped = balance01.coerceIn(0.0, 1.0)
        // Smooth log scale from 0.33 (1:3 Malty) through 1.0 (1:1 Balanced) to 4.0 (4:1 Crisp)
        return 0.33 * (4.0 / 0.33).pow(clamped)
    }

    fun balanceDescriptor(ratio: Double): String = when {
        ratio < 0.55 -> "Malt-Forward"
        ratio < 0.85 -> "Smooth & Malty"
        ratio <= 1.35 -> "Balanced"
        ratio <= 2.3 -> "Crisp & Hop-Tilted"
        else -> "Bitter & Dry"
    }

    fun solveSaltAndAcidAdditions(
        sourceWater: WaterIonProfile,
        targetBalance01: Double,
        targetCalciumPpm: Double,
        targetMashPh: Double,
        mashWaterLiters: Double,
        grains: List<GrainAddition>,
        usePhosphoricAcid: Boolean,
    ): SaltAndAcidPlan {
        val safeLiters = mashWaterLiters.coerceAtLeast(2.0)
        val desiredRatio = targetRatioFromBalance(targetBalance01)
        val desiredCa = targetCalciumPpm.coerceIn(40.0, 220.0)

        // Add Epsom gently when Mg is below 8 ppm
        val epsomPerL = if (sourceWater.magnesiumPpm < 8.0) {
            ((8.0 - sourceWater.magnesiumPpm) / EPSOM_MG_PPM_PER_G_PER_L).coerceIn(0.0, 0.15)
        } else {
            0.0
        }
        val baseSo4 = sourceWater.sulfatePpm + epsomPerL * EPSOM_SO4_PPM_PER_G_PER_L
        val baseCl = sourceWater.chloridePpm.coerceAtLeast(1.0)
        val baseCa = sourceWater.calciumPpm

        // Target total SO4 + Cl budget scales smoothly with desired Ca headroom
        val caDeficit = (desiredCa - baseCa).coerceAtLeast(0.0)
        val minSaltPerL = caDeficit / 250.0
        val targetTotalAnions = maxOf(
            baseSo4 + baseCl + minSaltPerL * 520.0,
            if (desiredRatio >= 1.0) 140.0 + desiredRatio * 35.0 else 130.0 + (1.0 / desiredRatio) * 28.0,
        ).coerceAtMost(460.0)

        val desiredCl = (targetTotalAnions / (1.0 + desiredRatio)).coerceAtLeast(baseCl)
        val desiredSo4 = (desiredCl * desiredRatio).coerceAtLeast(baseSo4)

        val gypsumPerL = ((desiredSo4 - baseSo4) / GYPSUM_SO4_PPM_PER_G_PER_L).coerceIn(0.0, 1.5)
        val cacl2PerL = ((desiredCl - baseCl) / CACL2_CL_PPM_PER_G_PER_L).coerceIn(0.0, 1.5)

        val gypsumGrams = round1(gypsumPerL * safeLiters)
        val cacl2Grams = round1(cacl2PerL * safeLiters)
        val epsomGrams = round1(epsomPerL * safeLiters)

        val finalCa = sourceWater.calciumPpm +
            (gypsumGrams / safeLiters) * GYPSUM_CA_PPM_PER_G_PER_L +
            (cacl2Grams / safeLiters) * CACL2_CA_PPM_PER_G_PER_L
        val finalMg = sourceWater.magnesiumPpm + (epsomGrams / safeLiters) * EPSOM_MG_PPM_PER_G_PER_L
        val finalSo4 = sourceWater.sulfatePpm +
            (gypsumGrams / safeLiters) * GYPSUM_SO4_PPM_PER_G_PER_L +
            (epsomGrams / safeLiters) * EPSOM_SO4_PPM_PER_G_PER_L
        val finalCl = sourceWater.chloridePpm + (cacl2Grams / safeLiters) * CACL2_CL_PPM_PER_G_PER_L

        val resultingProfile = sourceWater.copy(
            id = "${sourceWater.id}_treated",
            name = "${sourceWater.name} (Treated)",
            calciumPpm = round1(finalCa),
            magnesiumPpm = round1(finalMg),
            chloridePpm = round1(finalCl),
            sulfatePpm = round1(finalSo4),
        )

        val rawPh = predictMashPh(grains, resultingProfile, safeLiters, 0.0, 0.0)
        val phDropNeeded = (rawPh - targetMashPh.coerceIn(4.8, 5.8)).coerceAtLeast(0.0)
        val totalGrainKg = grains.sumOf { it.weightKg.coerceAtLeast(0.0) }.coerceAtLeast(0.5)
        val thicknessScale = ((safeLiters / totalGrainKg) / 3.0).coerceIn(0.6, 1.6)
        val raDropNeeded = (phDropNeeded / (0.084 * thicknessScale)) * 50.0
        val mgCaCo3Needed = raDropNeeded * safeLiters

        val lacticMl = if (!usePhosphoricAcid && phDropNeeded > 0.01) {
            round1((mgCaCo3Needed / LACTIC_88_CACO3_MG_PER_ML).coerceIn(0.0, 40.0))
        } else {
            0.0
        }
        val phosphoricMl = if (usePhosphoricAcid && phDropNeeded > 0.01) {
            round1((mgCaCo3Needed / PHOSPHORIC_10_CACO3_MG_PER_ML).coerceIn(0.0, 180.0))
        } else {
            0.0
        }

        val predictedPh = predictMashPh(grains, resultingProfile, safeLiters, lacticMl, phosphoricMl)
        val baseAlk = alkalinityAsCaCo3(resultingProfile.bicarbonatePpm)
        val acidAlkDrop =
            (lacticMl * LACTIC_88_CACO3_MG_PER_ML + phosphoricMl * PHOSPHORIC_10_CACO3_MG_PER_ML) / safeLiters
        val finalRa =
            residualAlkalinityCaCo3(
                baseAlk - acidAlkDrop,
                resultingProfile.calciumPpm,
                resultingProfile.magnesiumPpm,
            )
        val actualRatio = if (resultingProfile.chloridePpm > 0.5) {
            resultingProfile.sulfatePpm / resultingProfile.chloridePpm
        } else {
            resultingProfile.sulfatePpm
        }

        return SaltAndAcidPlan(
            gypsumGrams = gypsumGrams,
            calciumChlorideGrams = cacl2Grams,
            epsomGrams = epsomGrams,
            lacticAcid88Ml = lacticMl,
            phosphoricAcid10Ml = phosphoricMl,
            resultingProfile = resultingProfile,
            residualAlkalinityCaCo3 = round1(finalRa),
            predictedMashPh = round2(predictedPh),
            sulfateToChlorideRatio = round2(actualRatio),
            balanceDescriptor = balanceDescriptor(actualRatio),
        )
    }

    fun computeStrikeWater(
        mashTargetTempC: Double,
        grainTempC: Double,
        totalGrainKg: Double,
        mashThicknessLPerKg: Double,
        mashTunLossC: Double,
        boilVolumeLiters: Double,
    ): MashInfusionResult {
        val safeGrain = totalGrainKg.coerceAtLeast(0.5)
        val safeRatio = mashThicknessLPerKg.coerceIn(1.5, 6.0)
        val mashWaterLiters = safeGrain * safeRatio
        val strikeTempC = (0.416 / safeRatio) * (mashTargetTempC - grainTempC) + mashTargetTempC + mashTunLossC
        val grainAbsorption = safeGrain * 0.95
        val firstRunnings = (mashWaterLiters - grainAbsorption).coerceAtLeast(0.0)
        val spargeWaterLiters = (boilVolumeLiters - firstRunnings).coerceAtLeast(0.0)
        val totalMashVolumeLiters = mashWaterLiters + safeGrain * 0.67
        return MashInfusionResult(
            waterToGrainRatioLPerKg = round2(safeRatio),
            strikeTempC = round1(strikeTempC),
            mashWaterLiters = round1(mashWaterLiters),
            spargeWaterLiters = round1(spargeWaterLiters),
            totalMashVolumeLiters = round1(totalMashVolumeLiters),
        )
    }

    fun computeBoilIbuAndSrm(
        grains: List<GrainAddition>,
        hops: List<HopAddition>,
        batchVolumeLiters: Double,
        boilVolumeLiters: Double,
        brewhouseEfficiency: Double = 0.75,
    ): BoilColorSummary {
        val safeBatchLiters = batchVolumeLiters.coerceAtLeast(1.0)
        val safeBoilLiters = boilVolumeLiters.coerceAtLeast(safeBatchLiters)
        val batchGallons = safeBatchLiters / LITERS_PER_GALLON

        val totalPoints = grains.sumOf { grain ->
            val weightLbs = grain.weightKg.coerceAtLeast(0.0) * LBS_PER_KG
            weightLbs * grain.extractPotentialPpg * brewhouseEfficiency
        }
        val gravityPoints = totalPoints / batchGallons
        val estimatedOg = (1.0 + gravityPoints / 1000.0).coerceIn(1.000, 1.150)
        val boilGravity = (1.0 + (gravityPoints * (safeBatchLiters / safeBoilLiters)) / 1000.0).coerceIn(1.000, 1.150)

        // Tinseth IBU utilization
        val bignessFactor = 1.65 * 0.000125.pow(boilGravity - 1.0)
        val totalIbu = hops.sumOf { hop ->
            when (hop.use) {
                HopUse.DRY_HOP -> 0.0
                HopUse.WHIRLPOOL -> {
                    val timeFactor = (1.0 - exp(-0.04 * hop.boilMinutes.coerceIn(1, 30))) / 4.15
                    val utilization = bignessFactor * timeFactor * 0.25
                    val aaFraction = hop.alphaAcidPercent.coerceAtLeast(0.0) / 100.0
                    (hop.weightGrams.coerceAtLeast(0.0) * aaFraction * utilization * 1000.0) / safeBatchLiters
                }
                HopUse.BOIL -> {
                    val timeFactor = (1.0 - exp(-0.04 * hop.boilMinutes.coerceIn(0, 120))) / 4.15
                    val utilization = bignessFactor * timeFactor
                    val aaFraction = hop.alphaAcidPercent.coerceAtLeast(0.0) / 100.0
                    (hop.weightGrams.coerceAtLeast(0.0) * aaFraction * utilization * 1000.0) / safeBatchLiters
                }
            }
        }

        // Morey SRM
        val mcu = grains.sumOf { grain ->
            (grain.weightKg.coerceAtLeast(0.0) * LBS_PER_KG) * grain.lovibond.coerceAtLeast(0.0)
        } / batchGallons
        val srm = if (mcu > 0.0) 1.4922 * mcu.pow(0.6859) else 0.0

        return BoilColorSummary(
            estimatedOg = round3(estimatedOg),
            totalIbu = round1(totalIbu),
            moreySrm = round1(srm),
            ebc = round1(srm * 1.97),
            srmHex = srmToArgbHex(srm),
        )
    }

    fun srmToArgbHex(srm: Double): Long {
        val clamped = srm.coerceIn(1.0, 45.0)
        val stops = listOf(
            1.0 to intArrayOf(0xFF, 0xE6, 0x99),
            3.0 to intArrayOf(0xFF, 0xCA, 0x5A),
            6.0 to intArrayOf(0xF8, 0xA6, 0x00),
            10.0 to intArrayOf(0xD9, 0x7A, 0x00),
            15.0 to intArrayOf(0xB1, 0x4E, 0x00),
            22.0 to intArrayOf(0x7B, 0x29, 0x03),
            30.0 to intArrayOf(0x42, 0x13, 0x04),
            40.0 to intArrayOf(0x1E, 0x0A, 0x05),
            45.0 to intArrayOf(0x10, 0x07, 0x05),
        )
        for (i in 0 until stops.lastIndex) {
            val (s0, rgb0) = stops[i]
            val (s1, rgb1) = stops[i + 1]
            if (clamped <= s1) {
                val t = ((clamped - s0) / (s1 - s0)).coerceIn(0.0, 1.0)
                val r = (rgb0[0] + (rgb1[0] - rgb0[0]) * t).roundToInt().coerceIn(0, 255)
                val g = (rgb0[1] + (rgb1[1] - rgb0[1]) * t).roundToInt().coerceIn(0, 255)
                val b = (rgb0[2] + (rgb1[2] - rgb0[2]) * t).roundToInt().coerceIn(0, 255)
                return (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
            }
        }
        return 0xFF100705L
    }

    /**
     * Sean Terrill cubic wort-correction equation for fermented refractometer Brix-to-FG/ABV,
     * paired with Lyons polynomial hydrometer temperature compensation.
     */
    fun computeRefractometerAbv(reading: RefractometerReading): RefractometerResult {
        val wcf = reading.wortCorrectionFactor.coerceIn(0.95, 1.15)
        val ri = (reading.originalBrix.coerceAtLeast(0.0) / wcf)
        val rf = (reading.finalBrix.coerceAtLeast(0.0) / wcf)

        val og = if (ri > 0.0) {
            1.0 + (ri / (258.6 - ((ri / 258.2) * 227.1)))
        } else {
            1.000
        }

        val rawCubicFg = 1.0 -
            0.0044993 * ri +
            0.011774 * rf +
            0.00027581 * ri * ri -
            0.0012717 * rf * rf -
            0.0000072800 * ri * ri * ri +
            0.000063293 * rf * rf * rf

        val fg = rawCubicFg.coerceIn(0.990, og.coerceAtLeast(1.000))
        val abv = ((og - fg) * 131.25).coerceAtLeast(0.0)
        val apparentAttenuation = if (og > 1.0005) {
            (((og - fg) / (og - 1.0)) * 100.0).coerceIn(0.0, 110.0)
        } else {
            0.0
        }
        val fgPlato =
            if (fg >= 1.0) {
                182.4601 * fg * fg * fg - 775.6821 * fg * fg + 1262.7794 * fg - 669.5622
            } else {
                0.0
            }
        val realExtract = 0.1808 * ri + 0.8192 * fgPlato
        val calRaw = (6.9 * (abv * 0.789) + 4.0 * (realExtract - 0.1).coerceAtLeast(0.0)) * fg * 3.55
        val caloriesPer355Ml = calRaw.coerceAtLeast(0.0)

        val tempCorrectedHydro = correctHydrometerTemp(
            measuredSg = reading.rawHydrometerSg,
            sampleTempC = reading.sampleHydrometerTempC,
            calibrationTempC = reading.calibratedHydrometerTempC,
        )

        return RefractometerResult(
            originalGravitySg = round3(og),
            correctedFinalGravitySg = round3(fg),
            abvPercent = round2(abv),
            apparentAttenuationPercent = round1(apparentAttenuation),
            caloriesPer355Ml = round1(caloriesPer355Ml),
            tempCorrectedHydrometerSg = round3(tempCorrectedHydro),
        )
    }

    fun correctHydrometerTemp(
        measuredSg: Double,
        sampleTempC: Double,
        calibrationTempC: Double = 20.0,
    ): Double {
        val tf = sampleTempC * 9.0 / 5.0 + 32.0
        val tc = calibrationTempC * 9.0 / 5.0 + 32.0
        val num = 1.00130346 - 0.000134722124 * tf + 0.00000204052596 * tf * tf - 0.00000000232820948 * tf * tf * tf
        val den = 1.00130346 - 0.000134722124 * tc + 0.00000204052596 * tc * tc - 0.00000000232820948 * tc * tc * tc
        return (measuredSg * (num / den)).coerceIn(0.980, 1.200)
    }

    fun buildBrewSchedule(
        recipe: BrewRecipe,
        mashResult: MashInfusionResult,
    ): List<BrewTimerStep> {
        val steps = mutableListOf(
            BrewTimerStep(
                id = "step_strike",
                kind = BrewStepKind.STRIKE,
                title = "Heat Strike Water (${mashResult.mashWaterLiters} L)",
                targetTempC = mashResult.strikeTempC,
                durationMinutes = 15,
                detail = "Heat mash water to ${mashResult.strikeTempC}°C before dough-in.",
            ),
            BrewTimerStep(
                id = "step_mash",
                kind = BrewStepKind.MASH_REST,
                title = "Saccharification Mash Rest",
                targetTempC = recipe.mashTargetTempC,
                durationMinutes = 60,
                detail = "Hold ${recipe.mashTargetTempC}°C; target pH ${recipe.targetMashPh}.",
            ),
            BrewTimerStep(
                id = "step_sparge",
                kind = BrewStepKind.SPARGE,
                title = "Sparge & Vorlauf (${mashResult.spargeWaterLiters} L)",
                targetTempC = 76.0,
                durationMinutes = 20,
                detail = "Collect ${recipe.boilVolumeLiters} L pre-boil wort.",
            ),
            BrewTimerStep(
                id = "step_boil",
                kind = BrewStepKind.BOIL_START,
                title = "Rolling Boil (${recipe.boilMinutes} min)",
                targetTempC = 100.0,
                durationMinutes = recipe.boilMinutes,
                detail = "Start ${recipe.boilMinutes}-minute boil timer.",
            ),
        )
        recipe.hopSchedule
            .filter { it.use != HopUse.DRY_HOP }
            .sortedByDescending { it.boilMinutes }
            .forEachIndexed { idx, hop ->
                steps += BrewTimerStep(
                    id = "step_hop_${idx}_${hop.id}",
                    kind = BrewStepKind.HOP_ADDITION,
                    title = "Add ${hop.weightGrams.roundToInt()}g ${hop.name}",
                    targetTempC = if (hop.use == HopUse.WHIRLPOOL) 82.0 else 100.0,
                    durationMinutes = hop.boilMinutes.coerceAtLeast(1),
                    detail = "${hop.use.name.lowercase()} @ ${hop.boilMinutes}m (${hop.alphaAcidPercent}% AA)",
                )
            }
        return steps
    }

    fun celsiusToFahrenheit(c: Double): Double = round1(c * 9.0 / 5.0 + 32.0)

    fun litersToGallons(l: Double): Double = round2(l / LITERS_PER_GALLON)

    fun gramsToOunces(g: Double): Double = round2(g / 28.349523125)

    private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0

    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0

    private fun round3(v: Double): Double = (v * 1000.0).roundToInt() / 1000.0
}
