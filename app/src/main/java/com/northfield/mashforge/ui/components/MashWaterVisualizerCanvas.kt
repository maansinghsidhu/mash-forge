package com.northfield.mashforge.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.mashforge.R
import com.northfield.mashforge.domain.model.BoilColorSummary
import com.northfield.mashforge.domain.model.SaltAndAcidPlan
import com.northfield.mashforge.ui.theme.TabularMetricStyle
import kotlin.math.roundToInt

/**
 * Signature MashForge Interactive Canvas:
 * 1) Interactive Sulfate-to-Chloride balance spectrum slider with haptic detents
 * 2) Live Morey SRM pint-glass gradient canvas with foam collar & micro-bubbles
 * 3) Ca / SO4 / Cl ion gauge rings
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MashWaterVisualizerCanvas(
    targetBalance01: Double,
    saltPlan: SaltAndAcidPlan,
    boilSummary: BoilColorSummary,
    onBalanceChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var lastDetentBucket by remember { mutableIntStateOf((targetBalance01 * 4).roundToInt()) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val caSweep by animateFloatAsState(
        targetValue = (saltPlan.resultingProfile.calciumPpm / 200.0).toFloat().coerceIn(0.05f, 1f) * 260f,
        animationSpec = tween(350),
        label = "ca_sweep",
    )
    val so4Sweep by animateFloatAsState(
        targetValue = (saltPlan.resultingProfile.sulfatePpm / 350.0).toFloat().coerceIn(0.05f, 1f) * 260f,
        animationSpec = tween(350),
        label = "so4_sweep",
    )
    val clSweep by animateFloatAsState(
        targetValue = (saltPlan.resultingProfile.chloridePpm / 250.0).toFloat().coerceIn(0.05f, 1f) * 260f,
        animationSpec = tween(350),
        label = "cl_sweep",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("signature_water_srm_canvas"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, outlineColor),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Live Morey SRM Pint-Glass Gradient Canvas
                val wortColor = Color(boilSummary.srmHex)
                val wortDeepColor = wortColor.copy(
                    red = (wortColor.red * 0.72f).coerceIn(0f, 1f),
                    green = (wortColor.green * 0.68f).coerceIn(0f, 1f),
                    blue = (wortColor.blue * 0.68f).coerceIn(0f, 1f),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(88.dp),
                ) {
                    val beerColorCd = stringResource(R.string.canvas_beer_color_cd, boilSummary.moreySrm)
                    Canvas(
                        modifier = Modifier
                            .size(width = 76.dp, height = 104.dp)
                            .semantics {
                                contentDescription = beerColorCd
                            },
                    ) {
                        val w = size.width
                        val h = size.height
                        val glassPath = Path().apply {
                            moveTo(w * 0.16f, h * 0.08f)
                            lineTo(w * 0.84f, h * 0.08f)
                            lineTo(w * 0.76f, h * 0.90f)
                            lineTo(w * 0.24f, h * 0.90f)
                            close()
                        }
                        val liquidPath = Path().apply {
                            moveTo(w * 0.185f, h * 0.24f)
                            lineTo(w * 0.815f, h * 0.24f)
                            lineTo(w * 0.75f, h * 0.87f)
                            lineTo(w * 0.25f, h * 0.87f)
                            close()
                        }
                        val foamPath = Path().apply {
                            moveTo(w * 0.175f, h * 0.10f)
                            lineTo(w * 0.825f, h * 0.10f)
                            lineTo(w * 0.815f, h * 0.24f)
                            lineTo(w * 0.185f, h * 0.24f)
                            close()
                        }
                        drawPath(
                            path = liquidPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(wortColor, wortDeepColor),
                                startY = h * 0.24f,
                                endY = h * 0.87f,
                            ),
                        )
                        drawPath(path = foamPath, color = Color(0xFFFFFBF2))
                        // Micro-bubbles & glass shine
                        val bubbleColor = Color.White.copy(alpha = 0.22f)
                        drawCircle(bubbleColor, radius = 2.2f, center = Offset(w * 0.36f, h * 0.65f))
                        drawCircle(bubbleColor, radius = 1.8f, center = Offset(w * 0.60f, h * 0.48f))
                        drawCircle(bubbleColor, radius = 1.6f, center = Offset(w * 0.48f, h * 0.74f))
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = Offset(w * 0.24f, h * 0.14f),
                            end = Offset(w * 0.29f, h * 0.84f),
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Round,
                        )
                        drawPath(
                            path = glassPath,
                            color = onSurfaceColor.copy(alpha = 0.55f),
                            style = Stroke(width = 2.5f),
                        )
                    }
                    Text(
                        text = stringResource(R.string.canvas_srm_label, boilSummary.moreySrm),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.canvas_ibu_label, boilSummary.totalIbu),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Ca / SO4 / Cl Ion Gauge Rings + Live Telemetry
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IonRingGauge(
                            label = "Ca²⁺",
                            valueText = "${saltPlan.resultingProfile.calciumPpm.roundToInt()}",
                            sweepDegrees = caSweep,
                            ringColor = primaryColor,
                            trackColor = outlineColor,
                        )
                        IonRingGauge(
                            label = "SO₄²⁻",
                            valueText = "${saltPlan.resultingProfile.sulfatePpm.roundToInt()}",
                            sweepDegrees = so4Sweep,
                            ringColor = tertiaryColor,
                            trackColor = outlineColor,
                        )
                        IonRingGauge(
                            label = "Cl⁻",
                            valueText = "${saltPlan.resultingProfile.chloridePpm.roundToInt()}",
                            sweepDegrees = clSweep,
                            ringColor = secondaryColor,
                            trackColor = outlineColor,
                        )
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceContainer,
                                RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.canvas_mash_ph_heading),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${saltPlan.predictedMashPh}",
                                style = TabularMetricStyle.copy(
                                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("text_predicted_mash_ph"),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.canvas_so4_cl_heading),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${saltPlan.sulfateToChlorideRatio} · ${saltPlan.balanceDescriptor}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.testTag("text_so4_cl_ratio"),
                            )
                        }
                    }
                }
            }

            // Interactive Sulfate-to-Chloride Balance Spectrum Slider
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.canvas_malty_endpoint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.canvas_spectrum_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.canvas_crisp_endpoint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                val sliderCd = stringResource(R.string.canvas_slider_cd)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("so4_cl_spectrum_slider")
                        .semantics {
                            contentDescription = sliderCd
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val next = (offset.x / size.width.toFloat()).toDouble().coerceIn(0.0, 1.0)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBalanceChange(next)
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val next = (change.position.x / size.width.toFloat()).toDouble().coerceIn(0.0, 1.0)
                                val bucket = (next * 4).roundToInt()
                                if (bucket != lastDetentBucket) {
                                    lastDetentBucket = bucket
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onBalanceChange(next)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp),
                    ) {
                        val barY = size.height / 2f
                        val barHeight = 12.dp.toPx()
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(secondaryColor, tertiaryColor, primaryColor),
                            ),
                            topLeft = Offset(0f, barY - barHeight / 2f),
                            size = Size(size.width, barHeight),
                            cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f),
                        )
                        // Detent ticks
                        listOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f).forEach { tick ->
                            val x = tick * size.width
                            drawLine(
                                color = Color.White.copy(alpha = 0.65f),
                                start = Offset(x, barY - barHeight / 2f),
                                end = Offset(x, barY + barHeight / 2f),
                                strokeWidth = 2f,
                            )
                        }
                        val thumbX = (targetBalance01.toFloat().coerceIn(0f, 1f)) * size.width
                        drawCircle(
                            color = onSurfaceColor,
                            radius = 12.dp.toPx(),
                            center = Offset(thumbX, barY),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 8.dp.toPx(),
                            center = Offset(thumbX, barY),
                        )
                        drawCircle(
                            color = primaryColor,
                            radius = 4.dp.toPx(),
                            center = Offset(thumbX, barY),
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = targetBalance01 < 0.30,
                        onClick = { onBalanceChange(0.15) },
                        label = { Text(stringResource(R.string.chip_balance_malty)) },
                        modifier = Modifier.testTag("balance_malty"),
                    )
                    FilterChip(
                        selected = targetBalance01 in 0.35..0.62,
                        onClick = { onBalanceChange(0.48) },
                        label = { Text(stringResource(R.string.chip_balance_balanced)) },
                        modifier = Modifier.testTag("balance_balanced"),
                    )
                    FilterChip(
                        selected = targetBalance01 > 0.68,
                        onClick = { onBalanceChange(0.84) },
                        label = { Text(stringResource(R.string.chip_balance_crisp)) },
                        modifier = Modifier.testTag("balance_crisp"),
                    )
                }
            }
        }
    }
}

@Composable
private fun IonRingGauge(
    label: String,
    valueText: String,
    sweepDegrees: Float,
    ringColor: Color,
    trackColor: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(52.dp)) {
                val stroke = 5.5.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = ringColor,
                    startAngle = 140f,
                    sweepAngle = sweepDegrees,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
