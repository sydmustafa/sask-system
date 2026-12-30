package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.QuizBank
import com.example.data.StaffEntity
import com.example.data.TaskUtils
import com.example.ui.SnapTaskUiState
import com.example.ui.components.ActionSmallButton
import com.example.ui.components.BadgePill
import com.example.ui.components.FilterChipPill
import com.example.ui.components.KpiStatCard
import com.example.ui.components.SnapDropdownSelector
import com.example.ui.components.SnapInputField
import com.example.ui.theme.LocalSnapColors

private enum class QuizSort(val label: String) {
    HIGHEST("أعلى نقاط"),
    TOTAL("مجموع النقاط"),
    ACCURACY("نسبة الدقة")
}

@Composable
fun QuizzesScreen(
    uiState: SnapTaskUiState,
    onRecordAttempt: (StaffEntity, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    var sort by remember { mutableStateOf(QuizSort.HIGHEST) }
    var search by remember { mutableStateOf("") }
    val expandedHistory = remember { mutableStateMapOf<Long, Boolean>() }

    // Active quiz session state
    var showQuizDialog by remember { mutableStateOf(false) }
    var selectedQuizTech by remember(uiState.technicians) { mutableStateOf(uiState.technicians.firstOrNull()) }
    var questionIdx by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }

    val techRows = remember(uiState.technicians, uiState.quizAttempts, sort, search) {
        val base = uiState.technicians.map { tech ->
            val attempts = uiState.quizAttempts.filter { it.techId == tech.id }
            Triple(
                tech,
                attempts,
                Triple(
                    attempts.maxOfOrNull { it.score } ?: 0,
                    attempts.sumOf { it.score },
                    attempts.maxOfOrNull { it.accuracyPercent } ?: 0
                )
            )
        }.filter { (tech, _, _) ->
            search.isBlank() || tech.name.contains(search, true) || tech.specialty.contains(search, true)
        }
        when (sort) {
            QuizSort.HIGHEST -> base.sortedByDescending { it.third.first }
            QuizSort.TOTAL -> base.sortedByDescending { it.third.second }
            QuizSort.ACCURACY -> base.sortedByDescending { it.third.third }
        }
    }

    val topScorer = techRows.firstOrNull { it.second.isNotEmpty() }
    val testedCount = uiState.technicians.count { t -> uiState.quizAttempts.any { it.techId == t.id } }
    val avgAccuracy = if (uiState.quizAttempts.isEmpty()) 0
    else uiState.quizAttempts.map { it.accuracyPercent }.average().toInt()

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 4 KPI Cards matching Screenshot 9
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "الأول في اختبارات الفنيين",
                        value = topScorer?.first?.name ?: "لا توجد نتائج",
                        subtitle = if (topScorer != null) "${topScorer.third.first} نقطة" else "بانتظار أول اختبار",
                        accent = c.amber,
                        icon = Icons.Default.EmojiEvents,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "الفنيون المختبرون",
                        value = "$testedCount من ${uiState.technicians.size}",
                        subtitle = "مشاركة الفريق",
                        accent = c.blue,
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiStatCard(
                        title = "إجمالي الاختبارات المنجزة",
                        value = "${uiState.quizAttempts.size} محاولة",
                        subtitle = "مسجلة وموثقة بالنظام",
                        accent = c.emerald,
                        icon = Icons.Default.School,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "متوسط الدقة العام",
                        value = "$avgAccuracy%",
                        subtitle = "متوسط إجابات الفنيين الصحيحة",
                        accent = c.purple,
                        icon = Icons.Default.WorkspacePremium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Ranking Header Card matching Screenshot 9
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
                    Text(
                        text = "ترتيب الفنيين حسب أفضل النقاط في اختبارات الشبكات والإنترنت",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary
                    )
                    Text(
                        text = "يظهر هذا الترتيب للمدير ومسؤولي الصيانات والحسابات فقط لمتابعة المستوى الفني في مشاكل الراوتر والأونيو والكيبل الضوئي والدخوليات.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuizSort.entries.forEach { s ->
                            FilterChipPill(
                                label = s.label,
                                accent = c.blue,
                                isSelected = sort == s,
                                onClick = { sort = s }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SnapInputField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = "بحث باسم الفني...",
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                questionIdx = 0
                                correctCount = 0
                                selectedAnswer = null
                                showQuizDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.indigo),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("start_quiz_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("اختبار", color = Color.White)
                        }
                    }
                }
            }
        }

        // Ranking rows
        itemsIndexed(techRows, key = { _, row -> row.first.id }) { idx, (tech, attempts, metrics) ->
            val (bestScore, totalScore, bestAcc) = metrics
            val isExpanded = expandedHistory[tech.id] == true
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, color = c.amber)
                            }
                            Column {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(tech.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                                    if (attempts.isEmpty()) {
                                        Text("• لم يُختبر بعد", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                    }
                                }
                                Text(tech.specialty, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                        }
                        ActionSmallButton(
                            label = "السجل",
                            color = c.textSecondary,
                            icon = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            onClick = { expandedHistory[tech.id] = !isExpanded }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        QuizMetricCell("أفضل نقاط", "$bestScore", c.blue)
                        QuizMetricCell("مجموع النقاط", "$totalScore", c.textPrimary)
                        QuizMetricCell("أعلى دقة", "$bestAcc%", c.emerald)
                        QuizMetricCell("المحاولات", "${attempts.size}", c.amber)
                    }

                    if (isExpanded) {
                        if (attempts.isEmpty()) {
                            Text(
                                text = "لا توجد محاولات اختبار مسجلة لهذا الفني بعد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                attempts.forEach { a ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = c.background.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(TaskUtils.formatDateTime(a.createdAt), style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                                            Text("${a.score} نقطة • ${a.accuracyPercent}%", style = MaterialTheme.typography.labelSmall, color = c.emerald)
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

    if (showQuizDialog) {
        val questions = QuizBank.questions
        val q = questions[questionIdx]
        val techs = uiState.technicians.ifEmpty { uiState.staff }
        val activeTech = selectedQuizTech ?: techs.firstOrNull()

        AlertDialog(
            onDismissRequest = { showQuizDialog = false },
            containerColor = c.surface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("اختبار الشبكات (${questionIdx + 1}/${questions.size})", color = c.textPrimary, style = MaterialTheme.typography.titleSmall)
                    BadgePill(label = q.category, color = c.cyan)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (questionIdx == 0 && activeTech != null) {
                        SnapDropdownSelector(
                            selectedLabel = activeTech.name,
                            options = techs,
                            optionLabel = { it.name },
                            onSelect = { selectedQuizTech = it },
                            prefix = "الفني:"
                        )
                    }
                    Text(q.question, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                    q.options.forEachIndexed { optIdx, optText ->
                        val isSelected = selectedAnswer == optIdx
                        Surface(
                            onClick = { selectedAnswer = optIdx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) c.indigo.copy(alpha = 0.22f) else c.background.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, if (isSelected) c.blue else c.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) c.blue else c.textPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = selectedAnswer != null && activeTech != null,
                    onClick = {
                        val updatedCorrect = if (selectedAnswer == q.correctIndex) correctCount + 1 else correctCount
                        if (questionIdx < questions.lastIndex) {
                            correctCount = updatedCorrect
                            questionIdx++
                            selectedAnswer = null
                        } else {
                            onRecordAttempt(activeTech!!, updatedCorrect, questions.size)
                            showQuizDialog = false
                        }
                    },
                    modifier = Modifier.testTag("quiz_next_button")
                ) {
                    Text(if (questionIdx < questions.lastIndex) "التالي" else "إنهاء وحفظ النتيجة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuizDialog = false }) {
                    Text("إلغاء", color = c.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun QuizMetricCell(label: String, value: String, color: Color) {
    val c = LocalSnapColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
    }
}
