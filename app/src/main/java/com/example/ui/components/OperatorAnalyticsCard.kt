package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.util.CalculationUtils
import com.example.util.OperatorMetricTab
import com.example.util.OperatorStats

private val OPERATOR_PALETTE = listOf(
    Color(0xFF38BDF8),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF8B5CF6),
    Color(0xFFEC4899),
    Color(0xFF0EA5E9),
    Color(0xFF14B8A6),
    Color(0xFF64748B)
)

@Composable
fun OperatorAnalyticsCard(
    operatorStatsList: List<OperatorStats>,
    selectedTab: OperatorMetricTab,
    onTabSelect: (OperatorMetricTab) -> Unit,
    currencyUnit: String,
    onOperatorClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    var isExpanded by remember { mutableStateOf(false) }

    if (operatorStatsList.isEmpty()) return

    val sortedList = remember(operatorStatsList, selectedTab) {
        when (selectedTab) {
            OperatorMetricTab.ENERGY -> operatorStatsList.sortedByDescending { it.totalChargedKwh }
            OperatorMetricTab.SESSIONS -> operatorStatsList.sortedByDescending { it.sessionCount }
            OperatorMetricTab.COST -> operatorStatsList.sortedByDescending { it.totalCost }
        }
    }
    val displayList = if (isExpanded || sortedList.size <= 4) sortedList else sortedList.take(4)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "充電營運商佔比",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "點擊品牌可直接篩選明細紀錄",
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = "${operatorStatsList.size} 家",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pill Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHighest)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OperatorMetricTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) colorScheme.surfaceContainerLow else Color.Transparent)
                            .clickable { onTabSelect(tab) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Multi-segment capsule bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHighest),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                sortedList.forEachIndexed { index, op ->
                    val pct = when (selectedTab) {
                        OperatorMetricTab.ENERGY -> op.kwhPercentage
                        OperatorMetricTab.SESSIONS -> op.countPercentage
                        OperatorMetricTab.COST -> op.costPercentage
                    }
                    if (pct > 0.8) {
                        Box(
                            modifier = Modifier
                                .weight(pct.toFloat())
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(OPERATOR_PALETTE[index % OPERATOR_PALETTE.size])
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayList.forEachIndexed { index, op ->
                    val color = OPERATOR_PALETTE[index % OPERATOR_PALETTE.size]
                    val pct = when (selectedTab) {
                        OperatorMetricTab.ENERGY -> op.kwhPercentage
                        OperatorMetricTab.SESSIONS -> op.countPercentage
                        OperatorMetricTab.COST -> op.costPercentage
                    }
                    val metricSummary = when (selectedTab) {
                        OperatorMetricTab.ENERGY -> "${CalculationUtils.formatNumber(op.totalChargedKwh, 1)} kWh"
                        OperatorMetricTab.SESSIONS -> "${op.sessionCount} 次 (DC ${op.dcCount} / AC ${op.acCount})"
                        OperatorMetricTab.COST -> "$currencyUnit ${CalculationUtils.formatCurrency(op.totalCost)}"
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, extendedColors.glassBorder),
                        onClick = { onOperatorClick(op.operatorName) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = op.operatorName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$metricSummary · 均 ${CalculationUtils.formatNumber(op.avgCostPerKwh, 1)}/度",
                                            fontSize = 12.sp,
                                            color = colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${CalculationUtils.formatNumber(pct, 1)}%",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = color,
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularFontFeature)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "篩選",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Inline proportional share bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceContainerHighest)
                            ) {
                                val fraction = (pct / 100.0).toFloat().coerceIn(0.02f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(color)
                                )
                            }
                        }
                    }
                }
            }

            if (sortedList.size > 4) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) "收起列表" else "展開其餘 ${sortedList.size - 4} 家營運商",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
