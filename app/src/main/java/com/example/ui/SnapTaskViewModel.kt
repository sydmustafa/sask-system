package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivationEntity
import com.example.data.AppSettingsEntity
import com.example.data.AppTab
import com.example.data.AuthResult
import com.example.data.CompanyAccountEntity
import com.example.data.CustodyEntity
import com.example.data.DeductionEntity
import com.example.data.InventoryItemEntity
import com.example.data.MaterialLogEntity
import com.example.data.MaterialRequestEntity
import com.example.data.PasswordUtils
import com.example.data.QuizAttemptEntity
import com.example.data.ReviewStatus
import com.example.data.SnapTaskDatabase
import com.example.data.SnapTaskRepository
import com.example.data.StaffEntity
import com.example.data.StaffRole
import com.example.data.TaskEntity
import com.example.data.TaskRouting
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.TaskUtils
import com.example.data.WeeklyChampionEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SettingsSection(val titleAr: String, val subtitleAr: String) {
    ACCOUNTS("الحسابات والصلاحيات", "جميع الحسابات، أنواعها وصلاحياتها"),
    WHATSAPP("الواتساب", "رسالة الفني، المتابعة، والتفعيلات"),
    DEDUCTIONS("الخصومات", "رصيد خصومات الموظفين والإعدادات"),
    CARD_ORDER("ترتيب البطاقات", "تغيير ترتيب صفحات الشريط العلوي")
}

data class TechEvalStats(
    val staff: StaffEntity,
    val countedTasks: Int,
    val avgMinutes: Int,
    val fastestMinutes: Int,
    val withinSlaPercent: Int,
    val countPoints: Int,
    val speedPoints: Int,
    val totalScore: Int,
    val stars: Float
)

data class SnapTaskUiState(
    val companies: List<CompanyAccountEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val staff: List<StaffEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val custody: List<CustodyEntity> = emptyList(),
    val materialRequests: List<MaterialRequestEntity> = emptyList(),
    val materialLogs: List<MaterialLogEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val deductions: List<DeductionEntity> = emptyList(),
    val activations: List<ActivationEntity> = emptyList(),
    val weeklyChampions: List<WeeklyChampionEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity()
) {
    val activeUser: StaffEntity
        get() = staff.firstOrNull { it.id == settings.activeUserId }
            ?: staff.firstOrNull()
            ?: StaffEntity(id = 1L, name = "مصطفى دريد", phone = "07700000001", role = StaffRole.MANAGER.key)

    val technicians: List<StaffEntity>
        get() = staff.filter { it.role == StaffRole.TECHNICIAN.key }

    val orderedVisibleTabs: List<AppTab>
        get() {
            val hidden = settings.hiddenTabsCsv.split(",").filter { it.isNotBlank() }.toSet()
            val ordered = settings.tabOrderCsv.split(",")
                .mapNotNull { AppTab.fromKey(it.trim()) }
                .distinct()
            val all = ordered + AppTab.defaultOrder.filter { it !in ordered }
            return all.filter { it.key !in hidden }.ifEmpty { listOf(AppTab.SEND, AppTab.MONITORING) }
        }

    val allOrderedTabs: List<AppTab>
        get() {
            val ordered = settings.tabOrderCsv.split(",")
                .mapNotNull { AppTab.fromKey(it.trim()) }
                .distinct()
            return ordered + AppTab.defaultOrder.filter { it !in ordered }
        }

    val techEvaluations: List<TechEvalStats>
        get() {
            val weekStart = TaskUtils.startOfCurrentWeek()
            val sla = settings.slaMinutes.coerceAtLeast(15)
            val techs = staff.filter { it.role == StaffRole.TECHNICIAN.key }
            val rawCounts = techs.associate { tech ->
                val done = tasks.filter { t ->
                    t.assignedTechId == tech.id &&
                        t.status == TaskStatus.COMPLETED.key &&
                        (t.completedAt ?: 0L) >= weekStart &&
                        durationMinutes(t) >= 5
                }
                tech.id to done
            }
            val maxTasks = rawCounts.values.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
            return techs.map { tech ->
                val done = rawCounts[tech.id].orEmpty()
                val durations = done.map { durationMinutes(it) }
                val avgMin = if (durations.isEmpty()) 0 else durations.average().toInt()
                val fastest = durations.minOrNull() ?: 0
                val withinSla = if (durations.isEmpty()) 0 else {
                    (durations.count { it <= sla } * 100) / durations.size
                }
                val countPts = if (done.isEmpty()) 0 else ((done.size * 50f) / maxTasks).toInt().coerceIn(0, 50)
                val speedPts = if (durations.isEmpty()) 0 else {
                    val ratio = (sla.toFloat() / avgMin.coerceAtLeast(1)).coerceIn(0f, 1.2f)
                    (ratio * 42f).toInt().coerceIn(0, 50)
                }
                val total = (countPts + speedPts).coerceIn(0, 100)
                val stars = (total / 20f).coerceIn(0f, 5f)
                TechEvalStats(
                    staff = tech,
                    countedTasks = done.size,
                    avgMinutes = avgMin,
                    fastestMinutes = fastest,
                    withinSlaPercent = withinSla,
                    countPoints = countPts,
                    speedPoints = speedPts,
                    totalScore = total,
                    stars = stars
                )
            }.sortedWith(compareByDescending<TechEvalStats> { it.totalScore }.thenByDescending { it.countedTasks })
        }

    private fun durationMinutes(task: TaskEntity): Int {
        val start = task.acceptedAt ?: task.createdAt
        val end = task.completedAt ?: return 0
        return ((end - start) / 60000L).toInt().coerceAtLeast(1)
    }
}

class SnapTaskViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {
    private val dao = SnapTaskDatabase.getInstance(application).snapTaskDao()
    private val repository = SnapTaskRepository(dao)

    private val _currentTab = MutableStateFlow(AppTab.SEND)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _activeSettingsSection = MutableStateFlow<SettingsSection?>(null)
    val activeSettingsSection: StateFlow<SettingsSection?> = _activeSettingsSection.asStateFlow()

    private val _showAccountDialog = MutableStateFlow(false)
    val showAccountDialog: StateFlow<Boolean> = _showAccountDialog.asStateFlow()

    private val _isLoggedOut = MutableStateFlow(false)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private val part1 = combine(
        repository.tasks,
        repository.staff,
        repository.inventory,
        repository.custody,
        repository.materialRequests
    ) { tasks, staff, inventory, custody, reqs ->
        Part1(tasks, staff, inventory, custody, reqs)
    }

    private val part2 = combine(
        repository.materialLogs,
        repository.quizAttempts,
        repository.deductions,
        repository.activations,
        repository.weeklyChampions
    ) { logs, quizzes, deductions, activations, champions ->
        Part2(logs, quizzes, deductions, activations, champions)
    }

    private val part3 = combine(
        repository.settings,
        repository.companyAccounts
    ) { settings, companies ->
        settings to companies
    }

