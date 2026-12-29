package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.data.model.AccentTheme
import com.example.data.model.ThemeMode
import com.example.data.model.VehicleSettings
import com.example.ui.viewmodel.AppUpdateUiState
import com.example.ui.viewmodel.EVViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsModalSheet(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

@Composable
fun VehicleSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val vehicleSettings by viewModel.vehicleSettings.collectAsState()

    var vehicleName by remember(vehicleSettings) { mutableStateOf(vehicleSettings.vehicleName) }
    var usableBatteryText by remember(vehicleSettings) { mutableStateOf(vehicleSettings.usableBatteryKwh.toString()) }
    var officialRangeText by remember(vehicleSettings) { mutableStateOf(vehicleSettings.officialRangeKm.toString()) }
    var ratingStandard by remember(vehicleSettings) { mutableStateOf(vehicleSettings.ratingStandard) }

    SettingsModalSheet(
        title = "車輛規格設定",
        subtitle = "用於實測滿電預估續航與 SoC 電耗校正",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = vehicleName,
            onValueChange = { vehicleName = it },
            label = { Text("車輛名稱 / 車型") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vehicle_name_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = usableBatteryText,
                onValueChange = { usableBatteryText = it },
                label = { Text("可用電池 (kWh)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("usable_battery_input")
            )
            OutlinedTextField(
                value = officialRangeText,
                onValueChange = { officialRangeText = it },
                label = { Text("標定續航 (km)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("official_range_input")
            )
        }

        Text(
            text = "標定續航標準",
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerHighest)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("NEDC", "WLTP", "EPA", "CLTC").forEach { std ->
                val isSelected = ratingStandard == std
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (isSelected) colorScheme.primary else Color.Transparent)
                        .clickable { ratingStandard = std }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = std,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val battery = usableBatteryText.toDoubleOrNull()?.takeIf { it > 0 } ?: 57.7
                val range = officialRangeText.toDoubleOrNull()?.takeIf { it > 0 } ?: 300.0
                viewModel.saveVehicleSettings(
                    VehicleSettings(
                        vehicleName = vehicleName.trim().ifBlank { vehicleSettings.vehicleName },
                        usableBatteryKwh = battery,
                        officialRangeKm = range,
                        ratingStandard = ratingStandard,
                        distanceUnit = vehicleSettings.distanceUnit,
                        currencyUnit = vehicleSettings.currencyUnit
                    )
                )
                Toast.makeText(context, "車輛規格已儲存", Toast.LENGTH_SHORT).show()
                onDismiss()
            },
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_vehicle_settings_button")
        ) {
            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("儲存車輛規格", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppearanceSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val themeConfig by viewModel.themeConfig.collectAsState()
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    SettingsModalSheet(
        title = "外觀與 Dynamic Color",
        subtitle = "自訂顯示模式與 Material 3 主題配色",
        onDismiss = onDismiss
    ) {
        Text(
            text = "顯示模式",
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerHighest)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                ThemeMode.LIGHT to "日間明亮",
                ThemeMode.DARK to "深色夜間",
                ThemeMode.SYSTEM to "跟隨系統"
            ).forEach { (mode, label) ->
                val isSelected = themeConfig.themeMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (isSelected) colorScheme.primary else Color.Transparent)
                        .clickable { viewModel.saveThemeConfig(themeConfig.copy(themeMode = mode)) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (supportsDynamicColor) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Dynamic Color（動態取色）",
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "自動跟隨 Android 手機桌布配色",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = themeConfig.useDynamicColor,
                        onCheckedChange = { enabled ->
                            viewModel.saveThemeConfig(themeConfig.copy(useDynamicColor = enabled))
                        }
                    )
                }
            }
        }

        Text(
            text = if (supportsDynamicColor && themeConfig.useDynamicColor) {
                "內建主題色（關閉 Dynamic Color 後套用）"
            } else {
                "內建主題色"
            },
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentTheme.entries.forEach { accent ->
                val isSelected = (!supportsDynamicColor || !themeConfig.useDynamicColor) && themeConfig.accentTheme == accent
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                    onClick = {
                        viewModel.saveThemeConfig(
                            themeConfig.copy(accentTheme = accent, useDynamicColor = false)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(accent.primaryHex))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = accent.displayName,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeminiKeySettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val customApiKey by viewModel.customGeminiApiKey.collectAsState()
    var apiKeyInput by remember(customApiKey) { mutableStateOf(customApiKey) }
    var showSecret by remember { mutableStateOf(false) }

    SettingsModalSheet(
        title = "Gemini AI 金鑰設定",
        subtitle = "自備 Google AI Studio 免費金鑰，資料僅直接送往 Google API",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = apiKeyInput,
            onValueChange = { apiKeyInput = it },
            label = { Text("Google Gemini API Key") },
            placeholder = { Text("貼上您的 API Key (AIzaSy...)") },
            singleLine = true,
            visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecret = !showSecret }) {
                    Icon(
                        imageVector = if (showSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSecret) "隱藏金鑰" else "顯示金鑰"
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    viewModel.saveCustomGeminiApiKey(apiKeyInput.trim())
                    Toast.makeText(context, "Gemini API Key 已儲存", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("儲存金鑰", fontWeight = FontWeight.Bold)
            }

            if (customApiKey.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        apiKeyInput = ""
                        viewModel.saveCustomGeminiApiKey("")
                        Toast.makeText(context, "已清除 API Key", Toast.LENGTH_SHORT).show()
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(46.dp)
                ) {
                    Text("清除")
                }
            }
        }

        OutlinedButton(
            onClick = {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "無法開啟瀏覽器", Toast.LENGTH_SHORT).show()
                }
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("前往 Google AI Studio 免費申請", fontSize = 13.sp)
        }
    }
}

@Composable
fun CloudflareSyncSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val cloudflareWorkerUrl by viewModel.cloudflareWorkerUrl.collectAsState()
    val cloudflareSyncSecret by viewModel.cloudflareSyncSecret.collectAsState()
    val cloudflareAutoSync by viewModel.cloudflareAutoSync.collectAsState()
    val cloudflareLastSyncTime by viewModel.cloudflareLastSyncTime.collectAsState()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsState()

    var workerUrlInput by remember(cloudflareWorkerUrl) { mutableStateOf(cloudflareWorkerUrl) }
    var syncSecretInput by remember(cloudflareSyncSecret) { mutableStateOf(cloudflareSyncSecret) }
    var autoSyncChecked by remember(cloudflareAutoSync) { mutableStateOf(cloudflareAutoSync) }
    var showSecret by remember { mutableStateOf(false) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }

    SettingsModalSheet(
        title = "Cloudflare D1 雲端同步",
        subtitle = "離線優先，支援跨裝置增量同步與軟刪除",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = workerUrlInput,
            onValueChange = { workerUrlInput = it },
            label = { Text("Worker 部署網址") },
            placeholder = { Text("https://chargenote.biggio.workers.dev") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = syncSecretInput,
            onValueChange = { syncSecretInput = it },
            label = { Text("同步金鑰 (Bearer Token)") },
            placeholder = { Text("需與 Worker 的 SYNC_SECRET 一致") },
            singleLine = true,
            visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecret = !showSecret }) {
                    Icon(
                        imageVector = if (showSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSecret) "隱藏金鑰" else "顯示金鑰"
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val trimmedUrl = workerUrlInput.trim()
                    val trimmedSecret = syncSecretInput.trim()
                    if (trimmedUrl.isBlank()) {
                        statusMessage = "請先輸入 Worker 網址"
                        statusIsError = true
                        return@OutlinedButton
                    }
                    isTestingConnection = true
                    statusMessage = null
                    scope.launch {
                        val (ok, msg) = viewModel.testCloudflareConnection(trimmedUrl, trimmedSecret)
                        isTestingConnection = false
                        statusIsError = !ok
                        statusMessage = msg
                        if (ok) {
                            viewModel.saveCloudflareConfig(trimmedUrl, trimmedSecret, autoSyncChecked)
                        }
                    }
                },
                enabled = !isTestingConnection && !isCloudSyncing,
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                if (isTestingConnection) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("測試連線", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = {
                    viewModel.saveCloudflareConfig(workerUrlInput.trim(), syncSecretInput.trim(), autoSyncChecked)
                    statusMessage = "設定已儲存"
                    statusIsError = false
                    Toast.makeText(context, "Cloudflare 設定已儲存", Toast.LENGTH_SHORT).show()
                },
                enabled = !isTestingConnection && !isCloudSyncing,
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Text("儲存設定", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (statusMessage != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (statusIsError) colorScheme.errorContainer else colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage!!,
                    color = if (statusIsError) colorScheme.onErrorContainer else colorScheme.onSecondaryContainer,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text("自動背景同步", style = MaterialTheme.typography.titleSmall, color = colorScheme.onSurface)
                Text("新增、編輯或刪除紀錄後自動同步至 D1", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = autoSyncChecked,
                onCheckedChange = {
                    autoSyncChecked = it
                    viewModel.saveCloudflareConfig(workerUrlInput.trim(), syncSecretInput.trim(), it)
                }
            )
        }

        val lastSyncText = if (cloudflareLastSyncTime > 0L) {
            val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
            "上次同步：${sdf.format(Date(cloudflareLastSyncTime))}"
        } else {
            "上次同步：尚未同步"
        }
        Text(lastSyncText, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        val (_, msg) = viewModel.performCloudSync()
                        statusIsError = msg.contains("失敗") || msg.contains("異常") || msg.contains("尚未")
                        statusMessage = msg
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = !isCloudSyncing && workerUrlInput.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                if (isCloudSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("立即同步", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { showRestoreConfirm = true },
                enabled = !isCloudSyncing && workerUrlInput.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("從雲端還原", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text("確定覆蓋本地紀錄並還原？") },
            text = {
                Text("此操作會先清除本地所有紀錄，再以 Cloudflare D1 雲端的有效紀錄完整覆蓋。若有尚未同步的本地紀錄，建議先執行「立即同步」或匯出 JSON 備份。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirm = false
                        scope.launch {
                            val (ok, msg) = viewModel.restoreFromCloudflare()
                            statusIsError = !ok
                            statusMessage = msg
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                ) {
                    Text("確認覆蓋還原", color = colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) { Text("取消") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperatorsSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val customOperators by viewModel.customOperators.collectAsState()
    var newOperatorInput by remember { mutableStateOf("") }

    SettingsModalSheet(
        title = "充電營運商管理",
        subtitle = "自訂記帳時的常用營運商快捷選單",
        onDismiss = onDismiss
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            customOperators.forEach { op ->
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = op, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceContainerHighest)
                                .clickable {
                                    viewModel.removeOperator(op)
                                    Toast.makeText(context, "已移除「$op」", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "移除 $op",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newOperatorInput,
                onValueChange = { newOperatorInput = it },
                placeholder = { Text("新增品牌（例如 台亞充電）") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val trimmed = newOperatorInput.trim()
                    if (trimmed.isNotBlank()) {
                        val added = viewModel.addOperator(trimmed)
                        if (added) {
                            newOperatorInput = ""
                            Toast.makeText(context, "已新增「$trimmed」", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "「$trimmed」已在清單中", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = newOperatorInput.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("新增", fontWeight = FontWeight.Bold)
            }
        }

        TextButton(
            onClick = {
                viewModel.resetOperators()
                Toast.makeText(context, "已還原為預設營運商清單", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("恢復預設清單")
        }
    }
}

@Composable
fun BackupExportSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    var showExportDialog by remember { mutableStateOf(false) }
    var exportContent by remember { mutableStateOf("") }
    var exportTypeTitle by remember { mutableStateOf("") }

    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var replaceExistingData by remember { mutableStateOf(true) }

    var showClearConfirm by remember { mutableStateOf(false) }
    var showDemoConfirm by remember { mutableStateOf(false) }

    val jsonFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                if (content.isNotBlank()) {
                    selectedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "選取的 JSON 檔案"
                    importText = content
                    showImportDialog = true
                }
            } catch (e: Exception) {
                Toast.makeText(context, "讀取檔案失敗：${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exportContent.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                Toast.makeText(context, "JSON 備份檔已儲存", Toast.LENGTH_LONG).show()
                showExportDialog = false
            } catch (e: Exception) {
                Toast.makeText(context, "儲存失敗：${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exportContent.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                Toast.makeText(context, "CSV 報表已儲存", Toast.LENGTH_LONG).show()
                showExportDialog = false
            } catch (e: Exception) {
                Toast.makeText(context, "儲存失敗：${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    SettingsModalSheet(
        title = "資料備份與還原",
        subtitle = "完整掌握個人充電數據，支援 JSON / CSV 匯出與匯入",
        onDismiss = onDismiss
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    exportContent = viewModel.exportJson()
                    exportTypeTitle = "JSON 備份"
                    showExportDialog = true
                },
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(46.dp).testTag("export_json_button")
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("匯出 JSON", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    exportContent = viewModel.exportCsv()
                    exportTypeTitle = "CSV 報表"
                    showExportDialog = true
                },
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(46.dp).testTag("export_csv_button")
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("匯出 CSV", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = { jsonFilePickerLauncher.launch("*/*") },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_json_file_button")
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("從手機選取 JSON 備份檔還原", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = {
                selectedFileName = null
                importText = ""
                showImportDialog = true
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("import_json_button")
        ) {
            Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("手動貼上 JSON 內容還原")
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

        OutlinedButton(
            onClick = { showDemoConfirm = true },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("load_demo_data_button")
        ) {
            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("載入示範紀錄 (Luxgen N7)")
        }

        OutlinedButton(
            onClick = { showClearConfirm = true },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("clear_all_records_button")
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = colorScheme.error, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("清除全部充電紀錄", color = colorScheme.error, fontWeight = FontWeight.SemiBold)
        }
    }

    if (showExportDialog) {
        Dialog(onDismissRequest = { showExportDialog = false }) {
            Surface(shape = RoundedCornerShape(28.dp), color = colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("匯出 $exportTypeTitle", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = exportContent,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            val timeStr = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                            if (exportTypeTitle.contains("JSON")) {
                                saveJsonLauncher.launch("chargenote_backup_$timeStr.json")
                            } else {
                                saveCsvLauncher.launch("chargenote_report_$timeStr.csv")
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("儲存至本機資料夾", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val isJson = exportTypeTitle.contains("JSON")
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = if (isJson) "application/json" else "text/csv"
                                    putExtra(Intent.EXTRA_TEXT, exportContent)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "分享備份檔案"))
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("分享", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("ChargeNote Export", exportContent))
                                Toast.makeText(context, "已複製到剪貼簿", Toast.LENGTH_SHORT).show()
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("複製", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        Dialog(onDismissRequest = { showImportDialog = false }) {
            Surface(shape = RoundedCornerShape(28.dp), color = colorScheme.surfaceContainerLow) {
                Column(
                    modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("還原 JSON 備份", style = MaterialTheme.typography.titleLarge)
                    if (selectedFileName != null) {
                        Text("已選取：$selectedFileName", fontSize = 12.sp, color = colorScheme.primary)
                    }
                    if (importText.isNotBlank()) {
                        val (valid, msg) = viewModel.parseJsonPreview(importText.trim())
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (valid) colorScheme.secondaryContainer else colorScheme.errorContainer
                        ) {
                            Text(
                                text = msg,
                                fontSize = 12.sp,
                                color = if (valid) colorScheme.onSecondaryContainer else colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it; selectedFileName = null },
                        placeholder = { Text("貼上 JSON 備份內容...") },
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { replaceExistingData = !replaceExistingData }
                    ) {
                        Checkbox(checked = replaceExistingData, onCheckedChange = { replaceExistingData = it })
                        Text("覆蓋現有全部紀錄", fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showImportDialog = false }, shape = CircleShape, modifier = Modifier.weight(1f)) {
                            Text("取消")
                        }
                        Button(
                            onClick = {
                                if (importText.isNotBlank()) {
                                    val (ok, msg) = viewModel.importJson(importText.trim(), replaceExisting = replaceExistingData)
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    if (ok) showImportDialog = false
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Text("確認還原", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showDemoConfirm) {
        AlertDialog(
            onDismissRequest = { showDemoConfirm = false },
            title = { Text("載入示範資料？") },
            text = { Text("將會覆蓋現有紀錄並注入 8 筆真實情境示範充電紀錄。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.loadSampleData()
                    showDemoConfirm = false
                    Toast.makeText(context, "已載入示範紀錄", Toast.LENGTH_SHORT).show()
                }) { Text("載入", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showDemoConfirm = false }) { Text("取消") } }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清除全部充電紀錄？") },
            text = { Text("將把所有紀錄標記為刪除並同步至雲端，建議先匯出 JSON 備份。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllRecords()
                    showClearConfirm = false
                    Toast.makeText(context, "已清除全部紀錄", Toast.LENGTH_SHORT).show()
                }) { Text("確認清除", color = colorScheme.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("取消") } }
        )
    }
}

@Composable
fun AppUpdateSettingsSheet(
    viewModel: EVViewModel,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val autoCheckUpdate by viewModel.autoCheckUpdate.collectAsState()
    val lastUpdateCheckTime by viewModel.lastUpdateCheckTime.collectAsState()
    val updateUiState by viewModel.updateUiState.collectAsState()

    SettingsModalSheet(
        title = "版本與 OTA 更新",
        subtitle = "電記 ChargeNote v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
        onDismiss = onDismiss
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surfaceContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("啟動時自動檢查新版本", style = MaterialTheme.typography.titleSmall)
                    Text("自動比對 GitHub Releases 最新版本", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = autoCheckUpdate,
                    onCheckedChange = { viewModel.saveAutoCheckUpdate(it) }
                )
            }
        }

        val lastCheckStr = if (lastUpdateCheckTime > 0L) {
            val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
            "上次檢查：${sdf.format(Date(lastUpdateCheckTime))}"
        } else {
            "上次檢查：尚未檢查"
        }
        Text(lastCheckStr, fontSize = 12.sp, color = colorScheme.onSurfaceVariant)

        Button(
            onClick = { viewModel.checkForUpdates(isManual = true) },
            enabled = updateUiState !is AppUpdateUiState.Checking && updateUiState !is AppUpdateUiState.Downloading,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (updateUiState is AppUpdateUiState.Checking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("檢查中...")
            } else {
                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("立即檢查新版本", fontWeight = FontWeight.Bold)
            }
        }
    }
}
