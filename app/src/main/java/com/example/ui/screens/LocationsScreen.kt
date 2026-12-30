package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SnapInputField
import com.example.ui.theme.LocalSnapColors

private enum class StaffMapFilter(val label: String) {
    ALL("الكل"),
    TECHS("الفنيون"),
    ADMINS("المسؤولون")
}

@Composable
fun LocationsScreen(
    uiState: SnapTaskUiState,
    onUpdateStaffLocation: (StaffEntity, Double, Double) -> Unit,
    onUpdateLocationWindow: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current

    var isSatellite by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var staffFilter by remember { mutableStateOf(StaffMapFilter.ALL) }
    var search by remember { mutableStateOf("") }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var windowMinDraft by remember(uiState.settings.activeLocationWindowMin) {
        mutableStateOf(uiState.settings.activeLocationWindowMin.toString())
    }
    var gpsStatusHint by remember { mutableStateOf<String?>(null) }

    val windowMillis = uiState.settings.activeLocationWindowMin * 60_000L
    val now = System.currentTimeMillis()
    val activeStaff = uiState.staff.filter { s ->
        s.latitude != null && s.longitude != null && s.lastLocationUpdate != null && (now - s.lastLocationUpdate) <= windowMillis
    }
    val hiddenStaff = uiState.staff.size - activeStaff.size
    val activeAdmins = activeStaff.count { it.role != StaffRole.TECHNICIAN.key }
    val totalAdmins = uiState.staff.count { it.role != StaffRole.TECHNICIAN.key }

    val filteredList = remember(uiState.staff, staffFilter, search) {
        uiState.staff.filter { s ->
            val matchFilter = when (staffFilter) {
                StaffMapFilter.ALL -> true
                StaffMapFilter.TECHS -> s.role == StaffRole.TECHNICIAN.key
                StaffMapFilter.ADMINS -> s.role != StaffRole.TECHNICIAN.key
            }
            val matchSearch = search.isBlank() || s.name.contains(search, true) || s.phone.contains(search, true)
            matchFilter && matchSearch
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLastKnownLocation(context)?.let { (lat, lon) ->
                onUpdateStaffLocation(uiState.activeUser, lat, lon)
                gpsStatusHint = "تم تحديث موقعك الحالي بنجاح"
            } ?: run {
                gpsStatusHint = "تعذّر الحصول على إشارة GPS حالياً — فعّل الموقع ثم أعد المحاولة"
            }
        } else {
            gpsStatusHint = "تم رفض إذن الموقع"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card matching Screenshot 8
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
                                .background(c.emerald.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = c.emerald, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "موقع الفنيين والمشرفين",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text(
                                text = "تظهر فقط المواقع المحدثة خلال آخر ${uiState.settings.activeLocationWindowMin} دقيقة",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MapStatTile("مواقع نشطة الآن", "${activeStaff.size}/${uiState.staff.size}", c.emerald, Modifier.weight(1f))
                        MapStatTile("مخفي (دون موقع حديث)", "$hiddenStaff", c.textSecondary, Modifier.weight(1f))
                        MapStatTile("المشرفون النشطون", "$activeAdmins/$totalAdmins", c.purple, Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionSmallButton(
                            label = "مشاركة موقعي الحالي (GPS)",
                            color = c.emerald,
                            icon = Icons.Default.MyLocation,
                            onClick = {
                                val fineOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarseOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fineOk || coarseOk) {
                                    fetchLastKnownLocation(context)?.let { (lat, lon) ->
                                        onUpdateStaffLocation(uiState.activeUser, lat, lon)
                                        gpsStatusHint = "تم تحديث موقعك الحالي بنجاح"
                                    } ?: run {
                                        gpsStatusHint = "تعذّر الحصول على إشارة GPS حالياً"
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    )
                                }
                            },
                            modifier = Modifier.testTag("share_gps_button")
                        )
                        ActionSmallButton(
                            label = "إعدادات",
                            color = c.textPrimary,
                            icon = Icons.Default.Settings,
                            onClick = { showSettingsDialog = true }
                        )
                    }
                    if (gpsStatusHint != null) {
                        Text(gpsStatusHint!!, style = MaterialTheme.typography.labelSmall, color = c.amber)
                    }
                }
            }
        }

        // Map Card matching Screenshot 8
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Legend & Satellite toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ActionSmallButton(
                            label = if (isSatellite) "عرض الخريطة" else "عرض القمر الصناعي",
                            color = c.blue,
                            icon = Icons.Default.Layers,
                            onClick = { isSatellite = !isSatellite },
                            modifier = Modifier.testTag("toggle_satellite_button")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            LegendDot("صيانة", c.purple)
                            LegendDot("حسابات", c.cyan)
                            LegendDot("فني نشط", c.emerald)
                        }
                    }

                    // Interactive Stylized Iraq/Baghdad Map Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, c.border, RoundedCornerShape(12.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    panOffset = Offset(
                                        (panOffset.x + dragAmount.x).coerceIn(-180f, 180f),
                                        (panOffset.y + dragAmount.y).coerceIn(-120f, 120f)
                                    )
                                }
                            }
                    ) {
                        IraqStylizedMapCanvas(
                            isSatellite = isSatellite,
                            zoom = zoom,
                            pan = panOffset,
                            activeStaff = activeStaff,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Zoom Controls
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.92f)
                            ) {
                                Column {
                                    IconButton(onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.5f) }) {
                                        Icon(Icons.Default.Add, contentDescription = "تكبير", tint = Color(0xFF0F172A), modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { zoom = (zoom - 0.25f).coerceAtLeast(0.75f) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "تصغير", tint = Color(0xFF0F172A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        // Map attribution badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "بغداد • العراق (${activeStaff.size} نشط)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Staff list panel matching Screenshot 8
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الفنيون والمشرفون (${uiState.staff.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StaffMapFilter.entries.forEach { sf ->
                            val cnt = when (sf) {
                                StaffMapFilter.ALL -> uiState.staff.size
                                StaffMapFilter.TECHS -> uiState.technicians.size
                                StaffMapFilter.ADMINS -> totalAdmins
                            }
                            FilterChipPill(
                                label = sf.label,
                                count = cnt,
                                accent = c.blue,
                                isSelected = staffFilter == sf,
                                onClick = { staffFilter = sf }
                            )
                        }
                    }
                    SnapInputField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "بحث بالاسم أو الرقم...",
                        leadingIcon = Icons.Default.Search
                    )
                }
            }
        }

        items(filteredList, key = { it.id }) { member ->
            val isOnline = member.latitude != null && member.lastLocationUpdate != null &&
                (now - member.lastLocationUpdate) <= windowMillis
            val roleColor = when (StaffRole.fromKey(member.role)) {
                StaffRole.MAINTENANCE_ADMIN -> c.purple
                StaffRole.ACCOUNTS_ADMIN -> c.cyan
                StaffRole.MANAGER -> c.amber
                StaffRole.TECHNICIAN -> c.emerald
            }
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
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                            BadgePill(label = StaffRole.fromKey(member.role).labelAr, color = roleColor)
                        }
                        Text(member.phone, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        Text(
                            text = if (isOnline) "محدّث ${TaskUtils.formatTimeAgoAr(member.lastLocationUpdate)}"
                            else "بانتظار تحديث الموقع",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOnline) c.emerald else c.textMuted
                        )
                    }
                    BadgePill(
                        label = if (isOnline) "نشط" else "مخفي",
                        color = if (isOnline) c.emerald else c.textMuted
                    )
                }
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = c.surface,
            title = { Text("إعدادات تتبع المواقع", color = c.textPrimary) },
            text = {
                SnapInputField(
                    value = windowMinDraft,
                    onValueChange = { windowMinDraft = it.filter(Char::isDigit) },
                    placeholder = "15",
                    label = "مدة بقاء الموقع ظاهراً (بالدقائق)"
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = windowMinDraft.toIntOrNull()?.coerceIn(1, 240) ?: 15
                    onUpdateLocationWindow(v)
                    showSettingsDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("إلغاء", color = c.textSecondary) }
            }
        )
    }
}

