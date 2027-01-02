package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VehicleSettings
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.ui.theme.TabularHeroNumber
import com.example.util.CalculationUtils
import com.example.util.OverallMetrics
import com.example.util.PeriodStats
import kotlin.math.roundToInt

@Composable
fun VehicleHeroCard(
    vehicleSettings: VehicleSettings,
    metrics: OverallMetrics,
    latestSocPercent: Int? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    val rawProgress = (metrics.rangeAchievementRate / 100.0).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "rangeGaugeProgress"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainerLow,
        contentColor = colorScheme.onSurface,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        shadowElevation = if (extendedColors.isDark) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("vehicle_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val glowRadius = size.width * 0.72f
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                extendedColors.heroGlowStart,
                                extendedColors.heroGlowEnd,
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = glowRadius
                        )
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Vehicle pill + estimated full range readout
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extendedColors.heroSubCardBg,
                        contentColor = colorScheme.onSurface,
                        border = BorderStroke(1.dp, extendedColors.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = "Vehicle",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${CalculationUtils.formatNumber(vehicleSettings.usableBatteryKwh, 1)} kWh",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "實測滿電預估續航",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = CalculationUtils.formatCurrency(metrics.estimatedFullRangeKm),
                            style = TabularHeroNumber,
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = vehicleSettings.distanceUnit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    Text(
                        text = "標定 ${CalculationUtils.formatCurrency(vehicleSettings.officialRangeKm)} ${vehicleSettings.distanceUnit} (${vehicleSettings.ratingStandard})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right: Dual-Tone Gradient Semi-circular Achievement Gauge + Latest SoC Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(width = 126.dp, height = 74.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val trackColor = colorScheme.onSurface.copy(alpha = if (extendedColors.isDark) 0.12f else 0.09f)
                        val gaugeStart = extendedColors.acColor
                        val gaugeEnd = extendedColors.dcColor
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val strokePx = 12.dp.toPx()
                            val arcDiameter = size.width - strokePx
                            val topLeft = Offset(strokePx / 2f, strokePx / 2f + 2.dp.toPx())
                            val arcSize = Size(arcDiameter, arcDiameter)

                            drawArc(
                                color = trackColor,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            if (animatedProgress > 0f) {
                                drawArc(
                                    brush = Brush.linearGradient(
                                        colors = listOf(gaugeStart, gaugeEnd),
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, 0f)
                                    ),
                                    startAngle = 180f,
                                    sweepAngle = 180f * animatedProgress,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text(
                                text = "${CalculationUtils.formatNumber(metrics.rangeAchievementRate, 0)}%",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = colorScheme.onSurface,
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularFontFeature)
                            )
                            Text(
                                text = "達成率",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (latestSocPercent != null) {
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.primary.copy(alpha = if (extendedColors.isDark) 0.20f else 0.14f),
                            contentColor = colorScheme.primary,
                            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "最新電量 $latestSocPercent%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    subValue: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularFontFeature)
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            if (subValue != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subValue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
fun PeriodDepthAnalysisCard(
    periodStats: PeriodStats,
    currencyUnit: String = "TWD",
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current

    val diff = periodStats.efficiencyDiffPercent
    val badgeText = when {
        diff < -5.0 -> "能耗偏高 ${CalculationUtils.formatNumber(diff, 1)}%"
        diff > 5.0 -> "節能優秀 +${CalculationUtils.formatNumber(diff, 1)}%"
        else -> "接近均值 ${if (diff >= 0) "+" else ""}${CalculationUtils.formatNumber(diff, 1)}%"
    }
    val badgeColor = when {
        diff < -5.0 -> colorScheme.error
        diff > 5.0 -> extendedColors.acColor
        else -> colorScheme.primary
    }

    val dcPercent = if (periodStats.chargeCount > 0) {
        ((periodStats.dcCount.toDouble() / periodStats.chargeCount) * 100).roundToInt().coerceIn(0, 100)
    } else 0
    val acPercent = 100 - dcPercent

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("period_depth_analysis_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${periodStats.periodKey} 深度解析",
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )

                Surface(
                    shape = CircleShape,
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Expressive DC vs AC proportion capsule bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "DC 快充 ${periodStats.dcCount} 次 ($dcPercent%)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extendedColors.dcColor
                )
                Text(
                    text = "AC 慢充 ${periodStats.acCount} 次 ($acPercent%)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extendedColors.acColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHighest),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (dcPercent > 0) {
                    Box(
                        modifier = Modifier
                            .weight(dcPercent.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(extendedColors.dcColor)
                    )
                }
                if (acPercent > 0) {
                    Box(
                        modifier = Modifier
                            .weight(acPercent.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(extendedColors.acColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Bordered Bento Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DepthSubTile(
                    label = "總行駛里程",
                    value = "+${CalculationUtils.formatNumber(periodStats.totalDistanceKm, 0)} km",
                    sub = "${CalculationUtils.formatCurrency(periodStats.startOdometer)} → ${CalculationUtils.formatCurrency(periodStats.endOdometer)}",
                    valueColor = colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                DepthSubTile(
                    label = "實測電耗",
                    value = "${CalculationUtils.formatNumber(periodStats.efficiencyKmPerKwh, 2)} km/kWh",
                    sub = "${CalculationUtils.formatNumber(periodStats.consumptionKwhPer100Km, 1)} kWh/100km",
                    valueColor = extendedColors.acColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DepthSubTile(
                    label = "總用電度數",
                    value = "${CalculationUtils.formatNumber(periodStats.totalChargedKwh, 1)} kWh",
                    sub = "DC ${CalculationUtils.formatCurrency(periodStats.dcChargedKwh)} / AC ${CalculationUtils.formatCurrency(periodStats.acChargedKwh)}",
                    valueColor = colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                DepthSubTile(
                    label = "總充電支出",
                    value = "$currencyUnit ${CalculationUtils.formatCurrency(periodStats.totalCost)}",
                    sub = "${CalculationUtils.formatNumber(periodStats.costPerKwh, 2)} /度 · ${CalculationUtils.formatNumber(periodStats.costPerKm, 2)} /km",
                    valueColor = extendedColors.costOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DepthSubTile(
    label: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFontFeature)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}
