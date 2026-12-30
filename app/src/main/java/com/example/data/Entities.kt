package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskType(val labelAr: String, val key: String) {
    MAINTENANCE("صيانة", "MAINTENANCE"),
    INSTALL("تنصيب", "INSTALL"),
    WEAK_SIGNAL("ضعف", "WEAK_SIGNAL"),
    DELIVERY("دلفري", "DELIVERY"),
    OTHER("مشاكل اخرى", "OTHER");

    companion object {
        fun fromKey(key: String): TaskType = entries.firstOrNull { it.key == key } ?: MAINTENANCE
    }
}

enum class TaskRouting(val labelAr: String, val key: String) {
    ALL("إرسال المهمة للكل", "ALL"),
    SPECIFIC_TECH("تحديد فني معين", "SPECIFIC_TECH"),
    READY_BOARD("لوحة المهام (الجاهزة)", "READY_BOARD");

    companion object {
        fun fromKey(key: String): TaskRouting = entries.firstOrNull { it.key == key } ?: ALL
    }
}

enum class TaskStatus(val labelAr: String, val key: String) {
    READY("جاهزة باللوحة", "READY"),
    PENDING("بانتظار القبول", "PENDING"),
    IN_PROGRESS("جارية", "IN_PROGRESS"),
    PAUSED("موقوفة مؤقتاً", "PAUSED"),
    ON_HOLD("معلقة", "ON_HOLD"),
    CLOSED("مغلقة / مرفوضة", "CLOSED"),
    COMPLETED("مكتملة", "COMPLETED");

    companion object {
        fun fromKey(key: String): TaskStatus = entries.firstOrNull { it.key == key } ?: PENDING
    }
}

enum class ReviewStatus(val labelAr: String, val key: String) {
    NONE("لا تحتاج", "NONE"),
    PENDING_REVIEW("بانتظار المراجعة", "PENDING_REVIEW"),
    APPROVED("تمت الموافقة والتصديق", "APPROVED"),
    REJECTED_NOTE("مرفوضة / عليها ملاحظة", "REJECTED_NOTE");

    companion object {
        fun fromKey(key: String): ReviewStatus = entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class StaffRole(val labelAr: String, val key: String) {
    MANAGER("المدير", "MANAGER"),
    MAINTENANCE_ADMIN("مسؤول الصيانات", "MAINTENANCE_ADMIN"),
    ACCOUNTS_ADMIN("مسؤول الحسابات", "ACCOUNTS_ADMIN"),
    TECHNICIAN("فني", "TECHNICIAN");

    companion object {
        fun fromKey(key: String): StaffRole = entries.firstOrNull { it.key == key } ?: TECHNICIAN
    }
}

enum class AppTab(val key: String, val titleAr: String, val shortTitleAr: String) {
    SEND("send", "إرسال المهام", "إرسال"),
    BOARD("board", "لوحة المهام", "اللوحة"),
    MONITORING("monitoring", "المتابعة", "المتابعة"),
    REVIEW("review", "قسم المتابعة", "التصديق"),
    EVALUATION("evaluation", "التقييم", "التقييم"),
    QUIZZES("quizzes", "الاختبارات", "الاختبارات"),
    INVENTORY("inventory", "المخزن", "المخزن"),
    LOCATIONS("locations", "موقع الفنيين", "موقع الفنيين"),
    ACTIVATIONS("activations", "التفعيلات", "التفعيلات"),
    ARCHIVE("archive", "الأرشيف", "الأرشيف");

    companion object {
        val defaultOrder: List<AppTab> = listOf(
            SEND, BOARD, MONITORING, REVIEW, EVALUATION,
            QUIZZES, INVENTORY, LOCATIONS, ACTIVATIONS, ARCHIVE
        )
        fun fromKey(key: String): AppTab? = entries.firstOrNull { it.key == key }
    }
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskNumber: String,
    val type: String = TaskType.MAINTENANCE.key,
    val subscriberName: String,
    val username: String = "",
    val phone: String,
    val collectionAmount: Long = 0L,
    val routing: String = TaskRouting.ALL.key,
    val assignedTechId: Long? = null,
    val assignedTechName: String = "",
    val notes: String = "",
    val status: String = TaskStatus.PENDING.key,
    val reviewStatus: String = ReviewStatus.NONE.key,
    val reviewNote: String = "",
    val senderName: String = "مصطفى دريد",
    val senderRole: String = StaffRole.MANAGER.key,
    val actionNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val acceptedAt: Long? = null,
    val completedAt: Long? = null
)

@Entity(tableName = "company_accounts")
data class CompanyAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val adminName: String,
    val username: String,
    val passwordHash: String,
    val passwordSalt: String,
    val phone: String,
    val planName: String = "حساب تجريبي (7 أيام)",
    val createdAt: Long = System.currentTimeMillis(),
    val trialEndsAt: Long = System.currentTimeMillis() + (7L * 24L * 60L * 60L * 1000L)
)

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val role: String = StaffRole.TECHNICIAN.key,
    val specialty: String = "صيانة وتنصيب",
    val isActive: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val lastLocationUpdate: Long? = null,
    val weeklyWins: Int = 0,
    val username: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val companyId: Long = 1L
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String = "قطعة",
    val quantity: Int = 0,
    val unitPrice: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custody_records")
data class CustodyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val itemName: String,
    val unit: String,
    val techId: Long,
    val techName: String,
    val quantity: Int,
    val unitPrice: Long,
    val issuedAt: Long = System.currentTimeMillis(),
    val isReturned: Boolean = false
)

