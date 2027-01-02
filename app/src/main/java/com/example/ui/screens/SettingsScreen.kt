package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.ThemeMode
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.viewmodel.EVViewModel
import com.example.util.CalculationUtils

private enum class ActiveSettingsSheet {
    VEHICLE,
    APPEARANCE,
    GEMINI,
    CLOUDFLARE,
    OPERATORS,
    BACKUP,
    UPDATE
}

@Composable
fun SettingsScreen(
    viewModel: EVViewModel,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    val vehicleSettings by viewModel.vehicleSettings.collectAsState()
    val themeConfig by viewModel.themeConfig.collectAsState()
    val customApiKey by viewModel.customGeminiApiKey.collectAsState()
    val customOperators by viewModel.customOperators.collectAsState()
    val cloudflareWorkerUrl by viewModel.cloudflareWorkerUrl.collectAsState()
    val cloudflareLastSyncTime by viewModel.cloudflareLastSyncTime.collectAsState()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsState()
    val records by viewModel.records.collectAsState()

    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = "設定",
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = "點擊項目開啟編輯面板",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }

        // Vehicle Summary Hero Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colorScheme.surfaceContainerLow,
            contentColor = colorScheme.onSurface,
            border = BorderStroke(1.dp, extendedColors.glassBorder),
            shadowElevation = if (extendedColors.isDark) 0.dp else 1.dp,
            onClick = { activeSheet = ActiveSettingsSheet.VEHICLE },
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    extendedColors.heroGlowStart,
                                    extendedColors.heroGlowEnd,
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.90f, size.height * 0.25f),
                                radius = size.width * 0.65f
                            )
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(extendedColors.acColor, extendedColors.dcColor)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = "Vehicle",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = vehicleSettings.vehicleName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "${CalculationUtils.formatNumber(vehicleSettings.usableBatteryKwh, 1)} kWh · ${CalculationUtils.formatCurrency(vehicleSettings.officialRangeKm)} km (${vehicleSettings.ratingStandard})",
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "編輯車輛",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Group 1: Appearance
        SettingsSection(title = "外觀與個人化") {
            val modeLabel = when (themeConfig.themeMode) {
                ThemeMode.LIGHT -> "日間明亮"
                ThemeMode.DARK -> "深色夜間"
                ThemeMode.SYSTEM -> "跟隨系統"
            }
            val nextMode = when (themeConfig.themeMode) {
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.SYSTEM
            }
            SegmentedSettingsRow(
                icon = if (themeConfig.themeMode == ThemeMode.DARK) Icons.Default.DarkMode else Icons.Default.LightMode,
                title = "顯示模式",
                subtitle = "$modeLabel（點擊快速切換）",
                shape = segmentedShape(index = 0, count = 2),
                onClick = { viewModel.saveThemeConfig(themeConfig.copy(themeMode = nextMode)) },
                trailing = {
                    Surface(shape = CircleShape, color = colorScheme.secondaryContainer) {
                        Text(
                            text = modeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            )

            val usingDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && themeConfig.useDynamicColor
            val paletteLabel = if (usingDynamic) "Dynamic Color（隨桌布）" else themeConfig.accentTheme.displayName.substringBefore(" (")
            SegmentedSettingsRow(
                icon = Icons.Default.ColorLens,
                title = "色彩與主題風格",
                subtitle = paletteLabel,
                shape = segmentedShape(index = 1, count = 2),
                onClick = { activeSheet = ActiveSettingsSheet.APPEARANCE },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (usingDynamic) colorScheme.primary else Color(themeConfig.accentTheme.primaryHex))
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        }

        // Group 2: Smart AI & Cloud
        SettingsSection(title = "智慧辨識與雲端") {
            val hasApiKey = customApiKey.isNotBlank()
            SegmentedSettingsRow(
                icon = Icons.Default.AutoAwesome,
                title = "Gemini AI 金鑰",
                subtitle = "支援高畫質拍照與日期自動辨識",
                shape = segmentedShape(index = 0, count = 3),
                onClick = { activeSheet = ActiveSettingsSheet.GEMINI },
                trailing = {
                    StatusPill(
                        text = if (hasApiKey) "已設定" else "未設定",
                        isPositive = hasApiKey
                    )
                }
            )

            val syncBadge = when {
                isCloudSyncing -> "同步中"
                cloudflareWorkerUrl.isBlank() -> "未設定"
                cloudflareLastSyncTime > 0L -> "已同步"
                else -> "待同步"
            }
            SegmentedSettingsRow(
                icon = Icons.Default.CloudSync,
                title = "Cloudflare D1 同步",
                subtitle = cloudflareWorkerUrl.removePrefix("https://").ifBlank { "尚未設定端點網址" },
                shape = segmentedShape(index = 1, count = 3),
                onClick = { activeSheet = ActiveSettingsSheet.CLOUDFLARE },
                trailing = {
                    StatusPill(
                        text = syncBadge,
                        isPositive = cloudflareWorkerUrl.isNotBlank() && cloudflareLastSyncTime > 0L
                    )
                }
            )

            SegmentedSettingsRow(
                icon = Icons.Default.Bolt,
                title = "充電營運商清單",
                subtitle = "自訂記帳時的常用品牌快捷鍵",
                shape = segmentedShape(index = 2, count = 3),
                onClick = { activeSheet = ActiveSettingsSheet.OPERATORS },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${customOperators.size} 家",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        }

        // Group 3: Data & Updates
        SettingsSection(title = "資料與版本") {
            SegmentedSettingsRow(
                icon = Icons.Default.Storage,
                title = "資料備份與還原",
                subtitle = "JSON / CSV 匯出還原 · 共 ${records.size} 筆",
                shape = segmentedShape(index = 0, count = 2),
                onClick = { activeSheet = ActiveSettingsSheet.BACKUP },
                trailing = {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            SegmentedSettingsRow(
                icon = Icons.Default.SystemUpdate,
                title = "版本與 OTA 更新",
                subtitle = "電記 v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                shape = segmentedShape(index = 1, count = 2),
                onClick = { activeSheet = ActiveSettingsSheet.UPDATE },
                trailing = {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }

        // Clearance for Floating Pill Nav Bar
        Spacer(modifier = Modifier.height(108.dp))
    }

    // Active Settings Modal Bottom Sheet
    when (activeSheet) {
        ActiveSettingsSheet.VEHICLE -> VehicleSettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.APPEARANCE -> AppearanceSettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.GEMINI -> GeminiKeySettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.CLOUDFLARE -> CloudflareSyncSettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.OPERATORS -> OperatorsSettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.BACKUP -> BackupExportSettingsSheet(viewModel) { activeSheet = null }
        ActiveSettingsSheet.UPDATE -> AppUpdateSettingsSheet(viewModel) { activeSheet = null }
        null -> Unit
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp)
        )
        content()
    }
}

private fun segmentedShape(index: Int, count: Int): Shape {
    val outer = 24.dp
    val inner = 6.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
        index == count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
        else -> RoundedCornerShape(inner)
    }
}

@Composable
private fun SegmentedSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: Shape,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    Surface(
        shape = shape,
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, extendedColors.glassBorder),
        onClick = onClick,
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
                modifier = Modifier.weight(1f).padding(end = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            trailing()
        }
    }
}

@Composable
private fun StatusPill(text: String, isPositive: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (isPositive) colorScheme.secondaryContainer else colorScheme.surfaceContainerHighest
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isPositive) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
