package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.model.ChargingRecord
import com.example.data.repository.SettingsRepository
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.TabularFontFeature
import com.example.ui.viewmodel.EVViewModel
import com.example.util.CalculationUtils
import com.example.util.GeminiRecognitionService
import com.example.util.ImageUtils
import com.example.util.MapUtils
import com.example.util.RecognizedChargingInfo
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditRecordDialog(
    initialRecord: ChargingRecord? = null,
    latestOdometer: Double = 0.0,
    latestRecordTimestamp: Long = 0L,
    viewModel: EVViewModel? = null,
    onDismiss: () -> Unit,
    onSave: (ChargingRecord) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalExtendedColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val customOperatorsState = viewModel?.customOperators?.collectAsState()
    val availableOperators = remember(customOperatorsState?.value) {
        (customOperatorsState?.value ?: SettingsRepository.DEFAULT_OPERATORS).filter { it != "其他" }
    }
    val operatorList = remember(availableOperators) { availableOperators + "其他" }

    val customApiKey by viewModel?.customGeminiApiKey?.collectAsState() ?: remember { mutableStateOf("") }
    val hasApiKey = customApiKey.isNotBlank()

    var isRecognizing by remember { mutableStateOf(false) }
    var recognitionSuccessMessage by remember { mutableStateOf<String?>(null) }
    var recognitionErrorMessage by remember { mutableStateOf<String?>(null) }

    var timestamp by remember { mutableLongStateOf(initialRecord?.timestamp ?: System.currentTimeMillis()) }
    var odometerText by remember { mutableStateOf(initialRecord?.odometerKm?.toString() ?: "") }
    var energyText by remember { mutableStateOf(initialRecord?.energyKwh?.toString() ?: "") }
    var costText by remember { mutableStateOf(initialRecord?.cost?.toString() ?: "") }
    var chargeType by remember { mutableStateOf(initialRecord?.chargeType ?: "DC") }
    var operator by remember {
        mutableStateOf(
            if (initialRecord != null) {
                if (availableOperators.contains(initialRecord.operator)) initialRecord.operator else "其他"
            } else {
                availableOperators.firstOrNull { it != "家用充電" } ?: "特爾電力"
            }
        )
    }
    var customOperatorText by remember {
        mutableStateOf(
            if (initialRecord != null && !availableOperators.contains(initialRecord.operator) && initialRecord.operator != "其他") {
                initialRecord.operator
            } else ""
        )
    }
    var socPercent by remember { mutableIntStateOf(initialRecord?.socPercent ?: 80) }
    var startSocPercentText by remember { mutableStateOf(initialRecord?.startSocPercent?.toString() ?: "") }
    var locationName by remember { mutableStateOf(initialRecord?.locationName ?: "") }
    var latitude by remember { mutableStateOf(initialRecord?.latitude) }
    var longitude by remember { mutableStateOf(initialRecord?.longitude) }
    var skipEfficiencyCalc by remember { mutableStateOf(initialRecord?.skipEfficiencyCalc ?: false) }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }
    var isLocating by remember { mutableStateOf(false) }

    var showMoreDetails by remember { mutableStateOf(initialRecord != null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var odometerError by remember { mutableStateOf<String?>(null) }
    var energyError by remember { mutableStateOf<String?>(null) }
    var costError by remember { mutableStateOf<String?>(null) }

    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }

    val parsedEnergy = energyText.trim().toDoubleOrNull()
    val parsedCost = costText.trim().toDoubleOrNull()
    val unitPriceText = if (parsedEnergy != null && parsedEnergy > 0.0 && parsedCost != null && parsedCost > 0.0) {
        "${CalculationUtils.formatNumber(parsedCost / parsedEnergy, 2)} 元/度"
    } else null

    fun applyRecognizedInfo(info: RecognizedChargingInfo) {
        if (info.energyKwh != null) {
            energyText = info.energyKwh.toString()
            energyError = null
        }
        if (info.cost != null) {
            costText = if (info.cost % 1.0 == 0.0) info.cost.toInt().toString() else info.cost.toString()
            costError = null
        }
        if (info.operator != null) {
            val matched = availableOperators.find { it.equals(info.operator, ignoreCase = true) }
            if (matched != null) {
                operator = matched
                customOperatorText = ""
            } else {
                operator = "其他"
                customOperatorText = info.operator
            }
        }
        if (info.chargeType != null) chargeType = info.chargeType
        if (info.startSocPercent != null) startSocPercentText = info.startSocPercent.toString()
        if (info.endSocPercent != null) socPercent = info.endSocPercent
        if (info.locationName != null) {
            locationName = info.locationName
            showMoreDetails = true
        }
        if (info.odometerKm != null) {
            odometerText = if (info.odometerKm % 1.0 == 0.0) info.odometerKm.toInt().toString() else info.odometerKm.toString()
            odometerError = null
        }
        if (info.timestampMillis != null) {
            timestamp = info.timestampMillis
            odometerError = null
            showMoreDetails = true
        }
        if (!info.notes.isNullOrBlank()) {
            notes = if (notes.isBlank()) info.notes else "$notes\n${info.notes}"
            showMoreDetails = true
        }
        recognitionSuccessMessage = info.rawSummary
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val photoUri = pendingPhotoUri
        val photoFile = pendingPhotoFile
        pendingPhotoUri = null
        pendingPhotoFile = null

        if (success && photoUri != null) {
            scope.launch {
                isRecognizing = true
                recognitionSuccessMessage = null
                recognitionErrorMessage = null
                try {
                    val (processedBitmap, err) = withContext(Dispatchers.IO) {
                        ImageUtils.processImageUri(context, photoUri, 1280)
                    }
                    if (processedBitmap == null) {
                        isRecognizing = false
                        recognitionErrorMessage = err ?: "無法讀取拍攝的照片"
                        return@launch
                    }
                    val result = if (viewModel != null) {
                        viewModel.recognizeChargingImage(processedBitmap)
                    } else {
                        GeminiRecognitionService.recognizeImage(processedBitmap, "")
                    }
                    isRecognizing = false
                    result.fold(
                        onSuccess = { info -> applyRecognizedInfo(info) },
                        onFailure = { error ->
                            recognitionErrorMessage = error.localizedMessage ?: "辨識失敗，請檢查網路或 API Key"
                        }
                    )
                } finally {
                    photoFile?.delete()
                }
            }
        } else {
            photoFile?.delete()
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isRecognizing = true
                recognitionSuccessMessage = null
                recognitionErrorMessage = null
                val (processedBitmap, err) = withContext(Dispatchers.IO) {
                    ImageUtils.processImageUri(context, uri, 1280)
                }
                if (processedBitmap == null) {
                    isRecognizing = false
                    recognitionErrorMessage = err ?: "無法讀取選取的圖片"
                    return@launch
                }
                val result = if (viewModel != null) {
                    viewModel.recognizeChargingImage(processedBitmap)
                } else {
                    GeminiRecognitionService.recognizeImage(processedBitmap, "")
                }
                isRecognizing = false
                result.fold(
                    onSuccess = { info -> applyRecognizedInfo(info) },
                    onFailure = { error ->
                        recognitionErrorMessage = error.localizedMessage ?: "辨識失敗，請檢查網路或 API Key"
                    }
                )
            }
        }
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            isLocating = true
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                    isLocating = false
                    if (loc != null) {
                        latitude = loc.latitude
                        longitude = loc.longitude
                        scope.launch(Dispatchers.IO) {
                            try {
                                val geocoder = Geocoder(context, Locale.TAIWAN)
                                val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                                if (!addresses.isNullOrEmpty()) {
                                    val addr = addresses[0]
                                    val locStr = (addr.subLocality ?: addr.locality ?: "") + " " + (addr.thoroughfare ?: "")
                                    withContext(Dispatchers.Main) {
                                        if (locStr.isNotBlank()) locationName = locStr.trim()
                                    }
                                }
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            } catch (_: SecurityException) {
                isLocating = false
            }
        }
    }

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
                .testTag("add_edit_record_dialog")
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (initialRecord == null) "新增充電紀錄" else "編輯充電紀錄",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = if (initialRecord == null && latestOdometer > 0) {
                            "前次里程 ${CalculationUtils.formatNumber(latestOdometer, 1)} km"
                        } else if (initialRecord != null) {
                            CalculationUtils.formatDate(initialRecord.timestamp)
                        } else {
                            "AI 掃描或手動填入核心欄位"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "關閉",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Scrollable Form Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Featured Gemini AI Scanner Card (Gradient Hairline Border)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colorScheme.surfaceContainer,
                    contentColor = colorScheme.onSurface,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                extendedColors.acColor.copy(alpha = 0.6f),
                                extendedColors.dcColor.copy(alpha = 0.6f)
                            )
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(extendedColors.acColor, extendedColors.dcColor)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Gemini AI",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Gemini AI 智慧掃描",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorScheme.onSurface
                                )
                            }
                            if (isRecognizing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = extendedColors.acColor
                                )
                            }
                        }

                        Text(
                            text = if (hasApiKey) {
                                "高畫質拍照或上傳截圖，自動提取度數、金額、日期與站點"
                            } else {
                                "尚未設定 API Key，請先至「設定 → Gemini AI 金鑰」填寫"
                            },
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!hasApiKey) {
                                        recognitionErrorMessage = "尚未設定 Gemini API Key，請先至「設定」輸入個人金鑰。"
                                    } else {
                                        try {
                                            val photoDir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
                                            val photoFile = File(photoDir, "capture_${System.currentTimeMillis()}.jpg")
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                photoFile
                                            )
                                            pendingPhotoFile = photoFile
                                            pendingPhotoUri = uri
                                            takePhotoLauncher.launch(uri)
                                        } catch (e: Exception) {
                                            pendingPhotoFile?.delete()
                                            pendingPhotoFile = null
                                            pendingPhotoUri = null
                                            recognitionErrorMessage = "無法啟動相機：${e.localizedMessage ?: "請確認裝置支援相機"}"
                                        }
                                    }
                                },
                                enabled = !isRecognizing,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("拍照辨識", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Surface(
                                shape = CircleShape,
                                color = colorScheme.surfaceContainerLow,
                                contentColor = colorScheme.onSurface,
                                border = BorderStroke(1.dp, extendedColors.glassBorder),
                                onClick = {
                                    if (!hasApiKey) {
                                        recognitionErrorMessage = "尚未設定 Gemini API Key，請先至「設定」輸入個人金鑰。"
                                    } else {
                                        pickImageLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                enabled = !isRecognizing,
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("選取截圖", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (isRecognizing) {
                            Text(
                                text = "正在分析圖片，請稍候...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else if (recognitionSuccessMessage != null) {
                            Text(
                                text = recognitionSuccessMessage!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = extendedColors.acColor
                            )
                        } else if (recognitionErrorMessage != null) {
                            Text(
                                text = recognitionErrorMessage!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.error
                            )
                        }
                    }
                }

                // 2. Expressive Pill DC / AC Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainerHighest)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isDc = chargeType == "DC"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isDc) colorScheme.primary else Color.Transparent)
                            .clickable {
                                chargeType = "DC"
                                if (operator == "家用充電") {
                                    operator = availableOperators.firstOrNull { it != "家用充電" } ?: "特爾電力"
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = if (isDc) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "DC 快充",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDc) colorScheme.onPrimary else colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val isAc = chargeType == "AC"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isAc) extendedColors.acColor else Color.Transparent)
                            .clickable {
                                chargeType = "AC"
                                if (availableOperators.contains("家用充電")) {
                                    operator = "家用充電"
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Power,
                                contentDescription = null,
                                tint = if (isAc) Color.White else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "AC 慢充 / 家充",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAc) Color.White else colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. Core 3 Numeric Fields
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = {
                        odometerText = it
                        odometerError = null
                    },
                    label = { Text("儀表總里程 (km)") },
                    placeholder = {
                        Text(
                            if (latestOdometer > 0) "前次 ${CalculationUtils.formatNumber(latestOdometer, 1)}"
                            else "例如 34420"
                        )
                    },
                    isError = odometerError != null,
                    supportingText = odometerError?.let { msg -> { Text(msg, fontSize = 11.sp) } },
                    trailingIcon = if (odometerText.isNotEmpty()) {
                        {
                            IconButton(onClick = {
                                odometerText = ""
                                odometerError = null
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "清除", modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularFontFeature),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("odometer_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = energyText,
                        onValueChange = {
                            energyText = it
                            energyError = null
                        },
                        label = { Text("度數 (kWh)") },
                        placeholder = { Text("38.4") },
                        isError = energyError != null,
                        supportingText = energyError?.let { msg -> { Text(msg, fontSize = 11.sp) } },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFontFeature),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("energy_input")
                    )

                    OutlinedTextField(
                        value = costText,
                        onValueChange = {
                            costText = it
                            costError = null
                        },
                        label = { Text("費用 (TWD)") },
                        placeholder = { Text("0") },
                        isError = costError != null,
                        supportingText = when {
                            costError != null -> { { Text(costError!!, fontSize = 11.sp) } }
                            unitPriceText != null -> { { Text(unitPriceText, fontSize = 11.sp, color = colorScheme.primary, fontWeight = FontWeight.Bold) } }
                            else -> null
                        },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFontFeature),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cost_input")
                    )
                }

                // 4. SoC Slider Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "充飽電量 (SoC)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$socPercent%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularFontFeature)
                            )
                        }
                        Slider(
                            value = socPercent.toFloat(),
                            onValueChange = { socPercent = it.toInt() },
                            valueRange = 0f..100f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(70, 80, 85, 90, 100).forEach { p ->
                                val selected = socPercent == p
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (selected) colorScheme.primary else colorScheme.surfaceContainerHigh)
                                        .clickable { socPercent = p }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$p%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Operator Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "充電營運商",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        operatorList.forEach { op ->
                            val isSelected = operator == op
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                                contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                onClick = { operator = op }
                            ) {
                                Text(
                                    text = op,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (operator == "其他") {
                        OutlinedTextField(
                            value = customOperatorText,
                            onValueChange = { customOperatorText = it },
                            label = { Text("自訂營運商名稱") },
                            placeholder = { Text("儲存時自動加入常用清單") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_operator_input")
                        )
                    }
                }

                // 6. Collapsible More Details (Date/Time, GPS Location, Skip Calc, Notes)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMoreDetails = !showMoreDetails }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "更多細節（時間 / 地點 / 備註）",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            Icon(
                                imageVector = if (showMoreDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(
                            visible = showMoreDetails,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Date & Time row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colorScheme.surface,
                                        onClick = {
                                            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
                                            DatePickerDialog(
                                                context,
                                                { _, y, m, d ->
                                                    cal.timeInMillis = timestamp
                                                    cal.set(Calendar.YEAR, y)
                                                    cal.set(Calendar.MONTH, m)
                                                    cal.set(Calendar.DAY_OF_MONTH, d)
                                                    timestamp = cal.timeInMillis
                                                    odometerError = null
                                                },
                                                cal.get(Calendar.YEAR),
                                                cal.get(Calendar.MONTH),
                                                cal.get(Calendar.DAY_OF_MONTH)
                                            ).show()
                                        },
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = CalculationUtils.formatDate(timestamp, "yyyy/MM/dd"),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colorScheme.surface,
                                        onClick = {
                                            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
                                            TimePickerDialog(
                                                context,
                                                { _, h, min ->
                                                    cal.timeInMillis = timestamp
                                                    cal.set(Calendar.HOUR_OF_DAY, h)
                                                    cal.set(Calendar.MINUTE, min)
                                                    timestamp = cal.timeInMillis
                                                    odometerError = null
                                                },
                                                cal.get(Calendar.HOUR_OF_DAY),
                                                cal.get(Calendar.MINUTE),
                                                true
                                            ).show()
                                        },
                                        modifier = Modifier.weight(0.9f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.Schedule, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = CalculationUtils.formatDate(timestamp, "HH:mm"),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Location + GPS button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = locationName,
                                        onValueChange = { locationName = it },
                                        label = { Text("站點 / 地點") },
                                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("location_input")
                                    )
                                    IconButton(
                                        onClick = {
                                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                                            if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
                                                isLocating = true
                                                fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                                                    isLocating = false
                                                    if (loc != null) {
                                                        latitude = loc.latitude
                                                        longitude = loc.longitude
                                                        scope.launch(Dispatchers.IO) {
                                                            try {
                                                                val geocoder = Geocoder(context, Locale.TAIWAN)
                                                                val addrs = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                                                                if (!addrs.isNullOrEmpty()) {
                                                                    val a = addrs[0]
                                                                    val s = (a.subLocality ?: a.locality ?: "") + " " + (a.thoroughfare ?: "")
                                                                    withContext(Dispatchers.Main) {
                                                                        if (s.isNotBlank()) locationName = s.trim()
                                                                    }
                                                                }
                                                            } catch (_: Exception) {
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                permissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colorScheme.surface)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MyLocation,
                                            contentDescription = "GPS 定位",
                                            tint = if (isLocating) colorScheme.primary else colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (latitude != null && longitude != null) {
                                    Text(
                                        text = "GPS: ${CalculationUtils.formatNumber(latitude!!, 4)}, ${CalculationUtils.formatNumber(longitude!!, 4)} · 開啟地圖",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            MapUtils.openInGoogleMaps(context, latitude, longitude, locationName)
                                        }
                                    )
                                }

                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("備忘備註（選填）") },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { skipEfficiencyCalc = !skipEfficiencyCalc },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = skipEfficiencyCalc,
                                        onCheckedChange = { skipEfficiencyCalc = it }
                                    )
                                    Column {
                                        Text("略過本筆能耗計算", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text("首筆基準、換胎或補登舊資料時勾選", fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Sticky Save Bar
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (initialRecord != null && onDelete != null) {
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.errorContainer,
                        contentColor = colorScheme.onErrorContainer,
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.height(50.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "刪除", modifier = Modifier.size(18.dp))
                            Text("刪除", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        val odo = odometerText.trim().toDoubleOrNull()
                        val energy = energyText.trim().toDoubleOrNull()
                        val cost = if (costText.isBlank()) 0.0 else costText.trim().toDoubleOrNull()

                        odometerError = when {
                            odo == null || odo <= 0.0 -> "請輸入大於 0 的儀表總里程"
                            initialRecord == null && latestOdometer > 0.0 && odo < latestOdometer && timestamp >= latestRecordTimestamp ->
                                "里程不可低於前次紀錄 (${CalculationUtils.formatNumber(latestOdometer, 1)} km)；若為補登過去紀錄，請展開「更多細節」調整日期"
                            else -> null
                        }
                        energyError = if (energy == null || energy <= 0.0) "請輸入大於 0 的充入度數" else null
                        costError = if (cost == null || cost < 0.0) "費用不可為負數" else null

                        if (odometerError != null || energyError != null || costError != null) {
                            return@Button
                        }

                        val finalOperator = if (operator == "其他") {
                            val trimmed = customOperatorText.trim()
                            if (trimmed.isNotBlank()) {
                                viewModel?.addOperator(trimmed)
                                trimmed
                            } else "其他"
                        } else operator

                        onSave(
                            ChargingRecord(
                                id = initialRecord?.id ?: 0,
                                timestamp = timestamp,
                                odometerKm = odo!!,
                                energyKwh = energy!!,
                                cost = cost!!,
                                chargeType = chargeType,
                                operator = finalOperator,
                                socPercent = socPercent,
                                startSocPercent = startSocPercentText.toIntOrNull(),
                                locationName = locationName,
                                latitude = latitude,
                                longitude = longitude,
                                skipEfficiencyCalc = skipEfficiencyCalc,
                                notes = notes,
                                syncId = initialRecord?.syncId ?: java.util.UUID.randomUUID().toString(),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_record_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (initialRecord == null) "儲存紀錄" else "更新紀錄",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && initialRecord != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("確認刪除此筆紀錄？") },
            text = {
                Text("確定要刪除 ${CalculationUtils.formatDate(initialRecord.timestamp)} 於 ${initialRecord.operator} 的充電紀錄嗎？")
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("刪除", color = colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
}
