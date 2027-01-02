package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EfficiencyTrendChart
import com.example.ui.components.OperatorAnalyticsCard
import com.example.ui.components.PeriodDepthAnalysisCard
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.ui.viewmodel.EVViewModel
import com.example.util.CalculationUtils

@Composable
fun AnalyticsScreen(
    viewModel: EVViewModel,
    onOperatorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current

    val vehicleSettings by viewModel.vehicleSettings.collectAsState()
    val overallMetrics by viewModel.overallMetrics.collectAsState()
    val periodGrouping by viewModel.periodGrouping.collectAsState()
    val chartMetric by viewModel.chartMetric.collectAsState()
    val periodStatsList by viewModel.periodStatsList.collectAsState()
    val selectedPeriodKey by viewModel.selectedPeriodKey.collectAsState()
    val selectedPeriodStats by viewModel.selectedPeriodStats.collectAsState()
    val operatorStatsList by viewModel.operatorStatsList.collectAsState()
    val operatorMetricTab by viewModel.operatorMetricTab.collectAsState()

    var isTableExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = "能耗分析",
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = "點擊折線節點切換期別 · 點擊營運商可跳轉篩選",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }

        // 1. Trend Chart
        EfficiencyTrendChart(
            periodStatsList = periodStatsList,
            overallMetrics = overallMetrics,
            vehicleSettings = vehicleSettings,
            periodGrouping = periodGrouping,
            chartMetric = chartMetric,
            selectedPeriodKey = selectedPeriodKey,
            onGroupingChange = { viewModel.setPeriodGrouping(it) },
            onMetricChange = { viewModel.setChartMetric(it) },
            onPeriodSelect = { viewModel.selectPeriod(it) }
        )

        // 2. Period Depth Analysis Card
        selectedPeriodStats?.let { stats ->
            PeriodDepthAnalysisCard(
                periodStats = stats,
                currencyUnit = vehicleSettings.currencyUnit
            )
        }

        // 3. Operator Distribution Card (with click-to-filter navigation)
        if (operatorStatsList.isNotEmpty()) {
            OperatorAnalyticsCard(
                operatorStatsList = operatorStatsList,
                selectedTab = operatorMetricTab,
                onTabSelect = { viewModel.setOperatorMetricTab(it) },
                currencyUnit = vehicleSettings.currencyUnit,
                onOperatorClick = onOperatorSelected
            )
        }

        // 4. Collapsible Period Data Table
        if (periodStatsList.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, extendedColors.glassBorder),
                shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
                onClick = { isTableExpanded = !isTableExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "各期${periodGrouping.label}數據表 (${periodStatsList.size} 期)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Icon(
                            imageVector = if (isTableExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle Table",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(
                        visible = isTableExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("期別", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.3f))
                                Text("里程", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("充入", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("電耗", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.1f))
                                Text("支出", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))

                            periodStatsList.forEach { p ->
                                val isSelected = p.periodKey == selectedPeriodKey
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectPeriod(p.periodKey) }
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        p.periodKey,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                                        modifier = Modifier.weight(1.3f),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                    Text(
                                        CalculationUtils.formatCurrency(p.totalDistanceKm),
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                    Text(
                                        "${CalculationUtils.formatNumber(p.totalChargedKwh, 0)}k",
                                        fontSize = 12.sp,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                    Text(
                                        CalculationUtils.formatNumber(p.efficiencyKmPerKwh, 2),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary,
                                        modifier = Modifier.weight(1.1f),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                    Text(
                                        CalculationUtils.formatCurrency(p.totalCost),
                                        fontSize = 12.sp,
                                        color = extendedColors.costOrange,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                }
                                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.35f))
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
