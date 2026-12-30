package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskEntity
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.LocalSnapColors

private enum class MonitoringStatusFilter(val label: String) {
    ALL("جميع المهام"),
    IN_PROGRESS("المهام الجارية"),
    ON_HOLD("المهام المعلقة"),
    PAUSED("الموقوفة مؤقتاً"),
    CLOSED("المهام المغلقة"),
    PENDING("بانتظار القبول"),
    COMPLETED_TODAY("إنجاز اليوم")
}

@Composable
fun MonitoringScreen(
    uiState: SnapTaskUiState,
    onUpdateStatus: (TaskEntity, TaskStatus, StaffEntity?, String) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current

    var search by remember { mutableStateOf("") }
    var selectedTechFilter by remember { mutableStateOf<StaffEntity?>(null) }
    var selectedTypeFilter by remember { mutableStateOf<TaskType?>(null) }
    var statusFilter by remember { mutableStateOf(MonitoringStatusFilter.ALL) }
    var sourceFilter by remember { mutableStateOf<StaffRole?>(null) }
    var noteDialogTarget by remember { mutableStateOf<Pair<TaskEntity, TaskStatus>?>(null) }
    var actionNote by remember { mutableStateOf("") }

    val nonReadyTasks = remember(uiState.tasks) {
        uiState.tasks.filter { it.status != TaskStatus.READY.key }
    }

    val pendingCount = nonReadyTasks.count { it.status == TaskStatus.PENDING.key }
    val inProgressCount = nonReadyTasks.count { it.status == TaskStatus.IN_PROGRESS.key }
    val pausedCount = nonReadyTasks.count { it.status == TaskStatus.PAUSED.key }
    val onHoldCount = nonReadyTasks.count { it.status == TaskStatus.ON_HOLD.key }
    val closedCount = nonReadyTasks.count { it.status == TaskStatus.CLOSED.key }
    val completedTodayCount = nonReadyTasks.count {
        it.status == TaskStatus.COMPLETED.key && TaskUtils.isToday(it.completedAt ?: it.createdAt)
    }

    val filtered = remember(nonReadyTasks, search, selectedTechFilter, selectedTypeFilter, statusFilter, sourceFilter) {
        nonReadyTasks.filter { task ->
            val matchSearch = search.isBlank() ||
                task.subscriberName.contains(search, true) ||
                task.phone.contains(search, true) ||
                task.taskNumber.contains(search, true) ||
                task.assignedTechName.contains(search, true)
            val matchTech = selectedTechFilter == null || task.assignedTechId == selectedTechFilter!!.id
            val matchType = selectedTypeFilter == null || task.type == selectedTypeFilter!!.key
            val matchStatus = when (statusFilter) {
                MonitoringStatusFilter.ALL -> true
                MonitoringStatusFilter.IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS.key
                MonitoringStatusFilter.ON_HOLD -> task.status == TaskStatus.ON_HOLD.key
                MonitoringStatusFilter.PAUSED -> task.status == TaskStatus.PAUSED.key
                MonitoringStatusFilter.CLOSED -> task.status == TaskStatus.CLOSED.key
                MonitoringStatusFilter.PENDING -> task.status == TaskStatus.PENDING.key
                MonitoringStatusFilter.COMPLETED_TODAY ->
                    task.status == TaskStatus.COMPLETED.key && TaskUtils.isToday(task.completedAt ?: task.createdAt)
            }
            val matchSource = sourceFilter == null || task.senderRole == sourceFilter!!.key
            matchSearch && matchTech && matchType && matchStatus && matchSource
        }
    }

    val inProgressTasks = filtered.filter { it.status == TaskStatus.IN_PROGRESS.key }
    val pendingTasks = filtered.filter { it.status == TaskStatus.PENDING.key }
    val otherFilteredTasks = filtered.filter {
        it.status != TaskStatus.IN_PROGRESS.key && it.status != TaskStatus.PENDING.key
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 6 KPI Cards grid matching Screenshot 1
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "بانتظار القبول",
                        value = "$pendingCount",
                        subtitle = "طلب",
                        accent = c.amber,
                        icon = Icons.Default.Schedule,
                        isHighlighted = statusFilter == MonitoringStatusFilter.PENDING,
                        onClick = { statusFilter = MonitoringStatusFilter.PENDING },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "المهام الجارية",
                        value = "$inProgressCount",
                        subtitle = "مهمة",
                        accent = c.blue,
                        icon = Icons.Default.PlayArrow,
                        isHighlighted = statusFilter == MonitoringStatusFilter.IN_PROGRESS,
                        onClick = { statusFilter = MonitoringStatusFilter.IN_PROGRESS },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "الموقوفة مؤقتاً",
                        value = "$pausedCount",
                        subtitle = "مهمة",
                        accent = c.yellow,
                        icon = Icons.Default.Schedule,
                        isHighlighted = statusFilter == MonitoringStatusFilter.PAUSED,
                        onClick = { statusFilter = MonitoringStatusFilter.PAUSED },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "المهام المعلقة",
                        value = "$onHoldCount",
                        subtitle = "مهمة",
                        accent = c.orange,
                        icon = Icons.Default.PauseCircleOutline,
                        isHighlighted = statusFilter == MonitoringStatusFilter.ON_HOLD,
                        onClick = { statusFilter = MonitoringStatusFilter.ON_HOLD },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "المهام المغلقة",
                        value = "$closedCount",
                        subtitle = "رفضها الفني",
                        accent = c.rose,
                        icon = Icons.Default.Close,
                        isHighlighted = statusFilter == MonitoringStatusFilter.CLOSED,
                        onClick = { statusFilter = MonitoringStatusFilter.CLOSED },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "إنجاز اليوم",
                        value = "$completedTodayCount",
                        subtitle = "منجزة",
                        accent = c.emerald,
                        icon = Icons.Default.CheckCircle,
                        isHighlighted = statusFilter == MonitoringStatusFilter.COMPLETED_TODAY,
                        onClick = { statusFilter = MonitoringStatusFilter.COMPLETED_TODAY },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Filter Panel Card matching Screenshot 1
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SnapInputField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "بحث باسم المشترك، الهاتف، رقم المهمة، أو الفني...",
                        leadingIcon = Icons.Default.Search
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SnapDropdownSelector(
                            selectedLabel = selectedTechFilter?.name ?: "جميع الفنيين",
                            options = listOf<StaffEntity?>(null) + uiState.technicians,
                            optionLabel = { it?.name ?: "جميع الفنيين" },
                            onSelect = { selectedTechFilter = it },
                            prefix = "الفني:",
                            modifier = Modifier.weight(1f)
                        )
                        SnapDropdownSelector(
                            selectedLabel = selectedTypeFilter?.labelAr ?: "كافة الأنواع",
                            options = listOf<TaskType?>(null) + TaskType.entries,
                            optionLabel = { it?.labelAr ?: "كافة الأنواع" },
                            onSelect = { selectedTypeFilter = it },
                            prefix = "النوع:",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Status Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChipPill(
                            label = "جميع المهام",
                            count = nonReadyTasks.size,
                            accent = c.textPrimary,
                            isSelected = statusFilter == MonitoringStatusFilter.ALL,
                            onClick = { statusFilter = MonitoringStatusFilter.ALL }
                        )
                        FilterChipPill(
                            label = "المهام الجارية",
                            count = inProgressCount,
                            accent = c.blue,
                            isSelected = statusFilter == MonitoringStatusFilter.IN_PROGRESS,
                            icon = Icons.Default.PlayArrow,
                            onClick = { statusFilter = MonitoringStatusFilter.IN_PROGRESS }
                        )
                        FilterChipPill(
                            label = "المهام المعلقة",
                            count = onHoldCount,
                            accent = c.orange,
                            isSelected = statusFilter == MonitoringStatusFilter.ON_HOLD,
                            icon = Icons.Default.PauseCircleOutline,
                            onClick = { statusFilter = MonitoringStatusFilter.ON_HOLD }
                        )
                        FilterChipPill(
                            label = "الموقوفة مؤقتاً",
                            count = pausedCount,
                            accent = c.yellow,
                            isSelected = statusFilter == MonitoringStatusFilter.PAUSED,
                            icon = Icons.Default.Schedule,
                            onClick = { statusFilter = MonitoringStatusFilter.PAUSED }
                        )
                        FilterChipPill(
                            label = "المهام المغلقة",
                            count = closedCount,
                            accent = c.rose,
                            isSelected = statusFilter == MonitoringStatusFilter.CLOSED,
                            icon = Icons.Default.Close,
                            onClick = { statusFilter = MonitoringStatusFilter.CLOSED }
                        )
                        FilterChipPill(
                            label = "بانتظار القبول",
                            count = pendingCount,
                            accent = c.amber,
                            isSelected = statusFilter == MonitoringStatusFilter.PENDING,
                            icon = Icons.Default.Schedule,
                            onClick = { statusFilter = MonitoringStatusFilter.PENDING }
                        )
                        FilterChipPill(
                            label = "إنجاز اليوم",
                            count = completedTodayCount,
                            accent = c.emerald,
                            isSelected = statusFilter == MonitoringStatusFilter.COMPLETED_TODAY,
                            icon = Icons.Default.CheckCircle,
                            onClick = { statusFilter = MonitoringStatusFilter.COMPLETED_TODAY }
                        )
                    }

                    // Source Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(16.dp))
                        FilterChipPill(
                            label = "الكل",
                            count = nonReadyTasks.size,
                            accent = c.textPrimary,
                            isSelected = sourceFilter == null,
                            onClick = { sourceFilter = null }
                        )
                        listOf(StaffRole.MAINTENANCE_ADMIN, StaffRole.ACCOUNTS_ADMIN, StaffRole.MANAGER).forEach { role ->
                            val roleAccent = when (role) {
                                StaffRole.MAINTENANCE_ADMIN -> c.purple
                                StaffRole.ACCOUNTS_ADMIN -> c.cyan
                                else -> c.amber
                            }
                            FilterChipPill(
                                label = role.labelAr,
                                count = nonReadyTasks.count { it.senderRole == role.key },
                                accent = roleAccent,
                                isSelected = sourceFilter == role,
                                onClick = { sourceFilter = role }
                            )
                        }
                    }
                }
            }
        }

        // Section 1: In Progress
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = c.blue, modifier = Modifier.size(18.dp))
                Text(
                    text = "المهام الجارية قيد التنفيذ بالموقع (${inProgressTasks.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.blue
                )
            }
        }
        if (inProgressTasks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "لا توجد مهام جارية قيد التنفيذ حالياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(inProgressTasks, key = { "prog_${it.id}" }) { task ->
                MonitoringTaskCard(
                    task = task,
                    uiState = uiState,
                    onUpdateStatus = onUpdateStatus,
                    onRequestNoteStatus = { noteDialogTarget = task to it; actionNote = "" },
                    onDelete = { onDeleteTask(task) },
                    onCall = { TaskUtils.openDialer(context, task.phone) },
                    onWhatsApp = {
                        val msg = TaskUtils.renderTaskTemplate(uiState.settings.whatsappTechTemplate, task)
                        TaskUtils.openWhatsApp(context, task.phone, msg)
                    }
                )
            }
        }

        // Section 2: Pending Acceptance
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = c.amber, modifier = Modifier.size(18.dp))
                Text(
                    text = "المهام بانتظار قبول الفني (${pendingTasks.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.amber
                )
            }
        }
        if (pendingTasks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "لا توجد طلبات معلقة بانتظار القبول حالياً.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(pendingTasks, key = { "pend_${it.id}" }) { task ->
                MonitoringTaskCard(
                    task = task,
                    uiState = uiState,
                    onUpdateStatus = onUpdateStatus,
                    onRequestNoteStatus = { noteDialogTarget = task to it; actionNote = "" },
                    onDelete = { onDeleteTask(task) },
                    onCall = { TaskUtils.openDialer(context, task.phone) },
                    onWhatsApp = {
                        val msg = TaskUtils.renderTaskTemplate(uiState.settings.whatsappTechTemplate, task)
                        TaskUtils.openWhatsApp(context, task.phone, msg)
                    }
                )
            }
        }

        // Section 3: Other filtered statuses (completed/paused/on_hold/closed)
        if (otherFilteredTasks.isNotEmpty()) {
            item {
                Text(
                    text = "مهام أخرى (${otherFilteredTasks.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
            }
            items(otherFilteredTasks, key = { "oth_${it.id}" }) { task ->
                MonitoringTaskCard(
                    task = task,
                    uiState = uiState,
                    onUpdateStatus = onUpdateStatus,
                    onRequestNoteStatus = { noteDialogTarget = task to it; actionNote = "" },
                    onDelete = { onDeleteTask(task) },
                    onCall = { TaskUtils.openDialer(context, task.phone) },
                    onWhatsApp = {
                        val msg = TaskUtils.renderTaskTemplate(uiState.settings.whatsappFollowUpTemplate, task)
                        TaskUtils.openWhatsApp(context, task.phone, msg)
                    }
                )
            }
        }
    }

    noteDialogTarget?.let { (task, targetStatus) ->
        AlertDialog(
            onDismissRequest = { noteDialogTarget = null },
            containerColor = c.surface,
            title = { Text("تحديث حالة المهمة: ${targetStatus.labelAr}", color = c.textPrimary) },
            text = {
                SnapInputField(
                    value = actionNote,
                    onValueChange = { actionNote = it },
                    placeholder = "سبب التعليق أو الإغلاق أو الملاحظة...",
                    singleLine = false,
                    minLines = 2
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStatus(task, targetStatus, null, actionNote)
                        noteDialogTarget = null
                    },
                    modifier = Modifier.testTag("confirm_status_note_button")
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogTarget = null }) {
                    Text("إلغاء", color = c.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun MonitoringTaskCard(
    task: TaskEntity,
    uiState: SnapTaskUiState,
    onUpdateStatus: (TaskEntity, TaskStatus, StaffEntity?, String) -> Unit,
    onRequestNoteStatus: (TaskStatus) -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val c = LocalSnapColors.current
    val status = TaskStatus.fromKey(task.status)
    val defaultTech = uiState.technicians.firstOrNull { it.id == task.assignedTechId }
        ?: uiState.technicians.firstOrNull()

    TaskItemCard(
        task = task,
        onCall = onCall,
        onWhatsApp = onWhatsApp,
        onDelete = onDelete,
        actions = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (status) {
                    TaskStatus.PENDING, TaskStatus.PAUSED, TaskStatus.ON_HOLD -> {
                        ActionSmallButton(
                            label = "قبول وبدء",
                            color = c.blue,
                            icon = Icons.Default.PlayArrow,
                            onClick = { onUpdateStatus(task, TaskStatus.IN_PROGRESS, defaultTech, "") }
                        )
                    }
                    else -> Unit
                }
                if (status != TaskStatus.COMPLETED) {
                    ActionSmallButton(
                        label = "إنجاز المهمة",
                        color = c.emerald,
                        icon = Icons.Default.CheckCircle,
                        onClick = { onUpdateStatus(task, TaskStatus.COMPLETED, defaultTech, "") }
                    )
                }
                if (status == TaskStatus.IN_PROGRESS) {
                    ActionSmallButton(
                        label = "إيقاف مؤقت",
                        color = c.yellow,
                        icon = Icons.Default.Schedule,
                        onClick = { onRequestNoteStatus(TaskStatus.PAUSED) }
                    )
                    ActionSmallButton(
                        label = "تعليق",
                        color = c.orange,
                        icon = Icons.Default.PauseCircleOutline,
                        onClick = { onRequestNoteStatus(TaskStatus.ON_HOLD) }
                    )
                }
                if (status != TaskStatus.CLOSED && status != TaskStatus.COMPLETED) {
                    ActionSmallButton(
                        label = "إغلاق / رفض",
                        color = c.rose,
                        icon = Icons.Default.Close,
                        onClick = { onRequestNoteStatus(TaskStatus.CLOSED) }
                    )
                }
            }
        }
    )
}