    val uiState: StateFlow<SnapTaskUiState> = combine(part1, part2, part3) { p1, p2, (settings, companies) ->
        SnapTaskUiState(
            companies = companies,
            tasks = p1.tasks,
            staff = p1.staff,
            inventory = p1.inventory,
            custody = p1.custody,
            materialRequests = p1.requests,
            materialLogs = p2.logs,
            quizAttempts = p2.quizzes,
            deductions = p2.deductions,
            activations = p2.activations,
            weeklyChampions = p2.champions,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SnapTaskUiState()
    )

    private data class Part1(
        val tasks: List<TaskEntity>,
        val staff: List<StaffEntity>,
        val inventory: List<InventoryItemEntity>,
        val custody: List<CustodyEntity>,
        val requests: List<MaterialRequestEntity>
    )

    private data class Part2(
        val logs: List<MaterialLogEntity>,
        val quizzes: List<QuizAttemptEntity>,
        val deductions: List<DeductionEntity>,
        val activations: List<ActivationEntity>,
        val champions: List<WeeklyChampionEntity>
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openSettings(section: SettingsSection?) {
        _activeSettingsSection.value = section
    }

    fun setAccountDialogVisible(visible: Boolean) {
        _showAccountDialog.value = visible
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logout() {
        viewModelScope.launch {
            val current = uiState.value.settings
            repository.updateSettings(current.copy(isLoggedIn = false))
            _isLoggedOut.value = true
            _authError.value = null
        }
    }

    fun loginWithCredentials(username: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.authenticateUser(username, password)) {
                is AuthResult.Success -> {
                    val current = uiState.value.settings
                    repository.updateSettings(
                        current.copy(
                            isLoggedIn = true,
                            orgName = res.companyName,
                            activeCompanyId = res.companyId,
                            activeUserId = res.userId,
                            subscriptionDaysLeft = res.daysLeft
                        )
                    )
                    _isLoggedOut.value = false
                    _authError.value = null
                    emitToast("مرحباً بك في ${res.companyName}")
                }
                is AuthResult.Error -> {
                    _authError.value = res.messageAr
                }
            }
        }
    }

    fun registerTrialCompany(
        companyName: String,
        adminName: String,
        username: String,
        password: String,
        phone: String
    ) {
        viewModelScope.launch {
            when (val res = repository.registerTrialCompany(companyName, adminName, username, password, phone)) {
                is AuthResult.Success -> {
                    val current = uiState.value.settings
                    repository.updateSettings(
                        current.copy(
                            isLoggedIn = true,
                            orgName = res.companyName,
                            activeCompanyId = res.companyId,
                            activeUserId = res.userId,
                            subscriptionDaysLeft = res.daysLeft
                        )
                    )
                    _isLoggedOut.value = false
                    _authError.value = null
                    emitToast("تم إنشاء الحساب التجريبي وحفظه في قاعدة البيانات (7 أيام)")
                }
                is AuthResult.Error -> {
                    _authError.value = res.messageAr
                }
            }
        }
    }

    fun loginAs(staffId: Long) {
        viewModelScope.launch {
            val current = uiState.value.settings
            repository.updateSettings(current.copy(activeUserId = staffId, isLoggedIn = true))
            _isLoggedOut.value = false
            _showAccountDialog.value = false
            emitToast("تم التبديل للحساب بنجاح")
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val current = uiState.value.settings
            repository.updateSettings(current.copy(isDarkMode = !current.isDarkMode))
        }
    }

    fun createTask(
        type: TaskType,
        subscriberName: String,
        username: String,
        phone: String,
        collectionAmount: Long,
        routing: TaskRouting,
        assignedTech: StaffEntity?,
        notes: String,
        onCreated: ((TaskEntity) -> Unit)? = null
    ) {
        if (subscriberName.isBlank() || phone.isBlank()) {
            emitToast("يرجى إدخال اسم المشترك ورقم الهاتف")
            return
        }
        viewModelScope.launch {
            val task = repository.createTask(
                type = type,
                subscriberName = subscriberName,
                username = username,
                phone = phone,
                collectionAmount = collectionAmount,
                routing = routing,
                assignedTech = assignedTech,
                notes = notes,
                sender = uiState.value.activeUser
            )
            val msg = when (routing) {
                TaskRouting.READY_BOARD -> "تم حفظ المهمة في لوحة المهام الجاهزة"
                TaskRouting.SPECIFIC_TECH -> "تم إرسال المهمة وتكليف ${assignedTech?.name.orEmpty()}"
                TaskRouting.ALL -> "تم إرسال المهمة لجميع الفنيين"
            }
            emitToast(msg)
            onCreated?.invoke(task)
        }
    }

    fun dispatchReadyTask(task: TaskEntity, tech: StaffEntity?) {
        viewModelScope.launch {
            repository.dispatchReadyTask(task, tech)
            emitToast(if (tech != null) "تم إرسال المهمة إلى ${tech.name}" else "تم إرسال المهمة للكل")
        }
    }

    fun updateTaskStatus(
        task: TaskEntity,
        status: TaskStatus,
        tech: StaffEntity? = null,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.updateTaskStatus(task, status, tech, note)
            emitToast("تم تحديث حالة المهمة إلى: ${status.labelAr}")
        }
    }

    fun reviewTask(task: TaskEntity, reviewStatus: ReviewStatus, note: String) {
        viewModelScope.launch {
            repository.reviewTask(task, reviewStatus, note)
            emitToast("تم تحديث حالة التصديق بنجاح")
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            emitToast("تم حذف المهمة")
        }
    }

    fun pruneOldArchive() {
        viewModelScope.launch {
            val deleted = repository.pruneTasksOlderThan7Days()
            emitToast(
                if (deleted > 0) "تم حذف $deleted مهمة أقدم من 7 أيام"
                else "جميع السجلات ضمن آخر 7 أيام"
            )
        }
    }

    // Staff
    fun saveStaff(staff: StaffEntity) {
        viewModelScope.launch {
            repository.saveStaff(staff)
            emitToast("تم حفظ بيانات الحساب بنجاح")
        }
    }

    fun deleteStaff(staff: StaffEntity) {
        if (staff.id == uiState.value.activeUser.id) {
            emitToast("لا يمكن حذف الحساب النشط حالياً")
            return
        }
        viewModelScope.launch {
            repository.deleteStaff(staff)
            emitToast("تم حذف الحساب")
        }
    }

    fun updateStaffLocation(staff: StaffEntity, lat: Double, lon: Double) {
        viewModelScope.launch {
            repository.updateStaffLocation(staff, lat, lon)
            emitToast("تم تحديث موقع ${staff.name} بنجاح")
        }
    }

