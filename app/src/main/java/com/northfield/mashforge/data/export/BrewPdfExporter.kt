package com.northfield.mashforge.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.mashforge.domain.model.BoilColorSummary
import com.northfield.mashforge.domain.model.BrewRecipe
import com.northfield.mashforge.domain.model.MashInfusionResult
import com.northfield.mashforge.domain.model.RefractometerResult
import com.northfield.mashforge.domain.model.SaltAndAcidPlan
import java.io.File
import java.io.FileOutputStream

object BrewPdfExporter {

    fun generateBrewSheetPdf(
        context: Context,
        recipe: BrewRecipe,
        saltPlan: SaltAndAcidPlan,
        mashResult: MashInfusionResult,
        boilSummary: BoilColorSummary,
        refractometerResult: RefractometerResult,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = recipe.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(36).ifBlank { "brew_sheet" }
        val outFile = File(exportDir, "${safeName}_spec.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.rgb(0xA3, 0x48, 0x18)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(0x2A, 0x6B, 0x5D)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(0x1C, 0x16, 0x12)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        var y = 48f
        canvas.drawText("MASHFORGE — BREW-DAY SPEC SHEET", 36f, y, headerPaint)
        y += 22f
        val headerSub = "${recipe.name} (${recipe.styleName}) · ${recipe.batchVolumeLiters} L Batch"
        canvas.drawText(headerSub, 36f, y, bodyPaint)
        y += 26f

        canvas.drawText("WATER CHEMISTRY & SALT SOLVER", 36f, y, sectionPaint)
        y += 18f
        val profile = saltPlan.resultingProfile
        val waterLines =
            listOf(
                "Source: ${recipe.sourceWater.name}",
                "Target Ions (ppm): Ca ${profile.calciumPpm} | Mg ${profile.magnesiumPpm} | " +
                    "SO4 ${profile.sulfatePpm} | Cl ${profile.chloridePpm}",
                "SO4:Cl Ratio: ${saltPlan.sulfateToChlorideRatio} (${saltPlan.balanceDescriptor}) | " +
                    "RA: ${saltPlan.residualAlkalinityCaCo3} ppm",
                "Predicted Mash pH: ${saltPlan.predictedMashPh} (Target ${recipe.targetMashPh})",
                "Additions: Gypsum ${saltPlan.gypsumGrams}g | CaCl2 ${saltPlan.calciumChlorideGrams}g | " +
                    "Epsom ${saltPlan.epsomGrams}g",
                "Acidulation: Lactic 88% ${saltPlan.lacticAcid88Ml} mL | " +
                    "Phosphoric 10% ${saltPlan.phosphoricAcid10Ml} mL",
            )
        waterLines.forEach { line ->
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 16f
        }

        y += 12f
        canvas.drawText("MASH STRIKE & BOIL PROFILE", 36f, y, sectionPaint)
        y += 18f
        val mashLines =
            listOf(
                "Strike Temp: ${mashResult.strikeTempC} C " +
                    "(Mash ${recipe.mashTargetTempC} C, Grain ${recipe.grainTempC} C)",
                "Mash Water: ${mashResult.mashWaterLiters} L | Sparge: ${mashResult.spargeWaterLiters} L | " +
                    "Total: ${mashResult.totalMashVolumeLiters} L",
                "Est OG: ${"%.3f".format(boilSummary.estimatedOg)} | Bitterness: ${boilSummary.totalIbu} IBU | " +
                    "Color: ${boilSummary.moreySrm} SRM",
                "Refractometer Terrill FG: ${"%.3f".format(refractometerResult.correctedFinalGravitySg)} | " +
                    "ABV: ${refractometerResult.abvPercent}%",
            )
        mashLines.forEach { line ->
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 16f
        }

        y += 12f
        canvas.drawText("GRAIN BILL (${recipe.grainBill.size})", 36f, y, sectionPaint)
        y += 18f
        recipe.grainBill.take(10).forEach { g ->
            canvas.drawText("- ${g.name}: ${g.weightKg} kg @ ${g.lovibond} L", 36f, y, bodyPaint)
            y += 15f
        }

        y += 12f
        canvas.drawText("HOP SCHEDULE (${recipe.hopSchedule.size})", 36f, y, sectionPaint)
        y += 18f
        recipe.hopSchedule.take(10).forEach { h ->
            val hopLine =
                "- ${h.name}: ${h.weightGrams} g (${h.alphaAcidPercent}% AA) " +
                    "@ ${h.boilMinutes}m [${h.use.name}]"
            canvas.drawText(hopLine, 36f, y, bodyPaint)
            y += 15f
        }

        doc.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()
        return outFile
    }
}
