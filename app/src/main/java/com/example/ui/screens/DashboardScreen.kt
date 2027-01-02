package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Power
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChargingRecord
import com.example.ui.components.VehicleHeroCard
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.ui.viewmodel.EVViewModel
import com.example.util.CalculationUtils
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: EVViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onOpenAddSheet: () -> Unit,
    onEditRecord: (ChargingRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current

    val records by viewModel.records.collectAsState()
    val vehicleSettings by viewModel.vehicleSettings.collectAsState()
    val overallMetrics by viewModel.overallMetrics.collectAsState()
    val latestMonth by viewModel.latestMonthSummary.collectAsState()
    val periodStatsList by viewModel.periodStatsList.collectAsState()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsState()
    val cloudflareWorkerUrl by viewModel.cloudflareWorkerUrl.collectAsState()
    val cloudflareLastSyncTime by viewModel.cloudflareLastSyncTime.collectAsState()

    val latestRecord = records.firstOrNull()
    val latestThree = records.take(3)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Compact Header + Clickable D1 Sync Status Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "電記",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "${vehicleSettings.vehicleName} · ${overallMetrics.totalRecordsCount} 筆紀錄",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val hasUrl = cloudflareWorkerUrl.isNotBlank()
            val syncLabel = when {
                isCloudSyncing -> "同步中"
                !hasUrl -> "未連線"
                cloudflareLastSyncTime > 0L -> "D1 已同步"
                else -> "待同步"
            }

            Surface(
                shape = CircleShape,
                color = colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (hasUrl && cloudflareLastSyncTime > 0L) extendedColors.acColor.copy(alpha = 0.45f)
                    else extendedColors.glassBorder
                ),
                contentColor = if (hasUrl) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                onClick = {
                    if (!isCloudSyncing && hasUrl) {
                        scope.launch {
                            val (_, msg) = viewModel.performCloudSync()
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    } else if (!hasUrl) {
                        Toast.makeText(context, "請至設定頁配置 Cloudflare D1 網址", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCloudSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp,
                            color = extendedColors.acColor
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        hasUrl && cloudflareLastSyncTime > 0L -> extendedColors.acColor
                                        hasUrl -> extendedColors.costOrange
                                        else -> colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    }
                                )
                        )
                        Icon(
                            imageVector = if (hasUrl) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = "Sync Status",
                            tint = if (hasUrl && cloudflareLastSyncTime > 0L) extendedColors.acColor else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = syncLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. M3 Expressive Vehicle Range Hero Card with Semi-Arc Gauge
        VehicleHeroCard(
            vehicleSettings = vehicleSettings,
            metrics = overallMetrics,
            latestSocPercent = latestRecord?.socPercent
        )

        // 3. Asymmetric Bento KPI Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Tall Highlight: Latest Month Spend
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, extendedColors.glassBorder),
                shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
                onClick = onNavigateToAnalytics,
                modifier = Modifier
                    .weight(1f)
                    .height(172.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${latestMonth.periodLabel}支出",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(extendedColors.costOrange.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = "Cost",
                                tint = extendedColors.costOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = vehicleSettings.currencyUnit,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CalculationUtils.formatCurrency(latestMonth.totalCost),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = TabularFontFeature),
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "平均 ${CalculationUtils.formatNumber(overallMetrics.avgCostPerKwh, 2)} 元/度",
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                        )
                        Text(
                            text = "每公里 ${CalculationUtils.formatNumber(overallMetrics.avgCostPerKm, 2)} 元",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = extendedColors.acColor,
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                        )
                    }
                }
            }

            // Right Stacked 2 Cards
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, extendedColors.glassBorder),
                    shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
                    onClick = onNavigateToAnalytics,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "校正均電耗",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = CalculationUtils.formatNumber(overallMetrics.avgEfficiencyKmPerKwh, 2),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularFontFeature)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "km/kWh",
                                    fontSize = 10.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }

                        // Compact Sparkline
                        val sparkValues = periodStatsList.takeLast(6).map { it.efficiencyKmPerKwh }.filter { it > 0.0 }
                        val sparkColor = extendedColors.sparklineColor
                        Canvas(
                            modifier = Modifier
                                .size(width = 40.dp, height = 28.dp)
                        ) {
                            val pts = if (sparkValues.size >= 2) sparkValues else listOf(5.2, 5.5, 5.4, 5.9, 6.2)
                            val minV = pts.minOrNull() ?: 0.0
                            val maxV = pts.maxOrNull() ?: 1.0
                            val range = (maxV - minV).coerceAtLeast(0.1)
                            val step = size.width / (pts.size - 1).coerceAtLeast(1)
                            val offsets = pts.mapIndexed { idx, v ->
                                val x = idx * step
                                val y = size.height - (((v - minV) / range).toFloat() * (size.height - 6f)) - 3f
                                Offset(x, y)
                            }
                            val path = Path().apply {
                                moveTo(offsets.first().x, offsets.first().y)
                                for (i in 1 until offsets.size) {
                                    lineTo(offsets[i].x, offsets[i].y)
                                }
                            }
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(offsets.last().x, size.height)
                                lineTo(offsets.first().x, size.height)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(sparkColor.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = path,
                                color = sparkColor,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, extendedColors.glassBorder),
                    shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
                    onClick = onNavigateToAnalytics,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "累計總里程",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = CalculationUtils.formatCurrency(overallMetrics.totalDistanceKm),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = colorScheme.onSurface,
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularFontFeature)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = vehicleSettings.distanceUnit,
                                fontSize = 11.sp,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. AI Quick Scan Expressive Banner (Gradient Hairline Border)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surfaceContainer,
            contentColor = colorScheme.onSurface,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        extendedColors.acColor.copy(alpha = 0.55f),
                        extendedColors.dcColor.copy(alpha = 0.55f)
                    )
                )
            ),
            onClick = onOpenAddSheet,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(extendedColors.acColor, extendedColors.dcColor)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Scan",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI 拍照／截圖快速記帳",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "自動辨識度數、金額、日期與站點",
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ) {
                    Text(
                        text = "掃描",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 5. Latest 3 Charging Records
        if (latestThree.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "最近充電紀錄",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onNavigateToHistory() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "查看全部",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "All",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                latestThree.forEach { rec ->
                    val isDc = rec.chargeType.equals("DC", ignoreCase = true)
                    val typeColor = if (isDc) extendedColors.dcColor else extendedColors.acColor
                    val socText = if (rec.startSocPercent != null) {
                        "${rec.startSocPercent}%→${rec.socPercent}%"
                    } else {
                        "電量 ${rec.socPercent}%"
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, extendedColors.glassBorder),
                        shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
                        onClick = { onEditRecord(rec) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(typeColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDc) Icons.Default.Bolt else Icons.Default.Power,
                                        contentDescription = rec.chargeType,
                                        tint = typeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = rec.operator,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = typeColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = rec.chargeType,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = typeColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${CalculationUtils.formatDate(rec.timestamp, "MM/dd")} · ${CalculationUtils.formatNumber(rec.energyKwh, 1)} kWh · $socText",
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (rec.cost == 0.0) "免費" else "${vehicleSettings.currencyUnit} ${CalculationUtils.formatCurrency(rec.cost)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularFontFeature)
                                )
                                Text(
                                    text = "${CalculationUtils.formatCurrency(rec.odometerKm)} ${vehicleSettings.distanceUnit}",
                                    fontSize = 11.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFontFeature)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clearance for Floating Pill Nav Bar
        Spacer(modifier = Modifier.height(108.dp))
    }
}
