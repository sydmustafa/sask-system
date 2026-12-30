package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.data.StaffRole
import com.example.data.TaskUtils
import com.example.ui.SnapTaskViewModel
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.SnapTaskHeader
import com.example.ui.components.SnapTaskNavBar
import com.example.ui.screens.ActivationsScreen
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.AuthPortalScreen
import com.example.ui.screens.EvaluationScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.LocationsScreen
import com.example.ui.screens.MonitoringScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SendTaskScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskBoardScreen
import com.example.ui.theme.LocalSnapColors
import com.example.ui.theme.SnapTaskTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SnapTaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val activeSettings by viewModel.activeSettingsSection.collectAsStateWithLifecycle()
            val showAccountDialog by viewModel.showAccountDialog.collectAsStateWithLifecycle()
            val isLoggedOut by viewModel.isLoggedOut.collectAsStateWithLifecycle()
            val authError by viewModel.authError.collectAsStateWithLifecycle()
            val context = LocalContext.current

            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.toastMessage.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            SnapTaskTheme(darkTheme = uiState.settings.isDarkMode) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val c = LocalSnapColors.current
                    if (!uiState.settings.isLoggedIn || isLoggedOut) {
                        AuthPortalScreen(
                            isDark = uiState.settings.isDarkMode,
                            authError = authError,
                            savedCompaniesCount = uiState.companies.size,
                            onToggleTheme = viewModel::toggleTheme,
                            onLogin = viewModel::loginWithCredentials,
                            onRegisterTrial = viewModel::registerTrialCompany,
                            onClearError = viewModel::clearAuthError
                        )
                    } else {
                        Scaffold(
                            containerColor = c.background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) }
                        ) { innerPadding ->
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                val isCompact = maxWidth < 600.dp

                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    SnapTaskHeader(
                                        orgName = uiState.settings.orgName,
                                        daysLeft = uiState.settings.subscriptionDaysLeft,
                                        isDark = uiState.settings.isDarkMode,
                                        onToggleTheme = viewModel::toggleTheme,
                                        onOpenAccount = { viewModel.setAccountDialogVisible(true) },
                                        onLogout = viewModel::logout
                                    )

                                    if (activeSettings == null) {
                                        SnapTaskNavBar(
                                            tabs = uiState.orderedVisibleTabs,
                                            selectedTab = currentTab,
                                            onSelectTab = viewModel::selectTab,
                                            onSelectSettings = viewModel::openSettings,
                                            staffCount = uiState.staff.size,
                                            useGridOnCompact = isCompact
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .widthIn(max = 960.dp)
                                    ) {
                                        val settingsSection = activeSettings
                                        if (settingsSection != null) {
                                            SettingsScreen(
                                                section = settingsSection,
                                                uiState = uiState,
                                                onClose = { viewModel.openSettings(null) },
                                                onSaveStaff = viewModel::saveStaff,
                                                onDeleteStaff = viewModel::deleteStaff,
                                                onSwitchUser = viewModel::loginAs,
                                                onAddDeduction = viewModel::addDeduction,
                                                onDeleteDeduction = viewModel::deleteDeduction,
                                                onUpdateSettings = viewModel::updateSettings
                                            )
                                        } else {
                                            when (currentTab) {
                                                AppTab.SEND -> SendTaskScreen(
                                                    uiState = uiState,
                                                    onCreateTask = { type, name, user, phone, amt, routing, tech, notes, _ ->
                                                        viewModel.createTask(type, name, user, phone, amt, routing, tech, notes)
                                                    }
                                                )
                                                AppTab.BOARD -> TaskBoardScreen(
                                                    uiState = uiState,
                                                    onGoToSendTask = { viewModel.selectTab(AppTab.SEND) },
                                                    onDispatchTask = viewModel::dispatchReadyTask,
                                                    onDeleteTask = viewModel::deleteTask
                                                )
                                                AppTab.MONITORING -> MonitoringScreen(
                                                    uiState = uiState,
                                                    onUpdateStatus = viewModel::updateTaskStatus,
                                                    onDeleteTask = viewModel::deleteTask
                                                )
                                                AppTab.REVIEW -> ReviewScreen(
                                                    uiState = uiState,
                                                    onReviewTask = viewModel::reviewTask,
                                                    onSaveFollowUpTemplate = { tpl ->
                                                        viewModel.updateSettings { it.copy(whatsappFollowUpTemplate = tpl) }
                                                    }
                                                )
                                                AppTab.EVALUATION -> EvaluationScreen(
                                                    uiState = uiState,
                                                    onCloseWeekChampion = viewModel::closeWeekAndRecordChampion
                                                )
                                                AppTab.QUIZZES -> QuizzesScreen(
                                                    uiState = uiState,
                                                    onRecordAttempt = viewModel::recordQuizAttempt
                                                )
                                                AppTab.INVENTORY -> InventoryScreen(
                                                    uiState = uiState,
                                                    onSaveItem = viewModel::saveInventoryItem,
                                                    onDeleteItem = viewModel::deleteInventoryItem,
                                                    onIssueMaterial = viewModel::issueMaterialToTech,
                                                    onReturnCustody = viewModel::returnCustodyItem,
                                                    onCreateRequest = viewModel::createMaterialRequest,
                                                    onHandleRequest = viewModel::handleMaterialRequest
                                                )
                                                AppTab.LOCATIONS -> LocationsScreen(
                                                    uiState = uiState,
                                                    onUpdateStaffLocation = viewModel::updateStaffLocation,
                                                    onUpdateLocationWindow = { mins ->
                                                        viewModel.updateSettings { it.copy(activeLocationWindowMin = mins) }
                                                    }
                                                )
                                                AppTab.ACTIVATIONS -> ActivationsScreen(
                                                    uiState = uiState,
                                                    onSaveActivation = viewModel::saveActivation,
                                                    onDeleteActivation = viewModel::deleteActivation
                                                )
                                                AppTab.ARCHIVE -> ArchiveScreen(
                                                    uiState = uiState,
                                                    onPruneOld = viewModel::pruneOldArchive,
                                                    onDeleteTask = viewModel::deleteTask
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (showAccountDialog) {
                            AlertDialog(
                                onDismissRequest = { viewModel.setAccountDialogVisible(false) },
                                containerColor = c.surface,
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = c.amber)
                                        Text("حسابي وتبديل المستخدم", color = c.textPrimary)
                                    }
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "الحساب النشط: ${uiState.activeUser.name} (${StaffRole.fromKey(uiState.activeUser.role).labelAr})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = c.amber
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = c.cyan.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, c.cyan.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.Storage, contentDescription = null, tint = c.cyan, modifier = Modifier.size(16.dp))
                                                    Text("قاعدة البيانات المحلية (SQLite)", style = MaterialTheme.typography.labelLarge, color = c.cyan)
                                                }
                                                Text(
                                                    text = "الشركات: ${uiState.companies.size} • الموظفون: ${uiState.staff.size} • المهام: ${uiState.tasks.size} • المخزن: ${uiState.inventory.size}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = c.textSecondary
                                                )
                                                ActionSmallButton(
                                                    label = "نسخ احتياطي للداتا بيس (JSON)",
                                                    color = c.emerald,
                                                    icon = Icons.Default.Download,
                                                    onClick = {
                                                        val json = TaskUtils.buildDatabaseBackupJson(
                                                            companies = uiState.companies,
                                                            staff = uiState.staff,
                                                            tasks = uiState.tasks,
                                                            inventory = uiState.inventory,
                                                            activations = uiState.activations,
                                                            deductions = uiState.deductions,
                                                            quizAttempts = uiState.quizAttempts
                                                        )
                                                        TaskUtils.shareJsonBackup(context, json)
                                                    },
                                                    modifier = Modifier.testTag("export_db_backup_button")
                                                )
                                            }
                                        }
                                        uiState.staff.forEach { member ->
                                            val isCurrent = member.id == uiState.activeUser.id
                                            Surface(
                                                onClick = { viewModel.loginAs(member.id) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isCurrent) c.blue.copy(alpha = 0.16f) else c.background.copy(alpha = 0.6f),
                                                border = BorderStroke(1.dp, if (isCurrent) c.blue else c.border),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(member.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                                        Text(member.phone, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                                    }
                                                    BadgePill(StaffRole.fromKey(member.role).labelAr, if (isCurrent) c.blue else c.textSecondary)
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { viewModel.setAccountDialogVisible(false) }) {
                                        Text("إغلاق", color = c.blue)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
