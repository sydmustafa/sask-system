package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularConnectedNoInternet0Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppTab
import com.example.data.ReviewStatus
import com.example.data.StaffRole
import com.example.data.TaskEntity
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.ui.SettingsSection
import com.example.ui.theme.LocalSnapColors

fun tabIcon(tab: AppTab): ImageVector = when (tab) {
    AppTab.SEND -> Icons.AutoMirrored.Filled.Send
    AppTab.BOARD -> Icons.Default.Assignment
    AppTab.MONITORING -> Icons.Default.MonitorHeart
    AppTab.REVIEW -> Icons.Default.FactCheck
    AppTab.EVALUATION -> Icons.Default.EmojiEvents
    AppTab.QUIZZES -> Icons.Default.School
    AppTab.INVENTORY -> Icons.Default.Inventory2
    AppTab.LOCATIONS -> Icons.Default.LocationOn
    AppTab.ACTIVATIONS -> Icons.Default.Bolt
    AppTab.ARCHIVE -> Icons.Default.Archive
}

@Composable
fun taskTypeColor(type: TaskType): Color {
    val c = LocalSnapColors.current
    return when (type) {
        TaskType.MAINTENANCE -> c.blue
        TaskType.INSTALL -> c.emerald
        TaskType.WEAK_SIGNAL -> c.yellow
        TaskType.DELIVERY -> c.cyan
        TaskType.OTHER -> c.purple
    }
}

fun taskTypeIcon(type: TaskType): ImageVector = when (type) {
    TaskType.MAINTENANCE -> Icons.Default.Build
    TaskType.INSTALL -> Icons.Default.AddCircleOutline
    TaskType.WEAK_SIGNAL -> Icons.Default.Assessment
    TaskType.DELIVERY -> Icons.Default.LocalShipping
    TaskType.OTHER -> Icons.Default.HelpOutline
}

@Composable
fun taskStatusColor(status: TaskStatus): Color {
    val c = LocalSnapColors.current
    return when (status) {
        TaskStatus.READY -> c.indigo
        TaskStatus.PENDING -> c.amber
        TaskStatus.IN_PROGRESS -> c.blue
        TaskStatus.PAUSED -> c.yellow
        TaskStatus.ON_HOLD -> c.orange
        TaskStatus.CLOSED -> c.rose
        TaskStatus.COMPLETED -> c.emerald
    }
}

