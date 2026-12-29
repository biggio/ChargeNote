package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VehicleSettings
import com.example.util.CalculationUtils
import com.example.util.ChartMetric
import com.example.util.OverallMetrics
import com.example.util.PeriodGrouping
import com.example.util.PeriodStats
import kotlin.math.max

@Composable
fun EfficiencyTrendChart(
    periodStatsList: List<PeriodStats>,
    overallMetrics: OverallMetrics,
    vehicleSettings: VehicleSettings,
    periodGrouping: PeriodGrouping,
    chartMetric: ChartMetric,
    selectedPeriodKey: String?,
    onGroupingChange: (PeriodGrouping) -> Unit,
    onMetricChange: (ChartMetric) -> Unit,
    onPeriodSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    val dataPoints = remember(periodStatsList, chartMetric) {
        periodStatsList.map { stat ->
            val value = when (chartMetric) {
                ChartMetric.KM_PER_KWH -> stat.efficiencyKmPerKwh
                ChartMetric.KWH_PER_100KM -> stat.consumptionKwhPer100Km
                ChartMetric.COST_PER_KM -> stat.costPerKm
            }
            Pair(stat, value)
        }
    }

    val values = dataPoints.map { it.second }.filter { it > 0 }
    val meanValue = when (chartMetric) {
        ChartMetric.KM_PER_KWH -> overallMetrics.avgEfficiencyKmPerKwh
        ChartMetric.KWH_PER_100KM -> overallMetrics.avgConsumptionKwhPer100Km
        ChartMetric.COST_PER_KM -> overallMetrics.avgCostPerKm
    }
    val bestValue = if (values.isNotEmpty()) {
        if (chartMetric == ChartMetric.KWH_PER_100KM || chartMetric == ChartMetric.COST_PER_KM) {
            values.minOrNull() ?: 0.0
        } else {
            values.maxOrNull() ?: 0.0
        }
    } else 0.0

    val officialValue = if (vehicleSettings.usableBatteryKwh > 0 && vehicleSettings.officialRangeKm > 0) {
        when (chartMetric) {
            ChartMetric.KM_PER_KWH -> vehicleSettings.officialRangeKm / vehicleSettings.usableBatteryKwh
            ChartMetric.KWH_PER_100KM -> (vehicleSettings.usableBatteryKwh / vehicleSettings.officialRangeKm) * 100.0
            ChartMetric.COST_PER_KM -> 0.0
        }
    } else 0.0

    val gridLineColor = colorScheme.outlineVariant.copy(alpha = 0.6f)
    val lineColor = colorScheme.primary
    val pointFillColor = colorScheme.surfaceContainerLow
    val axisLabelArgb = colorScheme.onSurfaceVariant.toArgb()
    val selectedAxisLabelArgb = colorScheme.onSurface.toArgb()

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .testTag("efficiency_trend_chart")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "各期實際電耗趨勢",
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = "SoC 校正",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Period Grouping Pill Segmented Control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHighest)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PeriodGrouping.entries.forEach { grouping ->
                    val isSelected = grouping == periodGrouping
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) colorScheme.primary else Color.Transparent)
                            .clickable { onGroupingChange(grouping) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = grouping.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metric Selector Pill Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChartMetric.entries.forEach { metric ->
                    val isSelected = metric == chartMetric
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onMetricChange(metric) }
                    ) {
                        Text(
                            text = metric.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Legend Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendPill("均值 ${CalculationUtils.formatNumber(meanValue, 2)}", Color(0xFFD97706))
                LegendPill("最佳 ${CalculationUtils.formatNumber(bestValue, 2)}", Color(0xFF059669))
                if (officialValue > 0 && chartMetric != ChartMetric.COST_PER_KM) {
                    LegendPill("${vehicleSettings.ratingStandard} ${CalculationUtils.formatNumber(officialValue, 2)}", colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Canvas Spline Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(dataPoints) {
                            detectTapGestures { offset ->
                                if (dataPoints.isNotEmpty()) {
                                    val leftPadding = 38.dp.toPx()
                                    val rightPadding = 16.dp.toPx()
                                    val chartWidth = size.width - leftPadding - rightPadding
                                    val step = if (dataPoints.size > 1) chartWidth / (dataPoints.size - 1) else chartWidth
                                    val relativeX = (offset.x - leftPadding).coerceIn(0f, chartWidth)
                                    val nearestIndex = ((relativeX + step / 2f) / max(1f, step)).toInt().coerceIn(0, dataPoints.size - 1)
                                    onPeriodSelect(dataPoints[nearestIndex].first.periodKey)
                                }
                            }
                        }
                ) {
                    val leftPadding = 38.dp.toPx()
                    val rightPadding = 16.dp.toPx()
                    val topPadding = 16.dp.toPx()
                    val bottomPadding = 32.dp.toPx()

                    val chartWidth = size.width - leftPadding - rightPadding
                    val chartHeight = size.height - topPadding - bottomPadding

                    val maxValFromData = (values + listOf(meanValue, officialValue, 4.0)).maxOrNull() ?: 7.0
                    val minValFromData = (values + listOf(meanValue)).filter { it > 0 }.minOrNull() ?: 0.0
                    val maxY = (maxValFromData * 1.18).coerceAtLeast(1.0)
                    val minY = if (chartMetric == ChartMetric.COST_PER_KM) 0.0 else (minValFromData * 0.72).coerceAtLeast(0.0)
                    val rangeY = (maxY - minY).coerceAtLeast(0.5)

                    val yTicks = listOf(minY, minY + rangeY * 0.5, maxY)
                    val gridPaint = android.graphics.Paint().apply {
                        color = axisLabelArgb
                        textSize = 28f
                        isAntiAlias = true
                    }

                    for (tick in yTicks) {
                        val yPos = topPadding + chartHeight - (((tick - minY) / rangeY) * chartHeight).toFloat()
                        drawLine(
                            color = gridLineColor,
                            start = Offset(leftPadding, yPos),
                            end = Offset(size.width - rightPadding, yPos),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            String.format(java.util.Locale.US, "%.1f", tick),
                            2.dp.toPx(),
                            yPos + 8f,
                            gridPaint
                        )
                    }

                    // Mean dashed line
                    if (meanValue > 0 && meanValue in minY..maxY) {
                        val meanY = topPadding + chartHeight - (((meanValue - minY) / rangeY) * chartHeight).toFloat()
                        drawLine(
                            color = Color(0xFFD97706),
                            start = Offset(leftPadding, meanY),
                            end = Offset(size.width - rightPadding, meanY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Official dashed line
                    if (officialValue > 0 && chartMetric != ChartMetric.COST_PER_KM && officialValue in minY..maxY) {
                        val offY = topPadding + chartHeight - (((officialValue - minY) / rangeY) * chartHeight).toFloat()
                        drawLine(
                            color = lineColor.copy(alpha = 0.55f),
                            start = Offset(leftPadding, offY),
                            end = Offset(size.width - rightPadding, offY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }

                    if (dataPoints.isNotEmpty()) {
                        val stepX = if (dataPoints.size > 1) chartWidth / (dataPoints.size - 1) else chartWidth / 2f
                        val points = dataPoints.mapIndexed { idx, pair ->
                            val x = if (dataPoints.size == 1) leftPadding + chartWidth / 2f else leftPadding + idx * stepX
                            val v = pair.second.coerceIn(minY, maxY)
                            val y = topPadding + chartHeight - (((v - minY) / rangeY) * chartHeight).toFloat()
                            Offset(x, y)
                        }

                        // Smooth Cubic Bézier Path
                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val ctrlX = (prev.x + curr.x) / 2f
                                cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(points.last().x, topPadding + chartHeight)
                            lineTo(points.first().x, topPadding + chartHeight)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                                startY = topPadding,
                                endY = topPadding + chartHeight
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        points.forEachIndexed { idx, point ->
                            val stat = dataPoints[idx].first
                            val isSelected = stat.periodKey == selectedPeriodKey

                            if (isSelected) {
                                drawLine(
                                    color = lineColor.copy(alpha = 0.45f),
                                    start = Offset(point.x, topPadding),
                                    end = Offset(point.x, topPadding + chartHeight),
                                    strokeWidth = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                )
                                drawCircle(
                                    color = lineColor.copy(alpha = 0.22f),
                                    radius = 12.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = lineColor,
                                    radius = 6.5.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = pointFillColor,
                                    radius = 3.dp.toPx(),
                                    center = point
                                )
                            } else {
                                drawCircle(
                                    color = pointFillColor,
                                    radius = 5.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = lineColor,
                                    radius = 4.dp.toPx(),
                                    style = Stroke(width = 2.2.dp.toPx()),
                                    center = point
                                )
                            }

                            val xLabelPaint = android.graphics.Paint().apply {
                                color = if (isSelected) selectedAxisLabelArgb else axisLabelArgb
                                textSize = if (isSelected) 30f else 26f
                                isFakeBoldText = isSelected
                                isAntiAlias = true
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                            val shouldShowLabel = dataPoints.size <= 8 || idx % 2 == 0 || isSelected || idx == dataPoints.size - 1
                            if (shouldShowLabel) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    stat.displayLabel,
                                    point.x,
                                    size.height - 4.dp.toPx(),
                                    xLabelPaint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendPill(text: String, color: Color) {
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
