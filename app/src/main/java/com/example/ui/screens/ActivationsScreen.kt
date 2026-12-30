package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ActivationEntity
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SnapInputField
import com.example.ui.theme.LocalSnapColors

@Composable
fun ActivationsScreen(
    uiState: SnapTaskUiState,
    onSaveActivation: (ActivationEntity) -> Unit,
    onDeleteActivation: (ActivationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf("اشتراك شهري") }
    var amount by remember { mutableStateOf("") }

    val filtered = remember(uiState.activations, search) {
        uiState.activations.filter {
            search.isBlank() ||
                it.subscriberName.contains(search, true) ||
                it.username.contains(search, true) ||
                it.phone.contains(search, true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = c.amber, modifier = Modifier.size(20.dp))
                        Text("التفعيلات وتجديد الاشتراكات", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        SnapInputField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = "بحث بالاسم أو اليوزر أو الهاتف...",
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                name = ""; username = ""; phone = ""; plan = "اشتراك شهري"; amount = ""
                                showAddDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.indigo),
                            modifier = Modifier.height(48.dp).testTag("add_activation_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("جديد", color = Color.White)
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Bolt,
                    title = "لا توجد طلبات تفعيل حالياً",
                    subtitle = "أضف طلب تفعيل جديد لتسجيله ومراسلة المشترك عبر الواتساب عند التفعيل."
                )
            }
        } else {
            items(filtered, key = { it.id }) { act ->
                val isDone = act.status == "ACTIVATED"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(act.subscriberName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                                Text(
                                    text = "${act.phone} ${if (act.username.isNotBlank()) "• @${act.username}" else ""} • ${act.planName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textSecondary
                                )
                            }
                            BadgePill(if (isDone) "مفعّل" else "بانتظار التفعيل", if (isDone) c.emerald else c.amber)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!isDone) {
                                    ActionSmallButton("تم التفعيل", c.emerald, Icons.Default.CheckCircle, onClick = {
                                        onSaveActivation(act.copy(status = "ACTIVATED"))
                                    })
                                }
                                ActionSmallButton("واتساب", c.cyan, Icons.Default.Message, onClick = {
                                    val msg = TaskUtils.renderActivationTemplate(uiState.settings.whatsappActivationTemplate, act)
                                    TaskUtils.openWhatsApp(context, act.phone, msg)
                                })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(TaskUtils.formatIqd(act.amount), style = MaterialTheme.typography.labelMedium, color = c.emerald)
                                IconButton(onClick = { onDeleteActivation(act) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = c.rose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = c.surface,
            title = { Text("إضافة طلب تفعيل", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapInputField(name, { name = it }, "اسم المشترك", label = "الاسم")
                    SnapInputField(username, { username = it }, "user", label = "اليوزر")
                    SnapInputField(phone, { phone = it }, "07XXXXXXXXX", label = "الهاتف", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    SnapInputField(plan, { plan = it }, "اشتراك شهري", label = "نوع الباقة")
                    SnapInputField(amount, { amount = it.filter(Char::isDigit) }, "35000", label = "المبلغ (د.ع)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSaveActivation(
                            ActivationEntity(
                                subscriberName = name.trim(),
                                username = username.trim(),
                                phone = phone.trim(),
                                planName = plan.trim().ifBlank { "اشتراك شهري" },
                                amount = amount.toLongOrNull() ?: 0L
                            )
                        )
                        showAddDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }
}
