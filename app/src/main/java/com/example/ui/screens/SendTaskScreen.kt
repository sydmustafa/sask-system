package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskRouting
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.components.taskTypeColor
import com.example.ui.components.taskTypeIcon
import com.example.ui.theme.LocalSnapColors

@Composable
fun SendTaskScreen(
    uiState: SnapTaskUiState,
    onCreateTask: (
        type: TaskType,
        subscriberName: String,
        username: String,
        phone: String,
        collectionAmount: Long,
        routing: TaskRouting,
        assignedTech: StaffEntity?,
        notes: String,
        sendWhatsApp: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current

    var selectedType by remember { mutableStateOf(TaskType.MAINTENANCE) }
    var subscriberName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var collectionText by remember { mutableStateOf("") }
    var routing by remember { mutableStateOf(TaskRouting.ALL) }
    var selectedTech by remember(uiState.technicians) {
        mutableStateOf(uiState.technicians.firstOrNull())
    }
    var notes by remember { mutableStateOf("") }
    var lastAutoParsedHint by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Task Type selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "نوع المهمة",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text("*", color = c.rose, style = MaterialTheme.typography.titleSmall)
                        }

                        val typeRows = TaskType.entries.chunked(2)
                        typeRows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { type ->
                                    val isSelected = selectedType == type
                                    val color = taskTypeColor(type)
                                    TaskTypeRadioCard(
                                        type = type,
                                        color = color,
                                        isSelected = isSelected,
                                        onClick = { selectedType = type },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("task_type_${type.key.lowercase()}")
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Subscriber Name
                    SnapInputField(
                        value = subscriberName,
                        onValueChange = { subscriberName = it },
                        label = "اسم المشترك",
                        requiredMark = true,
                        placeholder = "مثال: حيدر كريم الأسدي",
                        leadingIcon = Icons.Default.Person,
                        modifier = Modifier.testTag("input_subscriber_name")
                    )

                    // Username
                    SnapInputField(
                        value = username,
                        onValueChange = { username = it },
                        label = "يوزر",
                        placeholder = "username",
                        leadingIcon = Icons.Default.AlternateEmail,
                        accentBorder = c.blue,
                        modifier = Modifier.testTag("input_username")
                    )

                    // Phone Number
                    SnapInputField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "رقم الهاتف",
                        requiredMark = true,
                        placeholder = "07XXXXXXXXX",
                        leadingIcon = Icons.Default.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.testTag("input_phone")
                    )

                    // Collection Amount (IQD)
                    SnapInputField(
                        value = collectionText,
                        onValueChange = { collectionText = it.filter { ch -> ch.isDigit() } },
                        label = "مبلغ التحصيل (د.ع)",
                        placeholder = "0 (بدون تحصيل)",
                        leadingIcon = Icons.Default.Payments,
                        accentBorder = c.emerald,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.testTag("input_amount")
                    )

                    // Routing & Assignment
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "توجيه المهمة والتكليف",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text("*", color = c.rose, style = MaterialTheme.typography.titleSmall)
                        }

                        RoutingOptionCard(
                            title = "إرسال المهمة للكل",
                            subtitle = "متاحة لجميع الفنيين لقبولها فوراً",
                            icon = Icons.Default.Campaign,
                            accent = c.emerald,
                            isSelected = routing == TaskRouting.ALL,
                            onClick = { routing = TaskRouting.ALL },
                            modifier = Modifier.testTag("routing_all")
                        )

                        RoutingOptionCard(
                            title = "تحديد فني معين",
                            subtitle = "إرسال المهمة وتكليف فني محدد مباشرة",
                            icon = Icons.Default.GroupAdd,
                            accent = c.blue,
                            isSelected = routing == TaskRouting.SPECIFIC_TECH,
                            onClick = { routing = TaskRouting.SPECIFIC_TECH },
                            modifier = Modifier.testTag("routing_specific")
                        )

                        if (routing == TaskRouting.SPECIFIC_TECH) {
                            val techs = uiState.technicians.ifEmpty { uiState.staff }
                            SnapDropdownSelector(
                                selectedLabel = selectedTech?.name ?: "اختر الفني",
                                options = techs,
                                optionLabel = { "${it.name} (${it.specialty})" },
                                onSelect = { selectedTech = it },
                                prefix = "الفني:"
                            )
                        }

                        RoutingOptionCard(
                            title = "لوحة المهام (الجاهزة)",
                            subtitle = "حفظها بلوحة المهام لإرسالها لاحقاً",
                            icon = Icons.Default.Assignment,
                            accent = c.indigo,
                            isSelected = routing == TaskRouting.READY_BOARD,
                            onClick = { routing = TaskRouting.READY_BOARD },
                            modifier = Modifier.testTag("routing_ready")
                        )
                    }

                    // Smart Paste Notes Field
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ملاحظات فقط (عند لصق النص هنا يتم قص اليوزر والاسم والهاتف وتحديد نوع المهمة تلقائياً)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.textSecondary
                        )
                        SnapInputField(
                            value = notes,
                            onValueChange = { newText ->
                                val delta = newText.length - notes.length
                                notes = newText
                                // Trigger automatic smart paste parsing on multi-char paste or newline
                                if (delta >= 8 || (newText.contains("07") && phone.isBlank())) {
                                    val parsed = TaskUtils.parsePastedTaskText(newText)
                                    val hits = mutableListOf<String>()
                                    parsed.subscriberName?.let {
                                        if (subscriberName.isBlank()) {
                                            subscriberName = it
                                            hits.add("الاسم")
                                        }
                                    }
                                    parsed.username?.let {
                                        if (username.isBlank()) {
                                            username = it
                                            hits.add("اليوزر")
                                        }
                                    }
                                    parsed.phone?.let {
                                        if (phone.isBlank()) {
                                            phone = it
                                            hits.add("الهاتف")
                                        }
                                    }
                                    parsed.amount?.let {
                                        if (collectionText.isBlank()) {
                                            collectionText = it.toString()
                                            hits.add("المبلغ")
                                        }
                                    }
                                    parsed.type?.let {
                                        selectedType = it
                                        hits.add("النوع")
                                    }
                                    if (hits.isNotEmpty()) {
                                        lastAutoParsedHint = "تم استخراج تلقائياً: ${hits.joinToString("، ")}"
                                    }
                                }
                            },
                            placeholder = "الصق تفاصيل المهمة هنا أو اكتب تفاصيل العطل والعنوان الدقيق...",
                            leadingIcon = Icons.Default.Description,
                            singleLine = false,
                            minLines = 3,
                            modifier = Modifier.testTag("input_notes")
                        )
                        if (lastAutoParsedHint != null) {
                            Text(
                                text = lastAutoParsedHint!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.emerald
                            )
                        }
                    }

                    // Primary Submit Gradient CTA
                    val canSubmit = subscriberName.isNotBlank() && phone.isNotBlank()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (canSubmit) listOf(c.blue, c.indigo)
                                    else listOf(c.surfaceElevated, c.surfaceElevated)
                                )
                            )
                            .clickable(enabled = true) {
                                val amount = collectionText.toLongOrNull() ?: 0L
                                onCreateTask(
                                    selectedType,
                                    subscriberName,
                                    username,
                                    phone,
                                    amount,
                                    routing,
                                    if (routing == TaskRouting.SPECIFIC_TECH) selectedTech else null,
                                    notes,
                                    false
                                )
                                if (canSubmit) {
                                    subscriberName = ""
                                    username = ""
                                    phone = ""
                                    collectionText = ""
                                    notes = ""
                                    lastAutoParsedHint = null
                                }
                            }
                            .testTag("submit_task_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = if (canSubmit) Color.White else c.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (routing) {
                                    TaskRouting.READY_BOARD -> "حفظ المهمة في لوحة المهام"
                                    else -> "إرسال المهمة وتكليف الفني الآن"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (canSubmit) Color.White else c.textMuted
                            )
                        }
                    }

                    // Sender Attribution Footer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "سيُرسل باسم:",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                        Text(
                            text = "${uiState.activeUser.name} (${StaffRole.fromKey(uiState.activeUser.role).labelAr})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.blue
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TaskTypeRadioCard(
    type: TaskType,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) color.copy(alpha = 0.16f) else c.background.copy(alpha = 0.55f),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) color else c.border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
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
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = taskTypeIcon(type),
                        contentDescription = type.labelAr,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = type.labelAr,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSelected) 5.dp else 1.5.dp,
                        color = if (isSelected) color else c.textMuted,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun RoutingOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) accent.copy(alpha = 0.14f) else c.background.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (isSelected) accent else c.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) accent else c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) accent else c.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSelected) 5.dp else 1.5.dp,
                        color = if (isSelected) accent else c.textMuted,
                        shape = CircleShape
                    )
            )
        }
    }
}
