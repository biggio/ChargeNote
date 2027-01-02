package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChargingRecord
import com.example.ui.components.BatterySocBar
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.ui.viewmodel.EVViewModel
import com.example.util.CalculationUtils
import com.example.util.MapUtils
import com.example.util.RecordIntervalStats

@Composable
fun HistoryScreen(
    viewModel: EVViewModel,
    onEditRecord: (ChargingRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    val records by viewModel.records.collectAsState()
    val vehicleSettings by viewModel.vehicleSettings.collectAsState()
    val recordIntervalMap by viewModel.recordIntervalMap.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val historyFilter by viewModel.historyFilter.collectAsState()
    val operatorFilter by viewModel.operatorFilter.collectAsState()

    val filteredRecords = remember(records, searchQuery, historyFilter, operatorFilter) {
        records.filter { r ->
            val matchQuery = searchQuery.isBlank() ||
                r.operator.contains(searchQuery, ignoreCase = true) ||
                r.locationName.contains(searchQuery, ignoreCase = true) ||
                r.notes.contains(searchQuery, ignoreCase = true) ||
                r.odometerKm.toString().contains(searchQuery)

            val matchFilter = when (historyFilter) {
                "DC" -> r.chargeType.equals("DC", ignoreCase = true)
                "AC" -> !r.chargeType.equals("DC", ignoreCase = true)
                "HOME" -> r.operator.contains("家", ignoreCase = true) || r.operator.contains("自", ignoreCase = true)
                else -> true
            }

            val matchOperator = operatorFilter == null || r.operator.equals(operatorFilter, ignoreCase = true)
            matchQuery && matchFilter && matchOperator
        }
    }

    val groupedByMonth = remember(filteredRecords) {
        val map = LinkedHashMap<String, MutableList<ChargingRecord>>()
        for (r in filteredRecords) {
            val key = CalculationUtils.formatDate(r.timestamp, "yyyy 年 MM 月")
            map.getOrPut(key) { mutableListOf() }.add(r)
        }
        map
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Top Header
        Column(modifier = Modifier.padding(top = 14.dp, bottom = 12.dp)) {
            Text(
                text = "充電明細",
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = "共 ${filteredRecords.size} 筆紀錄 · 總支出 ${vehicleSettings.currencyUnit} ${CalculationUtils.formatCurrency(filteredRecords.sumOf { it.cost })}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature),
                color = colorScheme.onSurfaceVariant
            )
        }

        // Expressive Pill Search Bar
        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, extendedColors.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("history_search_field")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜尋",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "搜尋站點、營運商、備註或里程...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colorScheme.onSurface),
                        cursorBrush = SolidColor(colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.setSearchQuery("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "清除",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips Row + Dismissible Operator Filter Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (operatorFilter != null) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    onClick = { viewModel.setOperatorFilter(null) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = operatorFilter!!,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "清除營運商篩選",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            listOf(
                "ALL" to "全部",
                "DC" to "DC 快充",
                "AC" to "AC 慢充",
                "HOME" to "家充"
            ).forEach { (key, label) ->
                val isSelected = historyFilter == key && operatorFilter == null
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) colorScheme.primary.copy(alpha = if (extendedColors.isDark) 0.20f else 0.14f) else colorScheme.surfaceContainerLow,
                    contentColor = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) colorScheme.primary.copy(alpha = 0.45f) else extendedColors.glassBorder
                    ),
                    onClick = { viewModel.setHistoryFilter(key) }
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Month-Grouped List
        if (filteredRecords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, extendedColors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "查無符合條件的紀錄",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "點擊右下角「+」新增紀錄，或調整篩選條件",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groupedByMonth.forEach { (monthLabel, monthRecords) ->
                    item(key = "header_$monthLabel") {
                        val monthKwh = monthRecords.sumOf { it.energyKwh }
                        val monthCost = monthRecords.sumOf { it.cost }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = monthLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "${monthRecords.size} 筆 · ${CalculationUtils.formatNumber(monthKwh, 1)} kWh · ${vehicleSettings.currencyUnit} ${CalculationUtils.formatCurrency(monthCost)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                    }

                    items(monthRecords, key = { it.id }) { record ->
                        HistoryRecordCard(
                            record = record,
                            intervalStats = recordIntervalMap[record.id],
                            currencyUnit = vehicleSettings.currencyUnit,
                            distanceUnit = vehicleSettings.distanceUnit,
                            onClick = { onEditRecord(record) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRecordCard(
    record: ChargingRecord,
    intervalStats: RecordIntervalStats?,
    currencyUnit: String,
    distanceUnit: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    val isDc = record.chargeType.equals("DC", ignoreCase = true)
    val typeColor = if (isDc) extendedColors.dcColor else extendedColors.acColor

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("record_card_${record.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = typeColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, typeColor.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = if (isDc) "DC" else "AC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = typeColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = record.operator,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = CalculationUtils.formatDate(record.timestamp, "MM/dd HH:mm"),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                )
            }

            // Compact SoC Progress Bar
            BatterySocBar(socPercent = record.socPercent, label = "SoC")

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${CalculationUtils.formatNumber(record.odometerKm, 1)} $distanceUnit",
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                        )
                        if (intervalStats != null && intervalStats.deltaKm > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(+${CalculationUtils.formatNumber(intervalStats.deltaKm, 0)})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${CalculationUtils.formatNumber(record.energyKwh, 2)} kWh",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                        )
                        if (record.skipEfficiencyCalc) {
                            Text(
                                text = " · 略過電耗",
                                fontSize = 11.sp,
                                color = extendedColors.costOrange
                            )
                        } else if (intervalStats != null && intervalStats.efficiencyKmPerKwh > 0) {
                            Text(
                                text = " · ${CalculationUtils.formatNumber(intervalStats.efficiencyKmPerKwh, 2)} km/kWh",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (record.cost == 0.0) "免費" else "$currencyUnit ${CalculationUtils.formatCurrency(record.cost)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFontFeature)
                    )
                    if (record.energyKwh > 0 && record.cost > 0) {
                        Text(
                            text = "${CalculationUtils.formatNumber(record.cost / record.energyKwh, 2)} 元/度",
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularFontFeature)
                        )
                    }
                }
            }

            // Location & notes pills
            val hasGps = record.latitude != null && record.longitude != null && record.latitude != 0.0 && record.longitude != 0.0
            if (record.locationName.isNotBlank() || hasGps || record.notes.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (record.locationName.isNotBlank() || hasGps) {
                        val locText = record.locationName.ifBlank {
                            "${CalculationUtils.formatNumber(record.latitude!!, 4)}, ${CalculationUtils.formatNumber(record.longitude!!, 4)}"
                        }
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surfaceContainer,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    MapUtils.openInGoogleMaps(
                                        context = context,
                                        latitude = record.latitude,
                                        longitude = record.longitude,
                                        locationName = record.locationName
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "開啟地圖",
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = locText,
                                    fontSize = 11.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (record.notes.isNotBlank()) {
                        Text(
                            text = record.notes,
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