@Entity(tableName = "material_requests")
data class MaterialRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val techId: Long,
    val techName: String,
    val itemId: Long,
    val itemName: String,
    val quantity: Int,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "material_logs")
data class MaterialLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val logType: String = "ISSUED", // ISSUED, SERVICE_FEE, RETURNED
    val itemName: String,
    val techName: String,
    val subscriberName: String = "",
    val quantity: Int = 0,
    val amount: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val techId: Long,
    val techName: String,
    val score: Int,
    val totalQuestions: Int,
    val accuracyPercent: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deductions")
data class DeductionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val staffId: Long,
    val staffName: String,
    val amount: Long,
    val isBonus: Boolean = false,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activations")
data class ActivationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subscriberName: String,
    val username: String = "",
    val phone: String,
    val planName: String = "اشتراك شهري",
    val amount: Long = 0L,
    val status: String = "PENDING", // PENDING, ACTIVATED
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_champions")
data class WeeklyChampionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekLabel: String,
    val techId: Long,
    val techName: String,
    val totalScore: Int,
    val completedCount: Int,
    val avgMinutes: Int,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val orgName: String = "SnapTask",
    val subscriptionDaysLeft: Int = 7,
    val isDarkMode: Boolean = true,
    val isLoggedIn: Boolean = false,
    val activeCompanyId: Long = 0L,
    val activeUserId: Long = 1L,
    val slaMinutes: Int = 60,
    val activeLocationWindowMin: Int = 15,
    val whatsappTechTemplate: String = "مرحباً {tech}، تم تكليفك بمهمة جديدة:\nالنوع: {type}\nالمشترك: {name}\nاليوزر: {user}\nالهاتف: {phone}\nالمبلغ: {amount} د.ع\nالملاحظات: {notes}",
    val whatsappFollowUpTemplate: String = "مرحباً {name}، نود الاطمئنان على خدمة الإنترنت لديكم بعد إتمام مهمة ({type}). هل الخدمة تعمل بشكل ممتاز؟",
    val whatsappActivationTemplate: String = "مرحباً {name}، تم تفعيل اشتراك الإنترنت ({plan}) بنجاح. اليوزر: {user}",
    val tabOrderCsv: String = AppTab.defaultOrder.joinToString(",") { it.key },
    val hiddenTabsCsv: String = ""
)
