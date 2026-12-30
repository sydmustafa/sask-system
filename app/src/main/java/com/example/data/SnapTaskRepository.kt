package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

sealed class AuthResult {
    data class Success(val companyName: String, val companyId: Long, val userId: Long, val daysLeft: Int) : AuthResult()
    data class Error(val messageAr: String) : AuthResult()
}

class SnapTaskRepository(private val dao: SnapTaskDao) {
    val companyAccounts: Flow<List<CompanyAccountEntity>> = dao.observeCompanyAccounts()
    val tasks: Flow<List<TaskEntity>> = dao.observeAllTasks()
    val staff: Flow<List<StaffEntity>> = dao.observeAllStaff()
    val inventory: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val custody: Flow<List<CustodyEntity>> = dao.observeCustody()
    val materialRequests: Flow<List<MaterialRequestEntity>> = dao.observeMaterialRequests()
    val materialLogs: Flow<List<MaterialLogEntity>> = dao.observeMaterialLogs()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val deductions: Flow<List<DeductionEntity>> = dao.observeDeductions()
    val activations: Flow<List<ActivationEntity>> = dao.observeActivations()
    val weeklyChampions: Flow<List<WeeklyChampionEntity>> = dao.observeWeeklyChampions()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun registerTrialCompany(
        companyName: String,
        adminName: String,
        username: String,
        password: String,
        phone: String
    ): AuthResult {
        val cleanUser = username.trim()
        val cleanCompany = companyName.trim()
        val cleanAdmin = adminName.trim()
        val cleanPhone = TaskUtils.normalizeArabicDigits(phone.trim())

        if (cleanCompany.isBlank() || cleanAdmin.isBlank() || cleanUser.isBlank() || password.length < 4 || cleanPhone.isBlank()) {
            return AuthResult.Error("يرجى إكمال جميع الحقول (كلمة المرور 4 أحرف على الأقل)")
        }
        val existingCompany = dao.getCompanyByUsername(cleanUser)
        val existingStaff = dao.getStaffByUsername(cleanUser)
        if (existingCompany != null || existingStaff != null) {
            return AuthResult.Error("اسم المستخدم مسجل مسبقاً، اختر اسماً آخر")
        }

        val salt = PasswordUtils.generateSalt()
        val hash = PasswordUtils.hashPassword(password, salt)
        val now = System.currentTimeMillis()
        val trialEnd = now + (7L * 24L * 60L * 60L * 1000L)

        val companyId = dao.insertCompanyAccount(
            CompanyAccountEntity(
                companyName = cleanCompany,
                adminName = cleanAdmin,
                username = cleanUser,
                passwordHash = hash,
                passwordSalt = salt,
                phone = cleanPhone,
                createdAt = now,
                trialEndsAt = trialEnd
            )
        )
        val adminStaffId = dao.insertStaff(
            StaffEntity(
                name = cleanAdmin,
                phone = cleanPhone,
                role = StaffRole.MANAGER.key,
                specialty = "مدير النظام",
                isActive = true,
                username = cleanUser,
                passwordHash = hash,
                passwordSalt = salt,
                companyId = companyId
            )
        )
        return AuthResult.Success(cleanCompany, companyId, adminStaffId, 7)
    }

