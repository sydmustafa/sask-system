package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.TechEvalStats
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SnapInputField
import com.example.ui.theme.LocalSnapColors
import java.util.Locale

@Composable
fun EvaluationScreen(
    uiState: SnapTaskUiState,
    onCloseWeekChampion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    var search by remember { mutableStateOf("") }

    val evals = uiState.techEvaluations
    val filtered = remember(evals, search) {
        evals.filter {
            search.isBlank() ||
                it.staff.name.contains(search, true) ||
                it.staff.specialty.contains(search, true)
        }
    }

    val bestThisWeek = evals.firstOrNull()?.takeIf { it.countedTasks > 0 }
    val mostWins = uiState.technicians.maxByOrNull { it.weeklyWins }?.takeIf { it.weeklyWins > 0 }
    val totalCountedThisWeek = evals.sumOf { it.countedTasks }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 4 KPI Cards matching Screenshot 5
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "أفضل فني هذا الأسبوع",
                        value = bestThisWeek?.staff?.name ?: "لا توجد نتائج",
                        subtitle = if (bestThisWeek != null) "${bestThisWeek.totalScore} / 100 نقطة" else "بانتظار مهام منجزة",
                        accent = c.amber,
                        icon = Icons.Default.MilitaryTech,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "أكثر فوزاً بالمركز الأول",
                        value = mostWins?.name ?: "لا يوجد سجل",
                        subtitle = if (mostWins != null) "${mostWins.weeklyWins} أسبوع" else "يُسجل تلقائياً بنهاية الأسبوع",
                        accent = c.orange,
                        icon = Icons.Default.WorkspacePremium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "الطلبات المحتسبة هذا الأسبوع",
                        value = "$totalCountedThisWeek طلب",
                        subtitle = "بمدة 5 دقائق فأكثر",
                        accent = c.emerald,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "الأسابيع المسجلة في السجل",
                        value = "${uiState.weeklyChampions.size} أسبوع",
                        subtitle = "${uiState.technicians.size} فني • المهلة ${uiState.settings.slaMinutes} دقيقة",
                        accent = c.indigo,
                        icon = Icons.Default.CalendarToday,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Weekly Banner Card matching Screenshot 5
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = c.amber, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تقييم الفنيين الأسبوعي (عدد الطلبات وسرعة الإنجاز)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text(
                                text = TaskUtils.currentWeekRangeLabel(),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.blue
                            )
                        }
                    }

                    Text(
                        text = "يبدأ التقييم من جديد كل يوم أحد ويُسجّل تلقائياً صاحب المركز الأول للأسبوع المنتهي. المهام أقل من 5 دقائق غير محتسبة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SnapInputField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = "بحث باسم الفني أو التخصص",
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )
                        ActionSmallButton(
                            label = "حفظ البطل",
                            color = c.amber,
                            icon = Icons.Default.EmojiEvents,
                            onClick = onCloseWeekChampion,
                            modifier = Modifier.testTag("record_champion_button")
                        )
                    }
                }
            }
        }

        // Evaluation Cards matching Screenshot 5
        itemsIndexed(filtered, key = { _, stat -> stat.staff.id }) { index, stat ->
            TechEvaluationCard(rank = index + 1, stat = stat)
        }

        // Weekly Champions Archive matching Screenshot 5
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = c.amber, modifier = Modifier.size(18.dp))
                            Text(
                                text = "سجل أبطال الأسابيع (المركز الأول)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                        }
                        BadgePill(label = "${uiState.weeklyChampions.size} سجل", color = c.indigo)
                    }

                    if (uiState.weeklyChampions.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = c.background.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "لا توجد أسابيع منتهية مسجلة بعد. فور انتهاء الأسبوع الحالي ودخول يوم الأحد سيتم تسجيل صاحب المركز الأول تلقائياً هنا.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        uiState.weeklyChampions.forEach { champ ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = c.background.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, c.amber.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(champ.techName, style = MaterialTheme.typography.titleSmall, color = c.amber)
                                        Text(champ.weekLabel, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${champ.totalScore} / 100", style = MaterialTheme.typography.labelLarge, color = c.emerald)
                                        Text("${champ.completedCount} طلب • ${champ.avgMinutes} د", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechEvaluationCard(rank: Int, stat: TechEvalStats) {
    val c = LocalSnapColors.current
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(c.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = c.amber
                        )
                    }
                    Column {
                        Text(stat.staff.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                        Text(stat.staff.specialty, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }

                BadgePill(
                    label = if (stat.countedTasks == 0) "بلا مهام محتسبة هذا الأسبوع" else "${stat.countedTasks} مهمة",
                    color = if (stat.countedTasks == 0) c.textMuted else c.emerald
                )
            }

            // Wins bar
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = c.background.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(16.dp))
                        Text("مجموع أسابيع المركز الأول", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Text("${stat.staff.weeklyWins} أسبوع", style = MaterialTheme.typography.labelMedium, color = c.textPrimary)
                }
            }

            // Star Rating & Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = if (stat.stars >= idx + 0.5f) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = null,
                            tint = if (stat.stars >= idx + 0.5f) c.amber else c.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", stat.stars)} / 5   •   ${stat.totalScore} / 100",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
            }

            // Count & Avg Speed tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = c.background.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = c.emerald, modifier = Modifier.size(14.dp))
                            Text("الطلبات المحتسبة", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                        }
                        Text("${stat.countedTasks} طلب", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = c.background.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = c.blue, modifier = Modifier.size(14.dp))
                            Text("متوسط سرعة الإنجاز", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                        }
                        Text(
                            if (stat.avgMinutes > 0) "${stat.avgMinutes} د" else "-",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.textPrimary
                        )
                    }
                }
            }

            // Progress Bars
            EvalProgressBar(label = "نقاط عدد الطلبات المنجزة", points = stat.countPoints, color = c.emerald)
            EvalProgressBar(label = "نقاط سرعة الإنجاز", points = stat.speedPoints, color = c.blue)

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = c.amber, modifier = Modifier.size(14.dp))
                    Text(
                        text = "أسرع إنجاز: ${if (stat.fastestMinutes > 0) "${stat.fastestMinutes} د" else "-"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary
                    )
                }
                Text(
                    text = "ضمن المهلة: ${stat.withinSlaPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary
                )
            }
        }
    }
}

@Composable
private fun EvalProgressBar(label: String, points: Int, color: Color) {
    val c = LocalSnapColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
            Text("$points / 50", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
        }
        LinearProgressIndicator(
            progress = { (points / 50f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = c.surfaceElevated
        )
    }
}
