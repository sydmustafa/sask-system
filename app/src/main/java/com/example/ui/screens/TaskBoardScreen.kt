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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StaffEntity
import com.example.data.TaskEntity
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.components.TaskItemCard
import com.example.ui.components.taskTypeColor
import com.example.ui.theme.LocalSnapColors

@Composable
fun TaskBoardScreen(
    uiState: SnapTaskUiState,
    onGoToSendTask: () -> Unit,
    onDispatchTask: (TaskEntity, StaffEntity?) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<TaskType?>(null) }
    val selectedTechPerTask = remember { mutableStateMapOf<Long, StaffEntity?>() }

    val readyTasks = remember(uiState.tasks, search, selectedType) {
        uiState.tasks.filter { task ->
            task.status == TaskStatus.READY.key &&
                (selectedType == null || task.type == selectedType!!.key) &&
                (search.isBlank() ||
                    task.subscriberName.contains(search, true) ||
                    task.phone.contains(search, true) ||
                    task.taskNumber.contains(search, true) ||
                    task.notes.contains(search, true))
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header card matching Screenshot 6
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.indigo.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Assignment,
                                    contentDescription = null,
                                    tint = c.blue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "لوحة المهام (المهام الجاهزة)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = c.textPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = c.indigo.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "${readyTasks.size} مهمة جاهزة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.blue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "المهام المرفوعة هنا جاهزة للتكليف — فقط اختر الفني واضغط إرسال لتصل إلى حسابه فوراً.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onGoToSendTask,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.indigo.copy(alpha = 0.25f)),
                        border = BorderStroke(1.dp, c.indigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("board_add_task_button")
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = c.blue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("رفع مهمة جديدة للوحة", color = c.textPrimary, style = MaterialTheme.typography.labelLarge)
                    }

                    // Search
                    SnapInputField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "بحث باسم المشترك، رقم الهاتف، رقم المهمة، أو الملاحظات...",
                        leadingIcon = Icons.Default.Search
                    )

                    // Type Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChipPill(
                            label = "الكل",
                            accent = c.indigo,
                            isSelected = selectedType == null,
                            onClick = { selectedType = null }
                        )
                        TaskType.entries.forEach { type ->
                            FilterChipPill(
                                label = type.labelAr,
                                accent = taskTypeColor(type),
                                isSelected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                        }
                    }
                }
            }
        }

        if (readyTasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Assignment,
                    title = "لا توجد مهام جاهزة في لوحة المهام حالياً",
                    subtitle = "عند رفع أي مهمة من صفحة «إرسال المهام» واختيار خيار «لوحة المهام (المهام الجاهزة)» ستظهر هنا لتحديد الفني وإرسالها فوراً.",
                    actionLabel = "الانتقال إلى إرسال المهام",
                    onAction = onGoToSendTask
                )
            }
        } else {
            items(readyTasks, key = { it.id }) { task ->
                val techChoices: List<StaffEntity?> = listOf(null) + uiState.technicians
                val chosen = selectedTechPerTask[task.id]
                TaskItemCard(
                    task = task,
                    onCall = { TaskUtils.openDialer(context, task.phone) },
                    onWhatsApp = {
                        val msg = TaskUtils.renderTaskTemplate(
                            uiState.settings.whatsappTechTemplate,
                            task,
                            chosen?.name
                        )
                        TaskUtils.openWhatsApp(context, task.phone, msg)
                    },
                    onDelete = { onDeleteTask(task) },
                    actions = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SnapDropdownSelector(
                                selectedLabel = chosen?.name ?: "إرسال للكل",
                                options = techChoices,
                                optionLabel = { it?.name ?: "إرسال للكل" },
                                onSelect = { selectedTechPerTask[task.id] = it },
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onDispatchTask(task, chosen) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.indigo),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("dispatch_ready_${task.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("إرسال", color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                )
            }
        }
    }
}
