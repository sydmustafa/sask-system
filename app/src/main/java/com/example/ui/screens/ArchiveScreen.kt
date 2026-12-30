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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskEntity
import com.example.data.TaskStatus
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.components.TaskItemCard
import com.example.ui.theme.LocalSnapColors

private enum class ArchiveFilter(val label: String) {
    ALL("جميع التاسكات"),
    ON_HOLD("المعلقة"),
    CLOSED("المرفوضة / المغلقة"),
    COMPLETED("المكتملة")
}

@Composable
fun ArchiveScreen(
    uiState: SnapTaskUiState,
    onPruneOld: () -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current

    var search by remember { mutableStateOf("") }
    var techFilter by remember { mutableStateOf<StaffEntity?>(null) }
    var archiveFilter by remember { mutableStateOf(ArchiveFilter.ALL) }
    var sourceFilter by remember { mutableStateOf<StaffRole?>(null) }

    val allTasks = uiState.tasks
    val completedCount = allTasks.count { it.status == TaskStatus.COMPLETED.key }
    val onHoldCount = allTasks.count { it.status == TaskStatus.ON_HOLD.key }
    val closedCount = allTasks.count { it.status == TaskStatus.CLOSED.key }

    val filtered = remember(allTasks, search, techFilter, archiveFilter, sourceFilter) {
        allTasks.filter { task ->
            val matchSearch = search.isBlank() ||
                task.subscriberName.contains(search, true) ||
                task.phone.contains(search, true) ||
                task.taskNumber.contains(search, true) ||
                task.assignedTechName.contains(search, true) ||
                task.actionNote.contains(search, true)
            val matchTech = techFilter == null || task.assignedTechId == techFilter!!.id
            val matchFilter = when (archiveFilter) {
                ArchiveFilter.ALL -> true
                ArchiveFilter.ON_HOLD -> task.status == TaskStatus.ON_HOLD.key
                ArchiveFilter.CLOSED -> task.status == TaskStatus.CLOSED.key
                ArchiveFilter.COMPLETED -> task.status == TaskStatus.COMPLETED.key
            }
            val matchSource = sourceFilter == null || task.senderRole == sourceFilter!!.key
            matchSearch && matchTech && matchFilter && matchSource
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Archive Header Card matching Screenshot 10
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = c.blue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "سجل وأرشيف جميع المهام (7 أيام): يعرض كافة التاسكات المكتملة، المعلقة، المرفوضة/المغلقة، والجارية قبل حذفها تلقائياً بعد أسبوع.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgePill("$completedCount منجزة", c.emerald, Icons.Default.CheckCircle)
                        BadgePill("$onHoldCount معلقة", c.orange, Icons.Default.PauseCircleOutline)
                        BadgePill("$closedCount مرفوضة", c.rose, Icons.Default.Close)
                        ActionSmallButton(
                            label = "فحص سجلات 7 أيام",
                            color = c.textPrimary,
                            icon = Icons.Default.DeleteSweep,
                            onClick = onPruneOld,
                            modifier = Modifier.testTag("prune_archive_button")
                        )
                        ActionSmallButton(
                            label = "تصدير CSV",
                            color = c.emerald,
                            icon = Icons.Default.Download,
                            onClick = {
                                val csv = TaskUtils.buildTasksCsv(filtered)
                                TaskUtils.shareCsv(context, csv)
                            },
                            modifier = Modifier.testTag("export_csv_button")
                        )
                    }
                }
            }
        }

        // Filter Panel matching Screenshot 10
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SnapInputField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "بحث في السجل والأرشيف باسم المشترك، الهاتف، رقم المهمة، الفني، أو السبب...",
                        leadingIcon = Icons.Default.Search
                    )
                    SnapDropdownSelector(
                        selectedLabel = techFilter?.name ?: "جميع الفنيين",
                        options = listOf<StaffEntity?>(null) + uiState.technicians,
                        optionLabel = { it?.name ?: "جميع الفنيين" },
                        onSelect = { techFilter = it },
                        prefix = "الفني:"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArchiveFilter.entries.forEach { af ->
                            val cnt = when (af) {
                                ArchiveFilter.ALL -> allTasks.size
                                ArchiveFilter.ON_HOLD -> onHoldCount
                                ArchiveFilter.CLOSED -> closedCount
                                ArchiveFilter.COMPLETED -> completedCount
                            }
                            val accent = when (af) {
                                ArchiveFilter.ALL -> c.textPrimary
                                ArchiveFilter.ON_HOLD -> c.orange
                                ArchiveFilter.CLOSED -> c.rose
                                ArchiveFilter.COMPLETED -> c.emerald
                            }
                            FilterChipPill(
                                label = af.label,
                                count = cnt,
                                accent = accent,
                                isSelected = archiveFilter == af,
                                onClick = { archiveFilter = af }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(16.dp))
                        FilterChipPill("الكل", allTasks.size, c.textPrimary, sourceFilter == null, onClick = { sourceFilter = null })
                        listOf(StaffRole.MAINTENANCE_ADMIN, StaffRole.ACCOUNTS_ADMIN, StaffRole.MANAGER).forEach { r ->
                            val col = when (r) {
                                StaffRole.MAINTENANCE_ADMIN -> c.purple
                                StaffRole.ACCOUNTS_ADMIN -> c.cyan
                                else -> c.amber
                            }
                            FilterChipPill(
                                label = r.labelAr,
                                count = allTasks.count { it.senderRole == r.key },
                                accent = col,
                                isSelected = sourceFilter == r,
                                onClick = { sourceFilter = r }
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Archive,
                    title = "لا توجد مهام مطابقة للبحث أو التصنيف المختار حالياً."
                )
            }
        } else {
            items(filtered, key = { it.id }) { task ->
                TaskItemCard(
                    task = task,
                    onCall = { TaskUtils.openDialer(context, task.phone) },
                    onWhatsApp = {
                        val msg = TaskUtils.renderTaskTemplate(uiState.settings.whatsappFollowUpTemplate, task)
                        TaskUtils.openWhatsApp(context, task.phone, msg)
                    },
                    onDelete = { onDeleteTask(task) }
                )
            }
        }
    }
}
