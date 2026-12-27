package com.northfield.mashforge.nativebridge

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.mashforge.MainActivity
import com.northfield.mashforge.R
import com.northfield.mashforge.data.local.MashForgeDatabase
import com.northfield.mashforge.data.local.MashForgeRepository
import com.northfield.mashforge.data.prefs.PreferencesRepository
import com.northfield.mashforge.domain.engine.BrewChemistryEngine
import com.northfield.mashforge.domain.model.PresetData

data class WidgetBrewSnapshot(
    val recipeName: String,
    val stepTitle: String,
    val stepProgress: String,
    val targetTempC: Double,
    val predictedMashPh: Double,
)

class BrewDayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadWidgetSnapshot(context)
        provideContent {
            GlanceTheme {
                WidgetCard(context = context, snapshot = snapshot)
            }
        }
    }

    @Composable
    private fun WidgetCard(
        context: Context,
        snapshot: WidgetBrewSnapshot,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(20.dp)
                .padding(14.dp)
                .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_header_format, snapshot.stepProgress),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = context.getString(R.string.widget_ph_format, snapshot.predictedMashPh.toString()),
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = snapshot.recipeName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "${snapshot.stepTitle} · ${snapshot.targetTempC}°C",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 13.sp,
                ),
                maxLines = 2,
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_next_step),
                    modifier = GlanceModifier
                        .background(GlanceTheme.colors.primaryContainer)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(actionRunCallback<NextBrewStepAction>()),
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = context.getString(R.string.widget_open_lab),
                    modifier = GlanceModifier
                        .background(GlanceTheme.colors.secondaryContainer)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }

    companion object {
        suspend fun loadWidgetSnapshot(context: Context): WidgetBrewSnapshot {
            val prefs = PreferencesRepository(context)
            val snap = prefs.getSnapshot()
            val repo = MashForgeRepository(MashForgeDatabase.getInstance(context).mashForgeDao())
            val recipes = repo.getAllRecipesSnapshot().ifEmpty { PresetData.starterRecipes }
            val active = recipes.find { it.id == snap.activeRecipeId } ?: recipes.first()

            val mash = BrewChemistryEngine.computeStrikeWater(
                mashTargetTempC = active.mashTargetTempC,
                grainTempC = active.grainTempC,
                totalGrainKg = active.grainBill.sumOf { it.weightKg },
                mashThicknessLPerKg = active.mashThicknessLPerKg,
                mashTunLossC = active.mashTunLossC,
                boilVolumeLiters = active.boilVolumeLiters,
            )
            val saltPlan = BrewChemistryEngine.solveSaltAndAcidAdditions(
                sourceWater = active.sourceWater,
                targetBalance01 = active.targetSulfateBalance,
                targetCalciumPpm = active.targetCalciumPpm,
                targetMashPh = active.targetMashPh,
                mashWaterLiters = mash.mashWaterLiters,
                grains = active.grainBill,
                usePhosphoricAcid = active.usePhosphoricAcid,
            )
            val steps = BrewChemistryEngine.buildBrewSchedule(active, mash)
            val idx = snap.activeBrewStepIndex.coerceIn(0, steps.lastIndex.coerceAtLeast(0))
            val currentStep = steps[idx]

            return WidgetBrewSnapshot(
                recipeName = active.name,
                stepTitle = currentStep.title,
                stepProgress = context.getString(R.string.widget_step_progress, idx + 1, steps.size),
                targetTempC = currentStep.targetTempC,
                predictedMashPh = saltPlan.predictedMashPh,
            )
        }

        suspend fun updateAllWidgets(context: Context) {
            runCatching {
                BrewDayWidget().updateAll(context.applicationContext)
            }
        }
    }
}

class NextBrewStepAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val prefs = PreferencesRepository(context)
        val snap = prefs.getSnapshot()
        val repo = MashForgeRepository(MashForgeDatabase.getInstance(context).mashForgeDao())
        val recipes = repo.getAllRecipesSnapshot().ifEmpty { PresetData.starterRecipes }
        val active = recipes.find { it.id == snap.activeRecipeId } ?: recipes.first()
        val mash = BrewChemistryEngine.computeStrikeWater(
            mashTargetTempC = active.mashTargetTempC,
            grainTempC = active.grainTempC,
            totalGrainKg = active.grainBill.sumOf { it.weightKg },
            mashThicknessLPerKg = active.mashThicknessLPerKg,
            mashTunLossC = active.mashTunLossC,
            boilVolumeLiters = active.boilVolumeLiters,
        )
        val steps = BrewChemistryEngine.buildBrewSchedule(active, mash)
        val next = (snap.activeBrewStepIndex + 1) % steps.size.coerceAtLeast(1)
        prefs.setActiveBrewStepIndex(next)
        BrewDayWidget.updateAllWidgets(context)
    }
}

class BrewDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BrewDayWidget()
}