    suspend fun authenticateUser(username: String, password: String): AuthResult {
        val cleanUser = username.trim()
        if (cleanUser.isBlank() || password.isBlank()) {
            return AuthResult.Error("يرجى إدخال اسم المستخدم وكلمة المرور")
        }

        // Check company admin accounts first
        val company = dao.getCompanyByUsername(cleanUser)
        if (company != null) {
            if (!PasswordUtils.verifyPassword(password, company.passwordSalt, company.passwordHash)) {
                return AuthResult.Error("كلمة المرور غير صحيحة")
            }
            val daysLeft = ((company.trialEndsAt - System.currentTimeMillis()) / (24L * 60L * 60L * 1000L))
                .toInt().coerceAtLeast(0)
            val matchingStaff = dao.getStaffByUsername(cleanUser)
            val staffId = matchingStaff?.id ?: dao.insertStaff(
                StaffEntity(
                    name = company.adminName,
                    phone = company.phone,
                    role = StaffRole.MANAGER.key,
                    specialty = "مدير النظام",
                    isActive = true,
                    username = company.username,
                    passwordHash = company.passwordHash,
                    passwordSalt = company.passwordSalt,
                    companyId = company.id
                )
            )
            return AuthResult.Success(company.companyName, company.id, staffId, daysLeft)
        }

        // Check staff credentials
        val staff = dao.getStaffByUsername(cleanUser)
        if (staff != null) {
            if (!staff.isActive) {
                return AuthResult.Error("هذا الحساب موقوف حالياً من قبل الإدارة")
            }
            if (!PasswordUtils.verifyPassword(password, staff.passwordSalt, staff.passwordHash)) {
                return AuthResult.Error("كلمة المرور غير صحيحة")
            }
            val comp = dao.getCompanyById(staff.companyId)
            val daysLeft = if (comp != null) {
                ((comp.trialEndsAt - System.currentTimeMillis()) / (24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(0)
            } else 7
            return AuthResult.Success(comp?.companyName ?: "SnapTask", staff.companyId, staff.id, daysLeft)
        }

        return AuthResult.Error("اسم المستخدم غير موجود في قاعدة البيانات")
    }

    suspend fun createTask(
        type: TaskType,
        subscriberName: String,
        username: String,
        phone: String,
        collectionAmount: Long,
        routing: TaskRouting,
        assignedTech: StaffEntity?,
        notes: String,
        sender: StaffEntity
    ): TaskEntity {
        val count = dao.getTaskCount() + 1
        val taskNumber = "ST-${1000 + count}-${Random.nextInt(10, 99)}"
        val status = when (routing) {
            TaskRouting.READY_BOARD -> TaskStatus.READY
            TaskRouting.ALL, TaskRouting.SPECIFIC_TECH -> TaskStatus.PENDING
        }
        val entity = TaskEntity(
            taskNumber = taskNumber,
            type = type.key,
            subscriberName = subscriberName.trim(),
            username = username.trim().removePrefix("@"),
            phone = TaskUtils.normalizeArabicDigits(phone.trim()),
            collectionAmount = collectionAmount,
            routing = routing.key,
            assignedTechId = if (routing == TaskRouting.SPECIFIC_TECH) assignedTech?.id else null,
            assignedTechName = if (routing == TaskRouting.SPECIFIC_TECH) assignedTech?.name.orEmpty() else "",
            notes = notes.trim(),
            status = status.key,
            reviewStatus = ReviewStatus.NONE.key,
            senderName = sender.name,
            senderRole = sender.role
        )
        val id = dao.insertTask(entity)
        return entity.copy(id = id)
    }

    suspend fun dispatchReadyTask(task: TaskEntity, tech: StaffEntity?) {
        val updated = task.copy(
            routing = if (tech != null) TaskRouting.SPECIFIC_TECH.key else TaskRouting.ALL.key,
            assignedTechId = tech?.id,
            assignedTechName = tech?.name.orEmpty(),
            status = TaskStatus.PENDING.key
        )
        dao.updateTask(updated)
    }

    suspend fun updateTaskStatus(
        task: TaskEntity,
        newStatus: TaskStatus,
        tech: StaffEntity? = null,
        actionNote: String = ""
    ) {
        val now = System.currentTimeMillis()
        val reviewStatus = when (newStatus) {
            TaskStatus.COMPLETED, TaskStatus.CLOSED, TaskStatus.ON_HOLD, TaskStatus.PAUSED ->
                if (task.reviewStatus == ReviewStatus.APPROVED.key) ReviewStatus.APPROVED.key
                else ReviewStatus.PENDING_REVIEW.key
            else -> task.reviewStatus
        }
        val updated = task.copy(
            status = newStatus.key,
            assignedTechId = tech?.id ?: task.assignedTechId,
            assignedTechName = tech?.name ?: task.assignedTechName,
            acceptedAt = if (newStatus == TaskStatus.IN_PROGRESS && task.acceptedAt == null) now else task.acceptedAt,
            completedAt = if (newStatus == TaskStatus.COMPLETED) now else task.completedAt,
            actionNote = actionNote.ifBlank { task.actionNote },
            reviewStatus = reviewStatus
        )
        dao.updateTask(updated)
    }

    suspend fun reviewTask(task: TaskEntity, reviewStatus: ReviewStatus, note: String) {
        dao.updateTask(task.copy(reviewStatus = reviewStatus.key, reviewNote = note.trim()))
    }

    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun pruneTasksOlderThan7Days(): Int {
        val cutoff = System.currentTimeMillis() - (7L * 24L * 60L * 60L * 1000L)
        return dao.deleteTasksOlderThan(cutoff)
    }

    // Staff
    suspend fun saveStaff(staff: StaffEntity) {
        if (staff.id == 0L) dao.insertStaff(staff) else dao.updateStaff(staff)
    }

    suspend fun deleteStaff(staff: StaffEntity) = dao.deleteStaff(staff)

    suspend fun updateStaffLocation(staff: StaffEntity, lat: Double, lon: Double) {
        dao.updateStaff(
            staff.copy(
                latitude = lat,
                longitude = lon,
                lastLocationUpdate = System.currentTimeMillis()
            )
        )
    }

    // Inventory
    suspend fun saveInventoryItem(item: InventoryItemEntity) {
        val stamped = item.copy(updatedAt = System.currentTimeMillis())
        if (item.id == 0L) dao.insertInventoryItem(stamped) else dao.updateInventoryItem(stamped)
    }

    suspend fun deleteInventoryItem(item: InventoryItemEntity) = dao.deleteInventoryItem(item)

    suspend fun issueMaterialToTech(
        item: InventoryItemEntity,
        tech: StaffEntity,
        qty: Int,
        serviceFee: Long = 0L,
        subscriberName: String = ""
    ) {
        if (qty <= 0 || qty > item.quantity) return
        dao.updateInventoryItem(item.copy(quantity = item.quantity - qty, updatedAt = System.currentTimeMillis()))
        dao.insertCustody(
            CustodyEntity(
                itemId = item.id,
                itemName = item.name,
                unit = item.unit,
                techId = tech.id,
                techName = tech.name,
                quantity = qty,
                unitPrice = item.unitPrice
            )
        )
        dao.insertMaterialLog(
            MaterialLogEntity(
                logType = "ISSUED",
                itemName = item.name,
                techName = tech.name,
                subscriberName = subscriberName,
                quantity = qty,
                amount = qty * item.unitPrice
            )
        )
        if (serviceFee > 0L) {
            dao.insertMaterialLog(
                MaterialLogEntity(
                    logType = "SERVICE_FEE",
                    itemName = item.name,
                    techName = tech.name,
                    subscriberName = subscriberName,
                    quantity = qty,
                    amount = serviceFee
                )
            )
        }
    }

    suspend fun returnCustodyItem(record: CustodyEntity, inventoryItems: List<InventoryItemEntity>) {
        if (record.isReturned) return
        dao.updateCustody(record.copy(isReturned = true))
        val matching = inventoryItems.firstOrNull { it.id == record.itemId }
        if (matching != null) {
            dao.updateInventoryItem(
                matching.copy(quantity = matching.quantity + record.quantity, updatedAt = System.currentTimeMillis())
            )
        }
        dao.insertMaterialLog(
            MaterialLogEntity(
                logType = "RETURNED",
                itemName = record.itemName,
                techName = record.techName,
                quantity = record.quantity,
                amount = record.quantity * record.unitPrice
            )
        )
    }

    suspend fun createMaterialRequest(req: MaterialRequestEntity) = dao.insertMaterialRequest(req)

    suspend fun updateMaterialRequestStatus(req: MaterialRequestEntity, status: String) {
        dao.updateMaterialRequest(req.copy(status = status))
    }

    // Quizzes
    suspend fun recordQuizAttempt(attempt: QuizAttemptEntity) = dao.insertQuizAttempt(attempt)

    // Deductions
    suspend fun addDeduction(deduction: DeductionEntity) = dao.insertDeduction(deduction)
    suspend fun deleteDeduction(deduction: DeductionEntity) = dao.deleteDeduction(deduction)

    // Activations
    suspend fun saveActivation(activation: ActivationEntity) {
        if (activation.id == 0L) dao.insertActivation(activation) else dao.updateActivation(activation)
    }
    suspend fun deleteActivation(activation: ActivationEntity) = dao.deleteActivation(activation)

    // Champions
    suspend fun recordWeeklyChampion(champion: WeeklyChampionEntity, winner: StaffEntity) {
        dao.insertWeeklyChampion(champion)
        dao.updateStaff(winner.copy(weeklyWins = winner.weeklyWins + 1))
    }

    // Settings
    suspend fun updateSettings(settings: AppSettingsEntity) = dao.upsertSettings(settings)
}
