package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.AppTab
import com.example.data.DeductionEntity
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskUtils
import com.example.ui.SettingsSection
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.components.tabIcon
import com.example.ui.theme.LocalSnapColors

@Composable
fun SettingsScreen(
    section: SettingsSection,
    uiState: SnapTaskUiState,
    onClose: () -> Unit,
    onSaveStaff: (StaffEntity) -> Unit,
    onDeleteStaff: (StaffEntity) -> Unit,
    onSwitchUser: (Long) -> Unit,
    onAddDeduction: (StaffEntity, Long, Boolean, String) -> Unit,
    onDeleteDeduction: (DeductionEntity) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    BackHandler(onBack = onClose)

    Column(modifier = modifier.fillMaxWidth()) {
        // Section Top Bar
        Surface(
            color = c.surface,
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "رجوع",
                        tint = c.textPrimary
                    )
                }
                Column {
                    Text(section.titleAr, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                    Text(section.subtitleAr, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
            }
        }

        when (section) {
            SettingsSection.ACCOUNTS -> AccountsSection(uiState, onSaveStaff, onDeleteStaff, onSwitchUser)
            SettingsSection.WHATSAPP -> WhatsAppSection(uiState, onUpdateSettings)
            SettingsSection.DEDUCTIONS -> DeductionsSection(uiState, onAddDeduction, onDeleteDeduction)
            SettingsSection.CARD_ORDER -> CardOrderSection(uiState, onUpdateSettings)
        }
    }
}