@Composable
private fun MapStatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val c = LocalSnapColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalSnapColors.current.textSecondary)
    }
}

@Composable
private fun IraqStylizedMapCanvas(
    isSatellite: Boolean,
    zoom: Float,
    pan: Offset,
    activeStaff: List<StaffEntity>,
    modifier: Modifier = Modifier
) {
    val bgTop = if (isSatellite) Color(0xFF142A1E) else Color(0xFFF6EFE2)
    val bgBottom = if (isSatellite) Color(0xFF1E3220) else Color(0xFFEDE2CE)
    val roadColor = if (isSatellite) Color(0xFF94A3B8).copy(alpha = 0.5f) else Color(0xFFE58C6F)
    val riverColor = if (isSatellite) Color(0xFF0EA5E9).copy(alpha = 0.7f) else Color(0xFF7EC8E3)
    val gridColor = if (isSatellite) Color.White.copy(alpha = 0.08f) else Color(0xFF94A3B8).copy(alpha = 0.18f)

    Canvas(modifier = modifier) {
        drawRect(Brush.linearGradient(listOf(bgTop, bgBottom)))
        val cx = size.width / 2f + pan.x
        val cy = size.height / 2f + pan.y

        // Grid lines
        val step = 48f * zoom
        var gx = cx % step
        while (gx < size.width) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
            gx += step
        }
        var gy = cy % step
        while (gy < size.height) {
            drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
            gy += step
        }

        // Tigris River curve (centered around Baghdad)
        val tigris = Path().apply {
            moveTo(cx - 80f * zoom, 0f)
            cubicTo(
                cx - 30f * zoom, cy - 60f * zoom,
                cx + 20f * zoom, cy + 10f * zoom,
                cx + 120f * zoom, size.height
            )
        }
        drawPath(tigris, color = riverColor, style = Stroke(width = 7f * zoom))

        // Euphrates curve
        val euphrates = Path().apply {
            moveTo(0f, cy - 40f * zoom)
            cubicTo(
                cx - 100f * zoom, cy + 10f * zoom,
                cx - 40f * zoom, cy + 90f * zoom,
                cx + 70f * zoom, size.height
            )
        }
        drawPath(euphrates, color = riverColor, style = Stroke(width = 5f * zoom))

        // Main highway arteries radiating from Baghdad hub
        drawLine(roadColor, Offset(cx, cy), Offset(cx - 190f * zoom, cy - 90f * zoom), strokeWidth = 3f * zoom)
        drawLine(roadColor, Offset(cx, cy), Offset(cx + 180f * zoom, cy - 70f * zoom), strokeWidth = 3f * zoom)
        drawLine(roadColor, Offset(cx, cy), Offset(cx - 60f * zoom, cy + 150f * zoom), strokeWidth = 3f * zoom)
        drawLine(roadColor, Offset(cx, cy), Offset(cx + 150f * zoom, cy + 110f * zoom), strokeWidth = 3f * zoom)
        drawCircle(color = Color(0xFFF59E0B).copy(alpha = 0.25f), radius = 34f * zoom, center = Offset(cx, cy))
        drawCircle(color = Color(0xFFE58C6F), radius = 8f * zoom, center = Offset(cx, cy))

        // Active staff pins (mapped around Baghdad 33.3152 N, 44.3661 E)
        activeStaff.forEach { member ->
            val lat = member.latitude ?: return@forEach
            val lon = member.longitude ?: return@forEach
            val dx = ((lon - 44.3661) * 420.0).toFloat().coerceIn(-160f, 160f) * zoom
            val dy = ((33.3152 - lat) * 420.0).toFloat().coerceIn(-105f, 105f) * zoom
            val pinColor = when (StaffRole.fromKey(member.role)) {
                StaffRole.MAINTENANCE_ADMIN -> Color(0xFFA855F7)
                StaffRole.ACCOUNTS_ADMIN -> Color(0xFF06B6D4)
                else -> Color(0xFF10B981)
            }
            val pos = Offset(cx + dx, cy + dy)
            drawCircle(color = pinColor.copy(alpha = 0.3f), radius = 18f, center = pos)
            drawCircle(color = Color.White, radius = 9f, center = pos)
            drawCircle(color = pinColor, radius = 6.5f, center = pos)
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocation(context: Context): Pair<Double, Double>? {
    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        val best = listOfNotNull(gps, net).maxByOrNull { it.time } ?: return null
        best.latitude to best.longitude
    }.getOrNull()
}
