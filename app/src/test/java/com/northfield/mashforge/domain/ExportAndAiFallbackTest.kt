package com.northfield.mashforge.domain

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.mashforge.data.ai.WaterAndGrainAiService
import com.northfield.mashforge.data.billing.AppTier
import com.northfield.mashforge.data.billing.BillingCatalog
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.export.ExportFormatter
import com.northfield.mashforge.domain.model.PresetData
import com.northfield.mashforge.domain.model.RefractometerReading
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExportAndAiFallbackTest {

    @Test
    fun `csv formula injection cells are neutralized without overquoting`() {
        assertEquals("'=SUM(A1:A5)", ExportFormatter.sanitizeCsvCell("=SUM(A1:A5)"))
        assertEquals("'+cmd", ExportFormatter.sanitizeCsvCell("+cmd"))
        assertEquals("'-10", ExportFormatter.sanitizeCsvCell("-10"))
        assertEquals("'@evil", ExportFormatter.sanitizeCsvCell("@evil"))
        assertEquals("\"Pale, 2-Row\"", ExportFormatter.sanitizeCsvCell("Pale, 2-Row"))
    }

    @Test
    fun `beerxml export and bounded import roundtrip safely`() {
        val recipe = PresetData.starterRecipes.first()
        val mash = BrewChemistryEngine.computeStrikeWater(66.0, 20.0, 5.3, 3.0, 1.0, 24.5)
        val salt = BrewChemistryEngine.solveSaltAndAcidAdditions(
            recipe.sourceWater,
            recipe.targetSulfateBalance,
            recipe.targetCalciumPpm,
            recipe.targetMashPh,
            mash.mashWaterLiters,
            recipe.grainBill,
            false,
        )
        val boil = BrewChemistryEngine.computeBoilIbuAndSrm(recipe.grainBill, recipe.hopSchedule, 20.0, 24.5)

        val xml = ExportFormatter.toBeerXml(recipe, salt, mash, boil)
        val imported = ExportFormatter.parseBeerXmlBounded(xml)
        assertTrue(imported.isSuccess)
        assertEquals(recipe.name, imported.getOrThrow().name)
        assertEquals(recipe.grainBill.size, imported.getOrThrow().grainBill.size)

        val oversized = "<RECIPES>" + "A".repeat(ExportFormatter.MAX_IMPORT_BYTES + 100) + "</RECIPES>"
        assertTrue(ExportFormatter.parseBeerXmlBounded(oversized).isFailure)
    }

    @Test
    fun `csv report escapes malicious recipe names`() {
        val recipe = PresetData.starterRecipes.first().copy(name = "=HYPERLINK(\"http://bad\")")
        val mash = BrewChemistryEngine.computeStrikeWater(66.0, 20.0, 5.3, 3.0, 1.0, 24.5)
        val salt = BrewChemistryEngine.solveSaltAndAcidAdditions(
            recipe.sourceWater,
            0.5,
            80.0,
            5.35,
            mash.mashWaterLiters,
            recipe.grainBill,
            false,
        )
        val boil = BrewChemistryEngine.computeBoilIbuAndSrm(recipe.grainBill, recipe.hopSchedule, 20.0, 24.5)
        val refr = BrewChemistryEngine.computeRefractometerAbv(RefractometerReading(13.0, 6.0))

        val csv = ExportFormatter.toCsvReport(recipe, salt, mash, boil, refr)
        assertTrue(csv.contains("'=HYPERLINK"))
    }

    @Test
    fun `ai water report deterministic fallback parses municipal ion numbers`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val service = WaterAndGrainAiService(app)
        val parsed = service.parseWaterOrGrainReport(
            "Portland Lab Report\nCalcium 32 ppm, Magnesium 6 ppm, Sodium 11 ppm, " +
                "Chloride 18 ppm, Sulfate 64 ppm, Bicarbonate 55 ppm",
        )
        assertEquals(32.0, parsed.calciumPpm, 0.1)
        assertEquals(6.0, parsed.magnesiumPpm, 0.1)
        assertEquals(18.0, parsed.chloridePpm, 0.1)
        assertEquals(64.0, parsed.sulfatePpm, 0.1)
        assertEquals(55.0, parsed.bicarbonatePpm, 0.1)
        assertFalse(parsed.providerLabel.isBlank())
    }

    @Test
    fun `billing catalog exposes all three play billing v8 SKUs`() {
        val ids = BillingCatalog.defaultProducts.map { it.productId }
        assertTrue(BillingCatalog.PRO_MONTHLY_ID in ids)
        assertTrue(BillingCatalog.PRO_YEARLY_ID in ids)
        assertTrue(BillingCatalog.PRO_LIFETIME_ID in ids)
        assertEquals(AppTier.FREE.name, "FREE")
    }
}
