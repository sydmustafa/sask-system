package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ReviewStatus
import com.example.data.StaffEntity
import com.example.data.TaskEntity
import com.example.data.TaskStatus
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

private enum class ReviewKpiFilter {
    ALL,
    PENDING_REVIEW,
    COMPLETED_WAITING,
    REJECTED_NOTE,
    APPROVED
}

private enum class ReviewActionFilter(val label: String) {
    ALL("كل الإجراءات"),
    COMPLETED("مكتملة"),
    CLOSED("مرفوضة / مغلقة"),
    ON_HOLD("معلقة"),
    PAUSED("متوقفة مؤقتاً")
}

@Composable
fun ReviewScreen(
    uiState: SnapTaskUiState,
    onReviewTask: (TaskEntity, ReviewStatus, String) -> Unit,
    onSaveFollowUpTemplate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current

    var kpiFilter by remember { mutableStateOf(ReviewKpiFilter.PENDING_REVIEW) }
    var actionFilter by remember { mutableStateOf(ReviewActionFilter.ALL) }
    var techFilter by remember { mutableStateOf<StaffEntity?>(null) }
    var search by remember { mutableStateOf("") }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var templateDraft by remember(uiState.settings.whatsappFollowUpTemplate) {
        mutableStateOf(uiState.settings.whatsappFollowUpTemplate)
    }
    var rejectTarget by remember { mutableStateOf<TaskEntity?>(null) }
    var rejectNote by remember { mutableStateOf("") }

    val reviewable = remember(uiState.tasks) {
        uiState.tasks.filter {
            it.status in listOf(
                TaskStatus.COMPLETED.key,
                TaskStatus.CLOSED.key,
                TaskStatus.ON_HOLD.key,
                TaskStatus.PAUSED.key
            )
        }
    }

    val pendingReviewCount = reviewable.count { it.reviewStatus == ReviewStatus.PENDING_REVIEW.key }
    val completedWaitingCount = reviewable.count {
        it.status == TaskStatus.COMPLETED.key && it.reviewStatus == ReviewStatus.PENDING_REVIEW.key
    }
    val rejectedNoteCount = reviewable.count { it.reviewStatus == ReviewStatus.REJECTED_NOTE.key }
    val approvedCount = reviewable.count { it.reviewStatus == ReviewStatus.APPROVED.key }

    val filtered = remember(reviewable, kpiFilter, actionFilter, techFilter, search) {
        reviewable.filter { task ->
            val matchKpi = when (kpiFilter) {
                ReviewKpiFilter.ALL -> true
                ReviewKpiFilter.PENDING_REVIEW -> task.reviewStatus == ReviewStatus.PENDING_REVIEW.key
                ReviewKpiFilter.COMPLETED_WAITING ->
                    task.status == TaskStatus.COMPLETED.key && task.reviewStatus == ReviewStatus.PENDING_REVIEW.key
                ReviewKpiFilter.REJECTED_NOTE -> task.reviewStatus == ReviewStatus.REJECTED_NOTE.key
                ReviewKpiFilter.APPROVED -> task.reviewStatus == ReviewStatus.APPROVED.key
            }
            val matchAction = when (actionFilter) {
                ReviewActionFilter.ALL -> true
                ReviewActionFilter.COMPLETED -> task.status == TaskStatus.COMPLETED.key
                ReviewActionFilter.CLOSED -> task.status == TaskStatus.CLOSED.key
                ReviewActionFilter.ON_HOLD -> task.status == TaskStatus.ON_HOLD.key
                ReviewActionFilter.PAUSED -> task.status == TaskStatus.PAUSED.key
            }
            val matchTech = techFilter == null || task.assignedTechId == techFilter!!.id
            val matchSearch = search.isBlank() ||
                task.taskNumber.contains(search, true) ||
                task.subscriberName.contains(search, true) ||
                task.phone.contains(search, true) ||
                task.assignedTechName.contains(search, true) ||
                task.notes.contains(search, true)
            matchKpi && matchAction && matchTech && matchSearch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header card matching Screenshot 2
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.cyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, tint = c.cyan, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "قسم المتابعة — مراجعة وتصديق المهام",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text(
                                text = "مراجعة وتصديق المهام المكتملة أو أي مهمة اتخذ الفني إجراءً عليها، ومراسلة المشترك عبر الواتساب",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                    }

                    ActionSmallButton(
                        label = "تعديل رسالة واتساب المتابعة",
                        color = c.cyan,
                        icon = Icons.Default.Tune,
                        onClick = { showTemplateDialog = true },
                        modifier = Modifier.testTag("edit_followup_template_button")
                    )
                }
            }
        }

        // 4 KPI Cards matching Screenshot 2
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "بانتظار المراجعة",
                        value = "$pendingReviewCount",
                        subtitle = "مهام بإجراءات فنية غير مراجعة",
                        accent = c.amber,
                        icon = Icons.Default.Schedule,
                        isHighlighted = kpiFilter == ReviewKpiFilter.PENDING_REVIEW,
                        onClick = { kpiFilter = ReviewKpiFilter.PENDING_REVIEW },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "مكتملة بانتظار التصديق",
                        value = "$completedWaitingCount",
                        subtitle = "بانتظار اعتماد الإنجاز",
                        accent = c.emerald,
                        icon = Icons.Default.CheckCircle,
                        isHighlighted = kpiFilter == ReviewKpiFilter.COMPLETED_WAITING,
                        onClick = { kpiFilter = ReviewKpiFilter.COMPLETED_WAITING },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "مرفوضة / عليها ملاحظة",
                        value = "$rejectedNoteCount",
                        subtitle = "تحتاج متابعة أو إعادة مراجعة",
                        accent = c.rose,
                        icon = Icons.Default.Close,
                        isHighlighted = kpiFilter == ReviewKpiFilter.REJECTED_NOTE,
                        onClick = { kpiFilter = ReviewKpiFilter.REJECTED_NOTE },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "تمت الموافقة والتصديق",
                        value = "$approvedCount",
                        subtitle = "مهام مصدّقة ومعتمدة",
                        accent = c.cyan,
                        icon = Icons.Default.FactCheck,
                        isHighlighted = kpiFilter == ReviewKpiFilter.APPROVED,
                        onClick = { kpiFilter = ReviewKpiFilter.APPROVED },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Filter Panel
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
                        placeholder = "بحث برقم المهمة، اسم المشترك، الهاتف، الفني أو الملاحظات...",
                        leadingIcon = Icons.Default.Search
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SnapDropdownSelector(
                            selectedLabel = techFilter?.name ?: "جميع الفنيين",
                            options = listOf<StaffEntity?>(null) + uiState.technicians,
                            optionLabel = { it?.name ?: "جميع الفنيين" },
                            onSelect = { techFilter = it },
                            modifier = Modifier.weight(1f)
                        )
                        ActionSmallButton(
                            label = "عرض الكل (${reviewable.size})",
                            color = c.textPrimary,
                            onClick = {
                                kpiFilter = ReviewKpiFilter.ALL
                                actionFilter = ReviewActionFilter.ALL
                                techFilter = null
                                search = ""
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReviewActionFilter.entries.forEach { rf ->
                            val count = when (rf) {
                                ReviewActionFilter.ALL -> reviewable.size
                                ReviewActionFilter.COMPLETED -> reviewable.count { it.status == TaskStatus.COMPLETED.key }
                                ReviewActionFilter.CLOSED -> reviewable.count { it.status == TaskStatus.CLOSED.key }
                                ReviewActionFilter.ON_HOLD -> reviewable.count { it.status == TaskStatus.ON_HOLD.key }
                                ReviewActionFilter.PAUSED -> reviewable.count { it.status == TaskStatus.PAUSED.key }
                            }
                            FilterChipPill(
                                label = rf.label,
                                count = count,
                                accent = if (rf == ReviewActionFilter.ALL) c.blue else c.textSecondary,
                                isSelected = actionFilter == rf,
                                onClick = { actionFilter = rf }
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.FactCheck,
                    title = "لا توجد مهام مطابقة للفلتر المحدد حالياً",
                    actionLabel = "إعادة ضبط الفلتر وعرض جميع المهام",
                    onAction = {
                        kpiFilter = ReviewKpiFilter.ALL
                        actionFilter = ReviewActionFilter.ALL
                        techFilter = null
                        search = ""
                    }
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
                    actions = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActionSmallButton(
                                label = "موافقة وتصديق",
                                color = c.emerald,
                                icon = Icons.Default.CheckCircle,
                                onClick = { onReviewTask(task, ReviewStatus.APPROVED, "تم الاعتماد") }
                            )
                            ActionSmallButton(
                                label = "رفض / ملاحظة",
                                color = c.rose,
                                icon = Icons.Default.Close,
                                onClick = {
                                    rejectTarget = task
                                    rejectNote = task.reviewNote
                                }
                            )
                            ActionSmallButton(
                                label = "واتساب المشترك",
                                color = c.cyan,
                                icon = Icons.Default.Message,
                                onClick = {
                                    val msg = TaskUtils.renderTaskTemplate(uiState.settings.whatsappFollowUpTemplate, task)
                                    TaskUtils.openWhatsApp(context, task.phone, msg)
                                }
                            )
                        }
                    }
                )
            }
        }
    }

    if (showTemplateDialog) {
        AlertDialog(
            onDismissRequest = { showTemplateDialog = false },
            containerColor = c.surface,
            title = { Text("تعديل رسالة واتساب المتابعة", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "المتغيرات المتاحة: {name} {type} {user} {phone} {tech}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                    SnapInputField(
                        value = templateDraft,
                        onValueChange = { templateDraft = it },
                        placeholder = "اكتب نص رسالة المتابعة...",
                        singleLine = false,
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveFollowUpTemplate(templateDraft)
                    showTemplateDialog = false
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTemplateDialog = false }) {
                    Text("إلغاء", color = c.textSecondary)
                }
            }
        )
    }

    rejectTarget?.let { task ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = c.surface,
            title = { Text("إضافة ملاحظة / رفض التصديق", color = c.textPrimary) },
            text = {
                SnapInputField(
                    value = rejectNote,
                    onValueChange = { rejectNote = it },
                    placeholder = "سبب الملاحظة أو إعادة المراجعة...",
                    singleLine = false,
                    minLines = 2
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReviewTask(task, ReviewStatus.REJECTED_NOTE, rejectNote)
                    rejectTarget = null
                }) {
                    Text("حفظ الملاحظة")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) {
                    Text("إلغاء", color = c.textSecondary)
                }
            }
        )
    }
}
