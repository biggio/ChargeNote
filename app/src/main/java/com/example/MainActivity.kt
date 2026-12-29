package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.data.model.ChargingRecord
import com.example.ui.components.AppTab
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.screens.AddEditRecordDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EVAppTheme
import com.example.ui.viewmodel.EVViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: EVViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeConfig by viewModel.themeConfig.collectAsState()
            val records by viewModel.records.collectAsState()
            val latestRecord = records.firstOrNull()

            LaunchedEffect(Unit) {
                viewModel.checkUpdateOnLaunch()
            }

            EVAppTheme(themeConfig = themeConfig) {
                var currentTab by remember { mutableStateOf(AppTab.HOME) }
                var showAddEditSheet by remember { mutableStateOf(false) }
                var editingRecord by remember { mutableStateOf<ChargingRecord?>(null) }

                BackHandler(enabled = currentTab != AppTab.HOME) {
                    currentTab = AppTab.HOME
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToHistory = { currentTab = AppTab.HISTORY },
                                    onNavigateToAnalytics = { currentTab = AppTab.ANALYTICS },
                                    onOpenAddSheet = {
                                        editingRecord = null
                                        showAddEditSheet = true
                                    },
                                    onEditRecord = { record ->
                                        editingRecord = record
                                        showAddEditSheet = true
                                    }
                                )
                            }
                            AppTab.ANALYTICS -> {
                                AnalyticsScreen(
                                    viewModel = viewModel,
                                    onOperatorSelected = { operatorName ->
                                        viewModel.setOperatorFilter(operatorName)
                                        currentTab = AppTab.HISTORY
                                    }
                                )
                            }
                            AppTab.HISTORY -> {
                                HistoryScreen(
                                    viewModel = viewModel,
                                    onEditRecord = { record ->
                                        editingRecord = record
                                        showAddEditSheet = true
                                    }
                                )
                            }
                            AppTab.SETTINGS -> {
                                SettingsScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }

                    // Global Floating Pill Bottom Navigation + Detached Expressive FAB
                    FloatingBottomNavBar(
                        currentTab = currentTab,
                        onTabSelected = { currentTab = it },
                        onAddClick = {
                            editingRecord = null
                            showAddEditSheet = true
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Global Add / Edit Record Bottom Sheet
                    if (showAddEditSheet) {
                        AddEditRecordDialog(
                            initialRecord = editingRecord,
                            latestOdometer = latestRecord?.odometerKm ?: 0.0,
                            latestRecordTimestamp = latestRecord?.timestamp ?: 0L,
                            viewModel = viewModel,
                            onDismiss = {
                                showAddEditSheet = false
                                editingRecord = null
                            },
                            onSave = { saved ->
                                if (editingRecord == null) {
                                    viewModel.insertRecord(saved)
                                } else {
                                    viewModel.updateRecord(saved)
                                }
                                showAddEditSheet = false
                                editingRecord = null
                            },
                            onDelete = editingRecord?.let { target ->
                                {
                                    viewModel.deleteRecord(target)
                                    showAddEditSheet = false
                                    editingRecord = null
                                }
                            }
                        )
                    }

                    // Centralized OTA Update Dialog
                    AppUpdateDialog(viewModel = viewModel)
                }
            }
        }
    }
}
