package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ParsedTaskFields(
    val subscriberName: String? = null,
    val username: String? = null,
    val phone: String? = null,
    val amount: Long? = null,
    val type: TaskType? = null
)

object TaskUtils {
    private val phoneRegex = Regex("""(?:\+?964|0)?(7[3-9]\d{8})""")
    private val usernameRegex = Regex("""(?:@|يوزر\s*[:：]?\s*|user(?:name)?\s*[:：]?\s*)([a-zA-Z0-9._-]{3,32})""", RegexOption.IGNORE_CASE)
    private val nameLabelRegex = Regex("""(?:اسم\s*المشترك|الاسم|المشترك|الزبون)\s*[:：]\s*([^\n\r,،|]+)""")
    private val amountRegex = Regex("""(?:مبلغ|التحصيل|السعر|المبلغ)\s*[:：]?\s*([0-9,،]+)""")

    fun parsePastedTaskText(text: String): ParsedTaskFields {
        if (text.isBlank()) return ParsedTaskFields()

        val cleanedDigits = normalizeArabicDigits(text)

        val phoneMatch = phoneRegex.find(cleanedDigits.replace(Regex("""[\s-]"""), ""))
        val phone = phoneMatch?.groupValues?.getOrNull(1)?.let { "0$it" }

        val username = usernameRegex.find(cleanedDigits)?.groupValues?.getOrNull(1)?.trim()

        val name = nameLabelRegex.find(text)?.groupValues?.getOrNull(1)?.trim()
            ?.takeIf { it.length >= 2 }

        val amountStr = amountRegex.find(cleanedDigits)?.groupValues?.getOrNull(1)
            ?.replace(",", "")?.replace("،", "")
        val amount = amountStr?.toLongOrNull()

        val type = when {
            text.contains("تنصيب") || text.contains("جديد") || text.contains("تركيب") -> TaskType.INSTALL
            text.contains("ضعف") || text.contains("بطء") || text.contains("تقطيع") || text.contains("إشارة") -> TaskType.WEAK_SIGNAL
            text.contains("دلفري") || text.contains("توصيل") || text.contains("راوتر") -> TaskType.DELIVERY
            text.contains("صيانة") || text.contains("عطل") || text.contains("مقطوع") || text.contains("LOS", ignoreCase = true) -> TaskType.MAINTENANCE
            text.contains("مشكلة") || text.contains("اخرى") || text.contains("أخرى") -> TaskType.OTHER
            else -> null
        }

        return ParsedTaskFields(
            subscriberName = name,
            username = username,
            phone = phone,
            amount = amount,
            type = type
        )
    }

    fun normalizeArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatIqd(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return "د.ع ${nf.format(amount)}"
    }

    fun formatNumber(value: Long): String = NumberFormat.getNumberInstance(Locale.US).format(value)

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatTimeAgoAr(millis: Long?): String {
        if (millis == null) return "لم يحدّث"
        val diffMin = ((System.currentTimeMillis() - millis) / 60000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "الآن"
            diffMin < 60L -> "منذ $diffMin د"
            diffMin < 1440L -> "منذ ${diffMin / 60} س"
            else -> "منذ ${diffMin / 1440} يوم"
        }
    }

    fun currentWeekRangeLabel(): String {
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun = 1
        cal.add(Calendar.DAY_OF_YEAR, -(dayOfWeek - Calendar.SUNDAY))
        val start = cal.time
        cal.add(Calendar.DAY_OF_YEAR, 6)
        val end = cal.time
        val sdf = SimpleDateFormat("d MMM", Locale("ar"))
        return "من ${sdf.format(start)} إلى ${sdf.format(end)}"
    }

    fun isToday(millis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }

    fun startOfCurrentWeek(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        cal.add(Calendar.DAY_OF_YEAR, -(dayOfWeek - Calendar.SUNDAY))
        return cal.timeInMillis
    }

    fun normalizeIraqiPhoneForWhatsApp(rawPhone: String): String {
        val digits = normalizeArabicDigits(rawPhone).filter { it.isDigit() }
        return when {
            digits.startsWith("964") -> digits
            digits.startsWith("00964") -> digits.removePrefix("00")
            digits.startsWith("0") -> "964${digits.removePrefix("0")}"
            digits.startsWith("7") -> "964$digits"
            else -> digits
        }
    }

