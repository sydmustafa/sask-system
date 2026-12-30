package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CustodyEntity
import com.example.data.InventoryItemEntity
import com.example.data.MaterialRequestEntity
import com.example.data.StaffEntity
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.theme.LocalSnapColors

private enum class InventorySubTab(val label: String) {
    STOCK("مواد المخزن"),
    REQUESTS("طلبات الفنيين"),
    CUSTODY("عهدة الفنيين"),
    SERVICE("خدمة المواد"),
    COLLECTED("المبالغ المستحصلة"),
    ISSUED("المواد المصرفة")
}

@Composable
fun InventoryScreen(
    uiState: SnapTaskUiState,
    onSaveItem: (InventoryItemEntity) -> Unit,
    onDeleteItem: (InventoryItemEntity) -> Unit,
    onIssueMaterial: (InventoryItemEntity, StaffEntity, Int, Long, String) -> Unit,
    onReturnCustody: (CustodyEntity) -> Unit,
    onCreateRequest: (StaffEntity, InventoryItemEntity, Int, String) -> Unit,
    onHandleRequest: (MaterialRequestEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    var subTab by remember { mutableStateOf(InventorySubTab.STOCK) }
    var search by remember { mutableStateOf("") }

    var showItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var itemName by remember { mutableStateOf("") }
    var itemUnit by remember { mutableStateOf("قطعة") }
    var itemQty by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }

    var issueTargetItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var issueTech by remember(uiState.technicians) { mutableStateOf(uiState.technicians.firstOrNull()) }
    var issueQty by remember { mutableStateOf("1") }
    var issueServiceFee by remember { mutableStateOf("") }
    var issueSubscriber by remember { mutableStateOf("") }

    var showRequestDialog by remember { mutableStateOf(false) }
    var reqItem by remember(uiState.inventory) { mutableStateOf(uiState.inventory.firstOrNull()) }
    var reqTech by remember(uiState.technicians) { mutableStateOf(uiState.technicians.firstOrNull()) }
    var reqQty by remember { mutableStateOf("1") }
    var reqNote by remember { mutableStateOf("") }

    val totalQty = uiState.inventory.sumOf { it.quantity }
    val totalValue = uiState.inventory.sumOf { it.quantity * it.unitPrice }
    val activeCustody = uiState.custody.filter { !it.isReturned }
    val custodyUnits = activeCustody.sumOf { it.quantity }
    val custodyTechs = activeCustody.map { it.techId }.distinct().size
    val serviceTotal = uiState.materialLogs.filter { it.logType == "SERVICE_FEE" }.sumOf { it.amount }
    val installTasks = uiState.tasks.filter { it.type == TaskType.INSTALL.key && it.status == TaskStatus.COMPLETED.key }
    val installTotal = installTasks.sumOf { it.collectionAmount }
    val deliveryTasks = uiState.tasks.filter { it.type == TaskType.DELIVERY.key && it.status == TaskStatus.COMPLETED.key }
    val deliveryTotal = deliveryTasks.sumOf { it.collectionAmount }
    val collectedTasks = uiState.tasks.filter { it.collectionAmount > 0L && it.status == TaskStatus.COMPLETED.key }
    val issuedLogs = uiState.materialLogs.filter { it.logType == "ISSUED" }

    val filteredStock = remember(uiState.inventory, search) {
        uiState.inventory.filter {
            search.isBlank() || it.name.contains(search, true) || it.unit.contains(search, true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 6 KPI Cards matching Screenshot 7
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "أصناف المخزن",
                        value = "${uiState.inventory.size} صنف",
                        subtitle = "الكمية: $totalQty",
                        accent = c.blue,
                        icon = Icons.Default.Inventory2,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "قيمة المخزن",
                        value = TaskUtils.formatIqd(totalValue),
                        subtitle = "حسب سعر كل مادة",
                        accent = c.emerald,
                        icon = Icons.Default.Payments,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "بعهدة الفنيين",
                        value = "$custodyUnits وحدة",
                        subtitle = "على $custodyTechs فني",
                        accent = c.purple,
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "خدمة المواد",
                        value = TaskUtils.formatIqd(serviceTotal),
                        subtitle = "مواد فقط",
                        accent = c.rose,
                        icon = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "إجمالي التنصيبات",
                        value = TaskUtils.formatIqd(installTotal),
                        subtitle = "${installTasks.size} مهمة منجزة",
                        accent = c.amber,
                        icon = Icons.Default.Build,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "إجمالي الدلفري",
                        value = TaskUtils.formatIqd(deliveryTotal),
                        subtitle = "${deliveryTasks.size} مهمة منجزة",
                        accent = c.cyan,
                        icon = Icons.Default.LocalShipping,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Sub-tabs matching Screenshot 7
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InventorySubTab.entries.forEach { st ->
                    val count = when (st) {
                        InventorySubTab.STOCK -> uiState.inventory.size
                        InventorySubTab.REQUESTS -> uiState.materialRequests.count { it.status == "PENDING" }
                        InventorySubTab.CUSTODY -> activeCustody.size
                        InventorySubTab.SERVICE -> uiState.materialLogs.count { it.logType == "SERVICE_FEE" }
                        InventorySubTab.COLLECTED -> collectedTasks.size
                        InventorySubTab.ISSUED -> issuedLogs.size
                    }
                    FilterChipPill(
                        label = st.label,
                        count = count,
                        accent = c.blue,
                        isSelected = subTab == st,
                        onClick = { subTab = st }
                    )
                }
            }
        }

        when (subTab) {
            InventorySubTab.STOCK -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SnapInputField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = "بحث باسم المادة أو الوحدة...",
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                editingItem = null
                                itemName = ""
                                itemUnit = "قطعة"
                                itemQty = ""
                                itemPrice = ""
                                showItemDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.indigo),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_inventory_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("إضافة", color = Color.White)
                        }
                    }
                }
                if (filteredStock.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Inventory2,
                            title = "المخزن فارغ حالياً — لا توجد مواد مضافة",
                            subtitle = "اضغط على زر \"إضافة\" لتسجيل المواد وتحديد كمياتها وأسعارها بالدينار العراقي، ثم تسليمها للفنيين."
                        )
                    }
                } else {
                    items(filteredStock, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.surface,
                            border = BorderStroke(1.dp, c.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                                        Text(
                                            text = "الكمية: ${item.quantity} ${item.unit}  •  السعر: ${TaskUtils.formatIqd(item.unitPrice)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.textSecondary
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingItem = item
                                            itemName = item.name
                                            itemUnit = item.unit
                                            itemQty = item.quantity.toString()
                                            itemPrice = item.unitPrice.toString()
                                            showItemDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = c.blue, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteItem(item) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = c.rose, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "القيمة: ${TaskUtils.formatIqd(item.quantity * item.unitPrice)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.emerald
                                    )
                                    ActionSmallButton(
                                        label = "تسليم لفني",
                                        color = c.purple,
                                        icon = Icons.AutoMirrored.Filled.Send,
                                        onClick = {
                                            issueTargetItem = item
                                            issueQty = "1"
                                            issueServiceFee = ""
                                            issueSubscriber = ""
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            InventorySubTab.REQUESTS -> {
                item {
                    if (uiState.inventory.isNotEmpty()) {
                        ActionSmallButton(
                            label = "تسجيل طلب فني جديد",
                            color = c.indigo,
                            icon = Icons.Default.Add,
                            onClick = {
                                reqItem = uiState.inventory.firstOrNull()
                                reqTech = uiState.technicians.firstOrNull()
                                reqQty = "1"
                                reqNote = ""
                                showRequestDialog = true
                            }
                        )
                    }
                }
                if (uiState.materialRequests.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.SwapHoriz,
                            title = "لا توجد طلبات مواد من الفنيين حالياً"
                        )
                    }
                } else {
                    items(uiState.materialRequests, key = { it.id }) { req ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.surface,
                            border = BorderStroke(1.dp, c.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${req.itemName} × ${req.quantity}", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    val stColor = when (req.status) {
                                        "APPROVED" -> c.emerald
                                        "REJECTED" -> c.rose
                                        else -> c.amber
                                    }
                                    val stLabel = when (req.status) {
                                        "APPROVED" -> "مقبول"
                                        "REJECTED" -> "مرفوض"
                                        else -> "قيد الانتظار"
                                    }
                                    BadgePill(label = stLabel, color = stColor)
                                }
                                Text("الفني: ${req.techName} • ${TaskUtils.formatTimeAgoAr(req.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                if (req.status == "PENDING") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ActionSmallButton("موافقة وتسليم", c.emerald, Icons.Default.CheckCircle, onClick = { onHandleRequest(req, true) })
                                        ActionSmallButton("رفض", c.rose, Icons.Default.Close, onClick = { onHandleRequest(req, false) })
                                    }
                                }
                            }
                        }
                    }
                }
            }

            InventorySubTab.CUSTODY -> {
                if (activeCustody.isEmpty()) {
                    item {
                        EmptyStateCard(icon = Icons.Default.Group, title = "لا توجد مواد بعهدة الفنيين حالياً")
                    }
                } else {
                    items(activeCustody, key = { it.id }) { rec ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.surface,
                            border = BorderStroke(1.dp, c.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rec.itemName} (${rec.quantity} ${rec.unit})", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("بعهدة: ${rec.techName} • ${TaskUtils.formatIqd(rec.quantity * rec.unitPrice)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                ActionSmallButton(
                                    label = "إرجاع للمخزن",
                                    color = c.emerald,
                                    onClick = { onReturnCustody(rec) }
                                )
                            }
                        }
                    }
                }
            }

            InventorySubTab.SERVICE -> {
                val serviceLogs = uiState.materialLogs.filter { it.logType == "SERVICE_FEE" }
                if (serviceLogs.isEmpty()) {
                    item { EmptyStateCard(icon = Icons.Default.AccountBalanceWallet, title = "لا توجد مبالغ خدمة مواد مسجلة") }
                } else {
                    items(serviceLogs, key = { it.id }) { log ->
                        Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(log.itemName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("الفني: ${log.techName} ${if (log.subscriberName.isNotBlank()) "• ${log.subscriberName}" else ""}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Text(TaskUtils.formatIqd(log.amount), style = MaterialTheme.typography.labelLarge, color = c.emerald)
                            }
                        }
                    }
                }
            }

            InventorySubTab.COLLECTED -> {
                if (collectedTasks.isEmpty()) {
                    item { EmptyStateCard(icon = Icons.Default.Payments, title = "لا توجد مبالغ مستحصلة من المهام المنجزة بعد") }
                } else {
                    items(collectedTasks, key = { it.id }) { task ->
                        Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(task.subscriberName, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("${TaskType.fromKey(task.type).labelAr} • ${task.assignedTechName}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Text(TaskUtils.formatIqd(task.collectionAmount), style = MaterialTheme.typography.labelLarge, color = c.emerald)
                            }
                        }
                    }
                }
            }

            InventorySubTab.ISSUED -> {
                if (issuedLogs.isEmpty()) {
                    item { EmptyStateCard(icon = Icons.Default.SwapHoriz, title = "لا توجد مواد مصرفة مسجلة") }
                } else {
                    items(issuedLogs, key = { it.id }) { log ->
                        Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.border), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${log.itemName} × ${log.quantity}", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                    Text("إلى: ${log.techName} • ${TaskUtils.formatDateTime(log.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Text(TaskUtils.formatIqd(log.amount), style = MaterialTheme.typography.labelMedium, color = c.blue)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showItemDialog) {
        AlertDialog(
            onDismissRequest = { showItemDialog = false },
            containerColor = c.surface,
            title = { Text(if (editingItem == null) "إضافة مادة للمخزن" else "تعديل مادة", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapInputField(itemName, { itemName = it }, "اسم المادة (مثال: راوتر TP-Link)", label = "الاسم")
                    SnapInputField(itemUnit, { itemUnit = it }, "مثال: قطعة / متر / رول", label = "الوحدة")
                    SnapInputField(itemQty, { itemQty = it.filter(Char::isDigit) }, "0", label = "الكمية", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    SnapInputField(itemPrice, { itemPrice = it.filter(Char::isDigit) }, "0", label = "سعر الوحدة (د.ع)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (itemName.isNotBlank()) {
                        onSaveItem(
                            InventoryItemEntity(
                                id = editingItem?.id ?: 0L,
                                name = itemName.trim(),
                                unit = itemUnit.trim().ifBlank { "قطعة" },
                                quantity = itemQty.toIntOrNull() ?: 0,
                                unitPrice = itemPrice.toLongOrNull() ?: 0L
                            )
                        )
                        showItemDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showItemDialog = false }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }

    issueTargetItem?.let { item ->
        val techs = uiState.technicians.ifEmpty { uiState.staff }
        val activeTech = issueTech ?: techs.firstOrNull()
        AlertDialog(
            onDismissRequest = { issueTargetItem = null },
            containerColor = c.surface,
            title = { Text("تسليم «${item.name}» لفني", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeTech != null) {
                        SnapDropdownSelector(
                            selectedLabel = activeTech.name,
                            options = techs,
                            optionLabel = { it.name },
                            onSelect = { issueTech = it },
                            prefix = "الفني:"
                        )
                    }
                    SnapInputField(issueQty, { issueQty = it.filter(Char::isDigit) }, "1", label = "الكمية (المتاح ${item.quantity})", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    SnapInputField(issueServiceFee, { issueServiceFee = it.filter(Char::isDigit) }, "0", label = "رسوم خدمة المواد (اختياري د.ع)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    SnapInputField(issueSubscriber, { issueSubscriber = it }, "اسم المشترك (اختياري)", label = "المشترك")
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (activeTech != null) {
                        onIssueMaterial(
                            item,
                            activeTech,
                            issueQty.toIntOrNull() ?: 1,
                            issueServiceFee.toLongOrNull() ?: 0L,
                            issueSubscriber
                        )
                        issueTargetItem = null
                    }
                }) { Text("تأكيد التسليم") }
            },
            dismissButton = {
                TextButton(onClick = { issueTargetItem = null }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }

    if (showRequestDialog && reqItem != null && reqTech != null) {
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            containerColor = c.surface,
            title = { Text("طلب مادة للفني", color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapDropdownSelector(reqTech!!.name, uiState.technicians.ifEmpty { uiState.staff }, { it.name }, { reqTech = it }, prefix = "الفني:")
                    SnapDropdownSelector(reqItem!!.name, uiState.inventory, { "${it.name} (${it.quantity})" }, { reqItem = it }, prefix = "المادة:")
                    SnapInputField(reqQty, { reqQty = it.filter(Char::isDigit) }, "1", label = "الكمية", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    SnapInputField(reqNote, { reqNote = it }, "ملاحظة...", label = "سبب الطلب")
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateRequest(reqTech!!, reqItem!!, reqQty.toIntOrNull() ?: 1, reqNote)
                    showRequestDialog = false
                }) { Text("إرسال الطلب") }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = false }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }
}