@Composable
fun SnapTaskHeader(
    orgName: String,
    daysLeft: Int,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenAccount: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = c.surface,
        border = BorderStroke(1.dp, c.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand + WiFi badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(c.blue, c.indigo))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "شعار SnapTask",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "SnapTask",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = orgName,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.amber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action chips
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Subscription badge
                Surface(
                    color = c.amber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, c.amber.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = c.amber,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "متبقي $daysLeft يوم",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.amber,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.testTag("header_account_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(c.amber.copy(alpha = 0.16f))
                            .border(1.dp, c.amber.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "حسابي",
                            tint = c.amber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("header_theme_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(c.surfaceElevated)
                            .border(1.dp, c.border, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDark) "نهاري" else "ليلي",
                            tint = c.yellow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("header_logout_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(c.rose.copy(alpha = 0.14f))
                            .border(1.dp, c.rose.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "خروج",
                            tint = c.rose,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SnapTaskNavBar(
    tabs: List<AppTab>,
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onSelectSettings: (SettingsSection) -> Unit,
    staffCount: Int,
    useGridOnCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    var showSettingsMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = c.background,
        border = BorderStroke(1.dp, c.border.copy(alpha = 0.6f))
    ) {
        if (useGridOnCompact) {
            // Matches Screenshot 4 mobile multi-row quick navigation grid
            val allItems = tabs.chunked(4)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                allItems.forEachIndexed { rowIdx, rowTabs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowTabs.forEach { tab ->
                            val isSelected = tab == selectedTab
                            NavGridTile(
                                label = tab.shortTitleAr,
                                icon = tabIcon(tab),
                                isSelected = isSelected,
                                onClick = { onSelectTab(tab) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nav_tab_${tab.key}")
                            )
                        }
                        if (rowIdx == allItems.lastIndex) {
                            Box(modifier = Modifier.weight(1f)) {
                                NavGridTile(
                                    label = "الإعدادات",
                                    icon = Icons.Default.Settings,
                                    isSelected = showSettingsMenu,
                                    accentColor = c.blue,
                                    onClick = { showSettingsMenu = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("nav_settings_button")
                                )
                                SettingsDropdownMenu(
                                    expanded = showSettingsMenu,
                                    staffCount = staffCount,
                                    onDismiss = { showSettingsMenu = false },
                                    onSelect = {
                                        showSettingsMenu = false
                                        onSelectSettings(it)
                                    }
                                )
                            }
                            val remainder = 4 - (rowTabs.size + 1)
                            repeat(remainder.coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        } else if (rowTabs.size < 4) {
                            repeat(4 - rowTabs.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            // Horizontal scrollable bar matching Screenshot 1 desktop/tablet bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) c.indigo else Color.Transparent,
                        border = if (isSelected) null else BorderStroke(1.dp, Color.Transparent),
                        modifier = Modifier.testTag("nav_tab_${tab.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tabIcon(tab),
                                contentDescription = tab.titleAr,
                                tint = if (isSelected) Color.White else c.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else c.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box {
                    Surface(
                        onClick = { showSettingsMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        color = c.surfaceElevated,
                        border = BorderStroke(1.dp, c.border),
                        modifier = Modifier.testTag("nav_settings_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "الإعدادات",
                                tint = c.blue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "الإعدادات",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.textPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = c.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    SettingsDropdownMenu(
                        expanded = showSettingsMenu,
                        staffCount = staffCount,
                        onDismiss = { showSettingsMenu = false },
                        onSelect = {
                            showSettingsMenu = false
                            onSelectSettings(it)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavGridTile(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val c = LocalSnapColors.current
    val fg = when {
        isSelected -> Color.White
        accentColor != null -> accentColor
        else -> c.textSecondary
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (isSelected) c.blue else c.surface,
        border = BorderStroke(1.dp, if (isSelected) c.blue else c.border.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SettingsDropdownMenu(
    expanded: Boolean,
    staffCount: Int,
    onDismiss: () -> Unit,
    onSelect: (SettingsSection) -> Unit
) {
    val c = LocalSnapColors.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = c.surfaceElevated,
        modifier = Modifier
            .width(280.dp)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
    ) {
        Text(
            text = "الإعدادات والإدارة",
            style = MaterialTheme.typography.labelMedium,
            color = c.textMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        SettingsSection.entries.forEach { section ->
            val (icon, tint) = when (section) {
                SettingsSection.ACCOUNTS -> Icons.Default.Group to c.indigo
                SettingsSection.WHATSAPP -> Icons.Default.Message to c.emerald
                SettingsSection.DEDUCTIONS -> Icons.Default.AccountBalanceWallet to c.rose
                SettingsSection.CARD_ORDER -> Icons.Default.Dashboard to c.purple
            }
            DropdownMenuItem(
                text = {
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
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = section.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.textPrimary
                                    )
                                    if (section == SettingsSection.ACCOUNTS) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(c.indigo.copy(alpha = 0.25f))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "$staffCount",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = c.blue
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = section.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                onClick = { onSelect(section) },
                modifier = Modifier.testTag("settings_item_${section.name.lowercase()}")
            )
        }
    }
}

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val c = LocalSnapColors.current
    val bgColor = if (isHighlighted) accent else c.surface
    val borderColor = if (isHighlighted) accent else c.border
    val titleColor = if (isHighlighted) Color(0xFF0F172A) else accent
    val valueColor = if (isHighlighted) Color(0xFF0F172A) else c.textPrimary
    val subColor = if (isHighlighted) Color(0xFF1E293B) else c.textSecondary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = valueColor,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isHighlighted) Color.Black.copy(alpha = 0.12f) else accent.copy(alpha = 0.15f))
                    .border(
                        1.dp,
                        if (isHighlighted) Color.Black.copy(alpha = 0.1f) else accent.copy(alpha = 0.3f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isHighlighted) Color(0xFF0F172A) else accent,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun FilterChipPill(
    label: String,
    count: Int? = null,
    accent: Color,
    isSelected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) accent else c.surface,
        border = BorderStroke(1.dp, if (isSelected) accent else accent.copy(alpha = 0.4f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) Color.White else accent,
                maxLines = 1
            )
            if (count != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.Black.copy(alpha = 0.22f) else accent.copy(alpha = 0.18f)
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else accent
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = c.textMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    color = c.indigo,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SnapInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    accentBorder: Color? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    requiredMark: Boolean = false
) {
    val c = LocalSnapColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentBorder ?: c.textPrimary
                )
                if (requiredMark) {
                    Text("*", color = c.rose, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textMuted
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = accentBorder ?: c.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = c.background.copy(alpha = 0.7f),
                unfocusedContainerColor = c.background.copy(alpha = 0.55f),
                focusedBorderColor = accentBorder ?: c.blue,
                unfocusedBorderColor = accentBorder?.copy(alpha = 0.45f) ?: c.border,
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary,
                cursorColor = c.blue
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun <T> SnapDropdownSelector(
    selectedLabel: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    prefix: String? = null
) {
    val c = LocalSnapColors.current
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(10.dp),
            color = c.background.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (prefix != null) "$prefix $selectedLabel" else selectedLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "فتح القائمة",
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = c.surfaceElevated
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textPrimary
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: TaskEntity,
    modifier: Modifier = Modifier,
    onCall: (() -> Unit)? = null,
    onWhatsApp: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    actions: @Composable (() -> Unit)? = null
) {
    val c = LocalSnapColors.current
    val type = TaskType.fromKey(task.type)
    val status = TaskStatus.fromKey(task.status)
    val typeColor = taskTypeColor(type)
    val statusColor = taskStatusColor(status)
    val roleLabel = StaffRole.fromKey(task.senderRole).labelAr

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgePill(label = type.labelAr, color = typeColor, icon = taskTypeIcon(type))
                    BadgePill(label = status.labelAr, color = statusColor)
                }
                Text(
                    text = task.taskNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }

            // Subscriber & details
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = task.subscriberName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.cyan
                    )
                    if (task.username.isNotBlank()) {
                        Text(
                            text = "@${task.username}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.blue
                        )
                    }
                    if (task.collectionAmount > 0L) {
                        Text(
                            text = TaskUtils.formatIqd(task.collectionAmount),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.emerald
                        )
                    }
                }
            }

            if (task.notes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = c.background.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Review status badge if relevant
            if (task.reviewStatus != ReviewStatus.NONE.key) {
                val rs = ReviewStatus.fromKey(task.reviewStatus)
                val rsColor = when (rs) {
                    ReviewStatus.PENDING_REVIEW -> c.amber
                    ReviewStatus.APPROVED -> c.cyan
                    ReviewStatus.REJECTED_NOTE -> c.rose
                    ReviewStatus.NONE -> c.textMuted
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgePill(label = rs.labelAr, color = rsColor)
                    if (task.reviewNote.isNotBlank()) {
                        Text(
                            text = task.reviewNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = rsColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Meta footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (task.assignedTechName.isNotBlank()) "الفني: ${task.assignedTechName}" else "متاحة للجميع",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (task.assignedTechName.isNotBlank()) c.amber else c.emerald
                    )
                    Text(
                        text = "المرسل: ${task.senderName} ($roleLabel) • ${TaskUtils.formatTimeAgoAr(task.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onCall != null) {
                        IconButton(onClick = onCall) {
                            Icon(Icons.Default.Phone, contentDescription = "اتصال", tint = c.cyan, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (onWhatsApp != null) {
                        IconButton(onClick = onWhatsApp) {
                            Icon(Icons.Default.Message, contentDescription = "واتساب", tint = c.emerald, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = c.rose, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (actions != null) {
                actions()
            }
        }
    }
}

@Composable
fun BadgePill(
    label: String,
    color: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(7.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun ActionSmallButton(
    label: String,
    color: Color,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusIconFor(status: TaskStatus): ImageVector = when (status) {
    TaskStatus.READY -> Icons.Default.Assignment
    TaskStatus.PENDING -> Icons.Default.Schedule
    TaskStatus.IN_PROGRESS -> Icons.Default.PlayArrow
    TaskStatus.PAUSED -> Icons.Default.Schedule
    TaskStatus.ON_HOLD -> Icons.Default.PauseCircleOutline
    TaskStatus.CLOSED -> Icons.Default.Close
    TaskStatus.COMPLETED -> Icons.Default.CheckCircle
}