    // Inventory
    fun saveInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.saveInventoryItem(item)
            emitToast("تم حفظ المادة في المخزن")
        }
    }

    fun deleteInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item)
            emitToast("تم حذف المادة من المخزن")
        }
    }

    fun issueMaterialToTech(
        item: InventoryItemEntity,
        tech: StaffEntity,
        qty: Int,
        serviceFee: Long,
        subscriberName: String
    ) {
        if (qty <= 0 || qty > item.quantity) {
            emitToast("الكمية غير متاحة في المخزن")
            return
        }
        viewModelScope.launch {
            repository.issueMaterialToTech(item, tech, qty, serviceFee, subscriberName)
            emitToast("تم تسليم $qty ${item.unit} إلى ${tech.name}")
        }
    }

    fun returnCustodyItem(record: CustodyEntity) {
        viewModelScope.launch {
            repository.returnCustodyItem(record, uiState.value.inventory)
            emitToast("تم إرجاع المادة للمخزن")
        }
    }

    fun createMaterialRequest(tech: StaffEntity, item: InventoryItemEntity, qty: Int, note: String) {
        viewModelScope.launch {
            repository.createMaterialRequest(
                MaterialRequestEntity(
                    techId = tech.id,
                    techName = tech.name,
                    itemId = item.id,
                    itemName = item.name,
                    quantity = qty,
                    note = note
                )
            )
            emitToast("تم تسجيل طلب المادة بنجاح")
        }
    }

    fun handleMaterialRequest(req: MaterialRequestEntity, approve: Boolean) {
        viewModelScope.launch {
            repository.updateMaterialRequestStatus(req, if (approve) "APPROVED" else "REJECTED")
            if (approve) {
                val item = uiState.value.inventory.firstOrNull { it.id == req.itemId }
                val tech = uiState.value.staff.firstOrNull { it.id == req.techId }
                if (item != null && tech != null && item.quantity >= req.quantity) {
                    repository.issueMaterialToTech(item, tech, req.quantity)
                }
            }
            emitToast(if (approve) "تمت الموافقة على الطلب" else "تم رفض الطلب")
        }
    }

    // Quizzes
    fun recordQuizAttempt(tech: StaffEntity, score: Int, total: Int) {
        val accuracy = if (total > 0) (score * 100) / total else 0
        viewModelScope.launch {
            repository.recordQuizAttempt(
                QuizAttemptEntity(
                    techId = tech.id,
                    techName = tech.name,
                    score = score * 10,
                    totalQuestions = total,
                    accuracyPercent = accuracy
                )
            )
            emitToast("تم تسجيل نتيجة الاختبار: $accuracy%")
        }
    }

    // Deductions
    fun addDeduction(staff: StaffEntity, amount: Long, isBonus: Boolean, reason: String) {
        if (amount <= 0L || reason.isBlank()) {
            emitToast("يرجى إدخال المبلغ والسبب")
            return
        }
        viewModelScope.launch {
            repository.addDeduction(
                DeductionEntity(
                    staffId = staff.id,
                    staffName = staff.name,
                    amount = amount,
                    isBonus = isBonus,
                    reason = reason.trim()
                )
            )
            emitToast(if (isBonus) "تم تسجيل المكافأة بنجاح" else "تم تسجيل الخصم بنجاح")
        }
    }

    fun deleteDeduction(deduction: DeductionEntity) {
        viewModelScope.launch {
            repository.deleteDeduction(deduction)
            emitToast("تم حذف السجل")
        }
    }

    // Activations
    fun saveActivation(activation: ActivationEntity) {
        viewModelScope.launch {
            repository.saveActivation(activation)
            emitToast("تم حفظ طلب التفعيل")
        }
    }

    fun deleteActivation(activation: ActivationEntity) {
        viewModelScope.launch {
            repository.deleteActivation(activation)
            emitToast("تم حذف طلب التفعيل")
        }
    }

    // Champions
    fun closeWeekAndRecordChampion() {
        val top = uiState.value.techEvaluations.firstOrNull()
        if (top == null || top.countedTasks == 0) {
            emitToast("لا توجد مهام مكتملة محتسبة هذا الأسبوع بعد")
            return
        }
        viewModelScope.launch {
            repository.recordWeeklyChampion(
                WeeklyChampionEntity(
                    weekLabel = TaskUtils.currentWeekRangeLabel(),
                    techId = top.staff.id,
                    techName = top.staff.name,
                    totalScore = top.totalScore,
                    completedCount = top.countedTasks,
                    avgMinutes = top.avgMinutes
                ),
                top.staff
            )
            emitToast("تم تسجيل بطل الأسبوع: ${top.staff.name}")
        }
    }

    // Settings
    fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(transform(uiState.value.settings))
            emitToast("تم حفظ الإعدادات")
        }
    }

    private fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }
}
