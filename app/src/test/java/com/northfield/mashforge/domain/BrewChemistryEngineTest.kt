package com.northfield.mashforge.domain

import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.model.GrainAddition
import com.northfield.mashforge.domain.model.GrainCategory
import com.northfield.mashforge.domain.model.HopAddition
import com.northfield.mashforge.domain.model.HopUse
import com.northfield.mashforge.domain.model.PresetData
import com.northfield.mashforge.domain.model.RefractometerReading
import com.northfield.mashforge.domain.model.WaterIonProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrewChemistryEngineTest {

    @Test
    fun `palmer mosher residual alkalinity matches formula`() {
        val alk = BrewChemistryEngine.alkalinityAsCaCo3(bicarbonatePpm = 122.034)
        assertEquals(100.0, alk, 0.2)

        val ra = BrewChemistryEngine.residualAlkalinityCaCo3(
            alkalinityCaCo3 = 100.0,
            calciumPpm = 70.0,
            magnesiumPpm = 14.0,
        )
        // RA = 100 - (70/3.5 + 14/7.0) = 100 - (20 + 2) = 78.0
        assertEquals(78.0, ra, 0.01)
    }

    @Test
    fun `roasted malts lower predicted mash pH compared to all-pilsner grain bill`() {
        val softWater = PresetData.waterProfiles.first()
        val pilsGrains = listOf(GrainAddition("b1", "Pilsner", 5.0, 1.8, 37.0, GrainCategory.BASE))
        val stoutGrains = listOf(
            GrainAddition("b1", "Pale", 4.2, 2.5, 37.0, GrainCategory.BASE),
            GrainAddition("r1", "Roasted Barley", 0.8, 500.0, 25.0, GrainCategory.ROASTED),
        )

        val pilsPh = BrewChemistryEngine.predictMashPh(pilsGrains, softWater, 15.0, 0.0, 0.0)
        val stoutPh = BrewChemistryEngine.predictMashPh(stoutGrains, softWater, 15.0, 0.0, 0.0)

        assertTrue("Expected stout pH ($stoutPh) < pilsner pH ($pilsPh)", stoutPh < pilsPh)
    }

    @Test
    fun `salt solver shifts sulfate to chloride ratio across balance slider`() {
        val roWater = WaterIonProfile("ro", "RO", 2.0, 0.5, 2.0, 4.0, 4.0, 10.0)
        val grains = PresetData.starterRecipes.first().grainBill

        val maltyPlan = BrewChemistryEngine.solveSaltAndAcidAdditions(
            sourceWater = roWater,
            targetBalance01 = 0.10,
            targetCalciumPpm = 80.0,
            targetMashPh = 5.35,
            mashWaterLiters = 16.0,
            grains = grains,
            usePhosphoricAcid = false,
        )
        val crispPlan = BrewChemistryEngine.solveSaltAndAcidAdditions(
            sourceWater = roWater,
            targetBalance01 = 0.90,
            targetCalciumPpm = 80.0,
            targetMashPh = 5.35,
            mashWaterLiters = 16.0,
            grains = grains,
            usePhosphoricAcid = false,
        )

        assertTrue(maltyPlan.calciumChlorideGrams > maltyPlan.gypsumGrams)
        assertTrue(crispPlan.gypsumGrams > crispPlan.calciumChlorideGrams)
        assertTrue(crispPlan.sulfateToChlorideRatio > maltyPlan.sulfateToChlorideRatio)
        assertEquals(5.35, crispPlan.predictedMashPh, 0.08)
    }

    @Test
    fun `palmer strike water infusion computes accurate temperature`() {
        val result = BrewChemistryEngine.computeStrikeWater(
            mashTargetTempC = 66.0,
            grainTempC = 20.0,
            totalGrainKg = 5.0,
            mashThicknessLPerKg = 3.0,
            mashTunLossC = 1.0,
            boilVolumeLiters = 24.5,
        )
        // Tw = (0.416 / 3.0) * (66 - 20) + 66 + 1 = 6.378 + 67 = 73.4 C
        assertEquals(15.0, result.mashWaterLiters, 0.1)
        assertEquals(73.4, result.strikeTempC, 0.2)
        assertTrue(result.spargeWaterLiters > 10.0)
    }

    @Test
    fun `tinseth ibu and morey srm match expected brewing ranges`() {
        val grains = listOf(
            GrainAddition("g1", "Pale 2-Row", 4.5, 2.5, 37.0, GrainCategory.BASE),
            GrainAddition("g2", "Crystal 60", 0.5, 60.0, 34.0, GrainCategory.CRYSTAL_CARAMEL),
        )
        val hops = listOf(
            HopAddition("h1", "Magnum", 25.0, 12.0, 60, HopUse.BOIL),
            HopAddition("h2", "Citra", 50.0, 13.0, 0, HopUse.DRY_HOP),
        )

        val summary = BrewChemistryEngine.computeBoilIbuAndSrm(
            grains = grains,
            hops = hops,
            batchVolumeLiters = 20.0,
            boilVolumeLiters = 24.0,
        )

        assertTrue("Expected OG in 1.045..1.060, got ${summary.estimatedOg}", summary.estimatedOg in 1.045..1.060)
        assertTrue("Expected IBU in 25..45, got ${summary.totalIbu}", summary.totalIbu in 25.0..45.0)
        assertTrue("Expected SRM in 7..13, got ${summary.moreySrm}", summary.moreySrm in 7.0..13.0)
    }

    @Test
    fun `sean terrill cubic corrects fermented refractometer brix to accurate fg and abv`() {
        val reading = RefractometerReading(
            originalBrix = 13.5,
            finalBrix = 6.5,
            wortCorrectionFactor = 1.04,
            rawHydrometerSg = 1.011,
            sampleHydrometerTempC = 32.0,
            calibratedHydrometerTempC = 20.0,
        )
        val res = BrewChemistryEngine.computeRefractometerAbv(reading)

        assertTrue("Expected OG ~1.052, got ${res.originalGravitySg}", res.originalGravitySg in 1.049..1.055)
        assertTrue(
            "Expected corrected FG ~1.011, got ${res.correctedFinalGravitySg}",
            res.correctedFinalGravitySg in 1.007..1.015,
        )
        assertTrue("Expected ABV ~5.3%, got ${res.abvPercent}", res.abvPercent in 4.8..6.0)
        assertTrue("Warmer hydrometer sample must adjust SG upward", res.tempCorrectedHydrometerSg > 1.011)
    }
}