@Composable
private fun AccountsSection(
    uiState: SnapTaskUiState,
    onSaveStaff: (StaffEntity) -> Unit,
    onDeleteStaff: (StaffEntity) -> Unit,
    onSwitchUser: (Long) -> Unit
) {
    val c = LocalSnapColors.current
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<StaffEntity?>(null) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(StaffRole.TECHNICIAN) }
    var specialty by remember { mutableStateOf("") }
    var staffUsername by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = {
                    editing = null; name = ""; phone = ""; role = StaffRole.TECHNICIAN
                    specialty = "صيانة وتنصيب"; staffUsername = ""; staffPassword = ""
                    showDialog = true
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.indigo),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_staff_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("إضافة حساب جديد", color = Color.White)
            }
        }

        items(uiState.staff, key = { it.id }) { member ->
            val mRole = StaffRole.fromKey(member.role)
            val roleColor = when (mRole) {
                StaffRole.MANAGER -> c.amber
                StaffRole.MAINTENANCE_ADMIN -> c.purple
                StaffRole.ACCOUNTS_ADMIN -> c.cyan
                StaffRole.TECHNICIAN -> c.emerald
            }
            val isCurrent = member.id == uiState.activeUser.id
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = c.surface,
                border = BorderStroke(1.dp, if (isCurrent) c.blue else c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                                BadgePill(mRole.labelAr, roleColor)
                                if (isCurrent) BadgePill("الحالي", c.blue)
                            }
                            Text(
                                text = "${member.phone} • ${member.specialty}" + if (member.username.isNotBlank()) " • @${member.username}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                editing = member
                                name = member.name
                                phone = member.phone
                                role = mRole
                                specialty = member.specialty
                                staffUsername = member.username
                                staffPassword = ""
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = c.blue, modifier = Modifier.size(18.dp))
                            }
                            if (!isCurrent) {
                                IconButton(onClick = { onDeleteStaff(member) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = c.rose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!isCurrent) {
                            ActionSmallButton("التبديل لهذا الحساب", c.blue, onClick = { onSwitchUser(member.id) })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (member.isActive) "نشط" else "موقوف", style = MaterialTheme.typography.labelSmall, color = if (member.isActive) c.emerald else c.rose)
                            Switch(
                                checked = member.isActive,
                                onCheckedChange = { onSaveStaff(member.copy(isActive = it)) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = c.surface,
            title = { Text(if (editing == null) "إضافة حساب وصلاحية" else "تعديل الحساب", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapInputField(name, { name = it }, "الاسم الكامل", label = "الاسم")
                    SnapInputField(phone, { phone = it }, "07XXXXXXXXX", label = "رقم الهاتف", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    SnapDropdownSelector(role.labelAr, StaffRole.entries, { it.labelAr }, { role = it }, prefix = "الصلاحية:")
                    SnapInputField(specialty, { specialty = it }, "صيانة / تنصيب / حسابات", label = "التخصص")
                    SnapInputField(staffUsername, { staffUsername = it }, "tech_user", label = "اسم المستخدم للدخول (اختياري)")
                    SnapInputField(
                        staffPassword,
                        { staffPassword = it },
                        if (editing == null) "كلمة المرور للدخول" else "اتركه فارغاً للإبقاء على السابقة",
                        label = "كلمة المرور (اختياري)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        val salt = if (staffPassword.isNotBlank()) com.example.data.PasswordUtils.generateSalt() else editing?.passwordSalt.orEmpty()
                        val hash = if (staffPassword.isNotBlank()) com.example.data.PasswordUtils.hashPassword(staffPassword, salt) else editing?.passwordHash.orEmpty()
                        onSaveStaff(
                            StaffEntity(
                                id = editing?.id ?: 0L,
                                name = name.trim(),
                                phone = phone.trim(),
                                role = role.key,
                                specialty = specialty.trim().ifBlank { "عام" },
                                isActive = editing?.isActive ?: true,
                                latitude = editing?.latitude,
                                longitude = editing?.longitude,
                                lastLocationUpdate = editing?.lastLocationUpdate,
                                weeklyWins = editing?.weeklyWins ?: 0,
                                username = staffUsername.trim(),
                                passwordHash = hash,
                                passwordSalt = salt,
                                companyId = editing?.companyId ?: uiState.settings.activeCompanyId.coerceAtLeast(1L)
                            )
                        )
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }
}

@Composable
private fun WhatsAppSection(
    uiState: SnapTaskUiState,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit
) {
    val c = LocalSnapColors.current
    var techTpl by remember(uiState.settings.whatsappTechTemplate) { mutableStateOf(uiState.settings.whatsappTechTemplate) }
    var followUpTpl by remember(uiState.settings.whatsappFollowUpTemplate) { mutableStateOf(uiState.settings.whatsappFollowUpTemplate) }
    var activationTpl by remember(uiState.settings.whatsappActivationTemplate) { mutableStateOf(uiState.settings.whatsappActivationTemplate) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "المتغيرات المتاحة: {name} {phone} {user} {type} {amount} {notes} {tech} {plan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.cyan
                    )
                    SnapInputField(techTpl, { techTpl = it }, "قالب رسالة الفني", label = "رسالة تكليف الفني", singleLine = false, minLines = 4)
                    SnapInputField(followUpTpl, { followUpTpl = it }, "قالب رسالة المتابعة", label = "رسالة المتابعة للمشترك", singleLine = false, minLines = 3)
                    SnapInputField(activationTpl, { activationTpl = it }, "قالب رسالة التفعيل", label = "رسالة التفعيلات", singleLine = false, minLines = 3)

                    Button(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    whatsappTechTemplate = techTpl,
                                    whatsappFollowUpTemplate = followUpTpl,
                                    whatsappActivationTemplate = activationTpl
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.emerald),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_whatsapp_templates_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("حفظ قوالب الواتساب", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeductionsSection(
    uiState: SnapTaskUiState,
    onAddDeduction: (StaffEntity, Long, Boolean, String) -> Unit,
    onDeleteDeduction: (DeductionEntity) -> Unit
) {
    val c = LocalSnapColors.current
    var selectedStaff by remember(uiState.staff) { mutableStateOf(uiState.staff.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var isBonus by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إضافة خصم أو مكافأة لموظف", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                    if (selectedStaff != null) {
                        SnapDropdownSelector(selectedStaff!!.name, uiState.staff, { it.name }, { selectedStaff = it }, prefix = "الموظف:")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChipPill("خصم", accent = c.rose, isSelected = !isBonus, onClick = { isBonus = false })
                        FilterChipPill("مكافأة", accent = c.emerald, isSelected = isBonus, onClick = { isBonus = true })
                    }
                    SnapInputField(amountText, { amountText = it.filter(Char::isDigit) }, "10000", label = "المبلغ (د.ع)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    SnapInputField(reason, { reason = it }, "سبب الخصم أو المكافأة...", label = "السبب")
                    Button(
                        onClick = {
                            val staff = selectedStaff ?: return@Button
                            onAddDeduction(staff, amountText.toLongOrNull() ?: 0L, isBonus, reason)
                            amountText = ""; reason = ""
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isBonus) c.emerald else c.rose),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (isBonus) "تسجيل المكافأة" else "تسجيل الخصم", color = Color.White)
                    }
                }
            }
        }

        // Balance summary per staff
        items(uiState.staff, key = { "bal_${it.id}" }) { member ->
            val records = uiState.deductions.filter { it.staffId == member.id }
            val net = records.sumOf { if (it.isBonus) it.amount else -it.amount }
            Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(member.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        Text("${records.size} حركة", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Text(
                        text = (if (net > 0) "+" else "") + TaskUtils.formatIqd(net),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (net >= 0) c.emerald else c.rose
                    )
                }
            }
        }

        if (uiState.deductions.isNotEmpty()) {
            item { Text("سجل الحركات", style = MaterialTheme.typography.titleSmall, color = c.textSecondary) }
            items(uiState.deductions, key = { it.id }) { d ->
                Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(d.staffName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                BadgePill(if (d.isBonus) "مكافأة" else "خصم", if (d.isBonus) c.emerald else c.rose)
                            }
                            Text("${d.reason} • ${TaskUtils.formatDateTime(d.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        Text(TaskUtils.formatIqd(d.amount), style = MaterialTheme.typography.labelLarge, color = if (d.isBonus) c.emerald else c.rose)
                        IconButton(onClick = { onDeleteDeduction(d) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = c.rose, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardOrderSection(
    uiState: SnapTaskUiState,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit
) {
    val c = LocalSnapColors.current
    val tabs = uiState.allOrderedTabs
    val hiddenSet = remember(uiState.settings.hiddenTabsCsv) {
        uiState.settings.hiddenTabsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(tabs, key = { _, t -> t.key }) { idx, tab ->
            val isVisible = tab.key !in hiddenSet
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(tabIcon(tab), contentDescription = null, tint = c.blue, modifier = Modifier.size(20.dp))
                        Text(tab.titleAr, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            enabled = idx > 0,
                            onClick = {
                                val mutable = tabs.toMutableList()
                                val item = mutable.removeAt(idx)
                                mutable.add(idx - 1, item)
                                onUpdateSettings { it.copy(tabOrderCsv = mutable.joinToString(",") { t -> t.key }) }
                            }
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "رفع", tint = if (idx > 0) c.blue else c.textMuted, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            enabled = idx < tabs.lastIndex,
                            onClick = {
                                val mutable = tabs.toMutableList()
                                val item = mutable.removeAt(idx)
                                mutable.add(idx + 1, item)
                                onUpdateSettings { it.copy(tabOrderCsv = mutable.joinToString(",") { t -> t.key }) }
                            }
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "إنزال", tint = if (idx < tabs.lastIndex) c.blue else c.textMuted, modifier = Modifier.size(18.dp))
                        }
                        Switch(
                            checked = isVisible,
                            onCheckedChange = { checked ->
                                val nextHidden = hiddenSet.toMutableSet()
                                if (checked) nextHidden.remove(tab.key) else if (tabs.size - nextHidden.size > 1) nextHidden.add(tab.key)
                                onUpdateSettings { it.copy(hiddenTabsCsv = nextHidden.joinToString(",")) }
                            }
                        )
                    }
                }
            }
        }
    }
}
