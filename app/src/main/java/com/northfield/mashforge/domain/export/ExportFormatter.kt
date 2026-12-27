package com.northfield.mashforge.domain.export

import com.northfield.mashforge.domain.model.BoilColorSummary
import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.GrainAddition
import com.northfield.mashforge.domain.model.GrainCategory
import com.northfield.mashforge.domain.model.HopAddition
import com.northfield.mashforge.domain.model.HopUse
import com.northfield.mashforge.domain.model.MashInfusionResult
import com.northfield.mashforge.domain.model.RefractometerResult
import com.northfield.mashforge.domain.model.SaltAndAcidPlan
import com.northfield.mashforge.domain.model.WaterIonProfile
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.InputSource

object ExportFormatter {

    const val MAX_IMPORT_BYTES = 512 * 1024
    private const val MAX_ITEMS_PER_SECTION = 50
    private val FORMULA_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(value: String): String {
        val cleaned = value.replace("\u0000", "")
        val neutralized = if (cleaned.isNotEmpty() && cleaned[0] in FORMULA_PREFIXES) {
            "'$cleaned"
        } else {
            cleaned
        }
        val needsQuotes = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun toCsvReport(
        recipe: BrewRecipe,
        saltPlan: SaltAndAcidPlan,
        mashResult: MashInfusionResult,
        boilSummary: BoilColorSummary,
        refractometerResult: RefractometerResult,
    ): String {
        val rows = mutableListOf(
            listOf("Section", "Metric", "Value", "Unit"),
            listOf("Batch", "Recipe Name", recipe.name, ""),
            listOf("Batch", "Style", recipe.styleName, ""),
            listOf("Batch", "Batch Volume", recipe.batchVolumeLiters.toString(), "L"),
            listOf("Water", "Source Profile", recipe.sourceWater.name, ""),
            listOf(
                "Water",
                "Target Ca / Mg / Na",
                "${saltPlan.resultingProfile.calciumPpm} / " +
                    "${saltPlan.resultingProfile.magnesiumPpm} / " +
                    "${saltPlan.resultingProfile.sodiumPpm}",
                "ppm",
            ),
            listOf(
                "Water",
                "Target SO4 / Cl",
                "${saltPlan.resultingProfile.sulfatePpm} / ${saltPlan.resultingProfile.chloridePpm}",
                "ppm",
            ),
            listOf("Water", "SO4:Cl Ratio", saltPlan.sulfateToChlorideRatio.toString(), saltPlan.balanceDescriptor),
            listOf("Water", "Residual Alkalinity", saltPlan.residualAlkalinityCaCo3.toString(), "ppm CaCO3"),
            listOf("Water", "Predicted Mash pH", saltPlan.predictedMashPh.toString(), "pH"),
            listOf("Salts", "Gypsum (CaSO4)", saltPlan.gypsumGrams.toString(), "g"),
            listOf("Salts", "Calcium Chloride (CaCl2)", saltPlan.calciumChlorideGrams.toString(), "g"),
            listOf("Salts", "Epsom Salt (MgSO4)", saltPlan.epsomGrams.toString(), "g"),
            listOf("Acid", "Lactic 88%", saltPlan.lacticAcid88Ml.toString(), "mL"),
            listOf("Acid", "Phosphoric 10%", saltPlan.phosphoricAcid10Ml.toString(), "mL"),
            listOf("Mash", "Strike Temp", mashResult.strikeTempC.toString(), "C"),
            listOf(
                "Mash",
                "Mash / Sparge Water",
                "${mashResult.mashWaterLiters} / ${mashResult.spargeWaterLiters}",
                "L",
            ),
            listOf("Boil", "Estimated OG", "%.3f".format(boilSummary.estimatedOg), "SG"),
            listOf("Boil", "Bitterness", boilSummary.totalIbu.toString(), "IBU"),
            listOf("Boil", "Color", boilSummary.moreySrm.toString(), "SRM"),
            listOf(
                "Refractometer",
                "Corrected OG / FG",
                "${"%.3f".format(refractometerResult.originalGravitySg)} / " +
                    "%.3f".format(refractometerResult.correctedFinalGravitySg),
                "SG",
            ),
            listOf("Refractometer", "Estimated ABV", refractometerResult.abvPercent.toString(), "%"),
            listOf(
                "Refractometer",
                "Apparent Attenuation",
                refractometerResult.apparentAttenuationPercent.toString(),
                "%",
            ),
        )
        recipe.grainBill.forEach { grain ->
            rows += listOf("Grain", grain.name, grain.weightKg.toString(), "kg (${grain.lovibond} L)")
        }
        recipe.hopSchedule.forEach { hop ->
            val detail = "g @ ${hop.boilMinutes}m (${hop.alphaAcidPercent}% AA)"
            rows += listOf("Hop", hop.name, hop.weightGrams.toString(), detail)
        }
        return rows.joinToString("\n") { row ->
            row.joinToString(",") { sanitizeCsvCell(it) }
        }
    }

    fun toBeerXml(
        recipe: BrewRecipe,
        saltPlan: SaltAndAcidPlan,
        mashResult: MashInfusionResult,
        boilSummary: BoilColorSummary,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
        sb.appendLine("<RECIPES><RECIPE>")
        sb.appendLine("  <NAME>${escapeXml(recipe.name)}</NAME>")
        sb.appendLine("  <VERSION>1</VERSION>")
        sb.appendLine("  <TYPE>All Grain</TYPE>")
        sb.appendLine("  <BATCH_SIZE>${recipe.batchVolumeLiters}</BATCH_SIZE>")
        sb.appendLine("  <BOIL_SIZE>${recipe.boilVolumeLiters}</BOIL_SIZE>")
        sb.appendLine("  <BOIL_TIME>${recipe.boilMinutes}</BOIL_TIME>")
        sb.appendLine("  <OG>${"%.3f".format(boilSummary.estimatedOg)}</OG>")
        sb.appendLine("  <IBU>${boilSummary.totalIbu}</IBU>")
        sb.appendLine("  <EST_COLOR>${boilSummary.moreySrm}</EST_COLOR>")
        sb.appendLine("  <STYLE><NAME>${escapeXml(recipe.styleName)}</NAME></STYLE>")
        sb.appendLine("  <WATERS><WATER>")
        sb.appendLine("    <NAME>${escapeXml(saltPlan.resultingProfile.name)}</NAME>")
        sb.appendLine("    <AMOUNT>${mashResult.mashWaterLiters}</AMOUNT>")
        sb.appendLine("    <CALCIUM>${saltPlan.resultingProfile.calciumPpm}</CALCIUM>")
        sb.appendLine("    <BICARBONATE>${saltPlan.resultingProfile.bicarbonatePpm}</BICARBONATE>")
        sb.appendLine("    <SULFATE>${saltPlan.resultingProfile.sulfatePpm}</SULFATE>")
        sb.appendLine("    <CHLORIDE>${saltPlan.resultingProfile.chloridePpm}</CHLORIDE>")
        sb.appendLine("    <SODIUM>${saltPlan.resultingProfile.sodiumPpm}</SODIUM>")
        sb.appendLine("    <MAGNESIUM>${saltPlan.resultingProfile.magnesiumPpm}</MAGNESIUM>")
        sb.appendLine("  </WATER></WATERS>")
        sb.appendLine("  <FERMENTABLES>")
        recipe.grainBill.forEach { grain ->
            sb.appendLine("    <FERMENTABLE>")
            sb.appendLine("      <NAME>${escapeXml(grain.name)}</NAME>")
            sb.appendLine("      <AMOUNT>${grain.weightKg}</AMOUNT>")
            sb.appendLine("      <COLOR>${grain.lovibond}</COLOR>")
            sb.appendLine("      <YIELD>${"%.1f".format((grain.extractPotentialPpg / 46.0) * 100.0)}</YIELD>")
            sb.appendLine("    </FERMENTABLE>")
        }
        sb.appendLine("  </FERMENTABLES>")
        sb.appendLine("  <HOPS>")
        recipe.hopSchedule.forEach { hop ->
            val useLabel =
                when (hop.use) {
                    HopUse.DRY_HOP -> "Dry Hop"
                    HopUse.WHIRLPOOL -> "Aroma"
                    HopUse.BOIL -> "Boil"
                }
            sb.appendLine("    <HOP>")
            sb.appendLine("      <NAME>${escapeXml(hop.name)}</NAME>")
            sb.appendLine("      <ALPHA>${hop.alphaAcidPercent}</ALPHA>")
            sb.appendLine("      <AMOUNT>${hop.weightGrams / 1000.0}</AMOUNT>")
            sb.appendLine("      <USE>$useLabel</USE>")
            sb.appendLine("      <TIME>${hop.boilMinutes}</TIME>")
            sb.appendLine("    </HOP>")
        }
        sb.appendLine("  </HOPS>")
        sb.appendLine("</RECIPE></RECIPES>")
        return sb.toString()
    }

    fun parseBeerXmlBounded(xml: String): Result<BrewRecipe> = runCatching {
        val bytes = xml.toByteArray(Charsets.UTF_8)
        require(bytes.isNotEmpty() && bytes.size <= MAX_IMPORT_BYTES) {
            "BeerXML exceeds maximum allowed size (${MAX_IMPORT_BYTES / 1024} KB)."
        }
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            isExpandEntityReferences = false
        }
        val doc = factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        val recipes = doc.getElementsByTagName("RECIPE")
        require(recipes.length > 0) { "No <RECIPE> element found in BeerXML." }
        val r = recipes.item(0) as Element

        val name = textTag(r, "NAME").ifBlank { "Imported BeerXML Batch" }.take(80)
        val batchSize = textTag(r, "BATCH_SIZE").toDoubleOrNull()?.coerceIn(1.0, 500.0) ?: 20.0
        val boilSize = textTag(r, "BOIL_SIZE").toDoubleOrNull()?.coerceIn(batchSize, 600.0) ?: (batchSize + 4.5)
        val boilTime = textTag(r, "BOIL_TIME").toDoubleOrNull()?.toInt()?.coerceIn(15, 180) ?: 60

        val grains = parseFermentables(r)
        val hops = parseHops(r)
        val styleLabel =
            textTag(r, "STYLE")
                .lineSequence()
                .firstOrNull()
                ?.trim()
                ?.take(60)
                .orEmpty()
                .ifBlank { "All-Grain" }

        BrewRecipe(
            id = "imported_${System.currentTimeMillis()}",
            name = name,
            styleName = styleLabel,
            batchVolumeLiters = batchSize,
            boilVolumeLiters = boilSize,
            boilMinutes = boilTime,
            grainBill = grains.ifEmpty {
                listOf(GrainAddition("imp_g_0", "2-Row Pale Malt", 4.5, 2.0))
            },
            hopSchedule = hops,
            sourceWater = WaterIonProfile("ro_default", "RO / Distilled", 2.0, 0.5, 2.0, 4.0, 4.0, 10.0),
            targetSulfateBalance = 0.55,
            targetCalciumPpm = 80.0,
            targetMashPh = 5.35,
            mashTargetTempC = 66.5,
            grainTempC = 20.0,
            mashThicknessLPerKg = 3.0,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }

    private fun parseFermentables(recipeElement: Element): List<GrainAddition> {
        val grains = mutableListOf<GrainAddition>()
        val fermNodes = recipeElement.getElementsByTagName("FERMENTABLE")
        val grainLimit = minOf(fermNodes.length, MAX_ITEMS_PER_SECTION)
        for (i in 0 until grainLimit) {
            val el = fermNodes.item(i) as Element
            val lovibond = textTag(el, "COLOR").toDoubleOrNull()?.coerceIn(0.5, 650.0) ?: 3.0
            val grainName = textTag(el, "NAME").ifBlank { "Malt ${i + 1}" }.take(60)
            val category =
                when {
                    grainName.contains("acid", ignoreCase = true) -> GrainCategory.ACIDULATED
                    lovibond >= 150.0 -> GrainCategory.ROASTED
                    lovibond >= 15.0 -> GrainCategory.CRYSTAL_CARAMEL
                    else -> GrainCategory.BASE
                }
            grains +=
                GrainAddition(
                    id = "imp_g_$i",
                    name = grainName,
                    weightKg = textTag(el, "AMOUNT").toDoubleOrNull()?.coerceIn(0.01, 200.0) ?: 1.0,
                    lovibond = lovibond,
                    category = category,
                )
        }
        return grains
    }

    private fun parseHops(recipeElement: Element): List<HopAddition> {
        val hops = mutableListOf<HopAddition>()
        val hopNodes = recipeElement.getElementsByTagName("HOP")
        val hopLimit = minOf(hopNodes.length, MAX_ITEMS_PER_SECTION)
        for (i in 0 until hopLimit) {
            val el = hopNodes.item(i) as Element
            val useText = textTag(el, "USE")
            val use =
                when {
                    useText.contains("dry", ignoreCase = true) -> HopUse.DRY_HOP
                    useText.contains("aroma", ignoreCase = true) ||
                        useText.contains("whirlpool", ignoreCase = true) -> HopUse.WHIRLPOOL
                    else -> HopUse.BOIL
                }
            val amountKg = textTag(el, "AMOUNT").toDoubleOrNull()?.coerceIn(0.001, 10.0) ?: 0.025
            hops +=
                HopAddition(
                    id = "imp_h_$i",
                    name = textTag(el, "NAME").ifBlank { "Hop ${i + 1}" }.take(50),
                    weightGrams = (amountKg * 1000.0).coerceIn(1.0, 2000.0),
                    alphaAcidPercent = textTag(el, "ALPHA").toDoubleOrNull()?.coerceIn(1.0, 25.0) ?: 6.0,
                    boilMinutes = textTag(el, "TIME").toDoubleOrNull()?.toInt()?.coerceIn(0, 120) ?: 15,
                    use = use,
                )
        }
        return hops
    }

    private fun textTag(parent: Element, tag: String): String {
        val list = parent.getElementsByTagName(tag)
        if (list.length == 0) return ""
        return list.item(0)?.textContent?.trim().orEmpty()
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