    fun renderTaskTemplate(template: String, task: TaskEntity, techNameOverride: String? = null): String {
        val typeLabel = TaskType.fromKey(task.type).labelAr
        return template
            .replace("{name}", task.subscriberName)
            .replace("{phone}", task.phone)
            .replace("{user}", task.username.ifBlank { "-" })
            .replace("{type}", typeLabel)
            .replace("{amount}", formatNumber(task.collectionAmount))
            .replace("{notes}", task.notes.ifBlank { "لا توجد ملاحظات" })
            .replace("{tech}", techNameOverride ?: task.assignedTechName.ifBlank { "الفني" })
            .replace("{number}", task.taskNumber)
    }

    fun renderActivationTemplate(template: String, activation: ActivationEntity): String {
        return template
            .replace("{name}", activation.subscriberName)
            .replace("{phone}", activation.phone)
            .replace("{user}", activation.username.ifBlank { "-" })
            .replace("{plan}", activation.planName)
            .replace("{amount}", formatNumber(activation.amount))
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val normalized = normalizeIraqiPhoneForWhatsApp(phone)
        val uri = Uri.parse("https://wa.me/$normalized?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openDialer(context: Context, phone: String) {
        val uri = Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}")
        val intent = Intent(Intent.ACTION_DIAL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun buildTasksCsv(tasks: List<TaskEntity>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Arabic Excel support
        sb.appendLine("رقم المهمة,النوع,المشترك,اليوزر,الهاتف,المبلغ,الحالة,الفني,المرسل,تاريخ الإنشاء,الملاحظات")
        tasks.forEach { task ->
            fun esc(s: String) = "\"${s.replace("\"", "\"\"").replace("\n", " ")}\""
            sb.appendLine(
                listOf(
                    esc(task.taskNumber),
                    esc(TaskType.fromKey(task.type).labelAr),
                    esc(task.subscriberName),
                    esc(task.username),
                    esc(task.phone),
                    task.collectionAmount.toString(),
                    esc(TaskStatus.fromKey(task.status).labelAr),
                    esc(task.assignedTechName),
                    esc(task.senderName),
                    esc(formatDateTime(task.createdAt)),
                    esc(task.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun shareCsv(context: Context, csvContent: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "سجل مهام SnapTask")
            putExtra(Intent.EXTRA_TEXT, csvContent)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "تصدير CSV"))
        }
    }

    fun buildDatabaseBackupJson(
        companies: List<CompanyAccountEntity>,
        staff: List<StaffEntity>,
        tasks: List<TaskEntity>,
        inventory: List<InventoryItemEntity>,
        activations: List<ActivationEntity>,
        deductions: List<DeductionEntity>,
        quizAttempts: List<QuizAttemptEntity>
    ): String {
        val root = org.json.JSONObject()
        root.put("app", "SnapTask")
        root.put("exportedAt", formatDateTime(System.currentTimeMillis()))
        root.put("companiesCount", companies.size)
        root.put("staffCount", staff.size)
        root.put("tasksCount", tasks.size)
        root.put("inventoryCount", inventory.size)
        root.put("activationsCount", activations.size)
        root.put("deductionsCount", deductions.size)
        root.put("quizAttemptsCount", quizAttempts.size)

        val tasksArr = org.json.JSONArray()
        tasks.forEach { t ->
            tasksArr.put(org.json.JSONObject().apply {
                put("taskNumber", t.taskNumber)
                put("type", t.type)
                put("subscriberName", t.subscriberName)
                put("username", t.username)
                put("phone", t.phone)
                put("collectionAmount", t.collectionAmount)
                put("status", t.status)
                put("assignedTechName", t.assignedTechName)
                put("notes", t.notes)
                put("createdAt", t.createdAt)
            })
        }
        root.put("tasks", tasksArr)

        val invArr = org.json.JSONArray()
        inventory.forEach { i ->
            invArr.put(org.json.JSONObject().apply {
                put("name", i.name)
                put("unit", i.unit)
                put("quantity", i.quantity)
                put("unitPrice", i.unitPrice)
            })
        }
        root.put("inventory", invArr)

        val staffArr = org.json.JSONArray()
        staff.forEach { s ->
            staffArr.put(org.json.JSONObject().apply {
                put("name", s.name)
                put("phone", s.phone)
                put("role", s.role)
                put("specialty", s.specialty)
                put("username", s.username)
                put("isActive", s.isActive)
            })
        }
        root.put("staff", staffArr)
        return root.toString(2)
    }

    fun shareJsonBackup(context: Context, jsonContent: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية قاعدة بيانات SnapTask")
            putExtra(Intent.EXTRA_TEXT, jsonContent)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "حفظ النسخة الاحتياطية"))
        }
    }
}
