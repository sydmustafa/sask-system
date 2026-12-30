package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SnapTaskDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE createdAt < :cutoffMillis")
    suspend fun deleteTasksOlderThan(cutoffMillis: Long): Int

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTaskCount(): Int

    // Company Accounts
    @Query("SELECT * FROM company_accounts ORDER BY createdAt DESC")
    fun observeCompanyAccounts(): Flow<List<CompanyAccountEntity>>

    @Query("SELECT * FROM company_accounts WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getCompanyByUsername(username: String): CompanyAccountEntity?

    @Query("SELECT * FROM company_accounts WHERE id = :id LIMIT 1")
    suspend fun getCompanyById(id: Long): CompanyAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompanyAccount(account: CompanyAccountEntity): Long

    @Query("SELECT * FROM staff WHERE LOWER(username) = LOWER(:username) AND username != '' LIMIT 1")
    suspend fun getStaffByUsername(username: String): StaffEntity?

    // Staff
    @Query("SELECT * FROM staff ORDER BY id ASC")
    fun observeAllStaff(): Flow<List<StaffEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: StaffEntity): Long

    @Update
    suspend fun updateStaff(staff: StaffEntity)

    @Delete
    suspend fun deleteStaff(staff: StaffEntity)

    @Query("SELECT COUNT(*) FROM staff")
    suspend fun getStaffCount(): Int

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY updatedAt DESC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity): Long

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    // Custody
    @Query("SELECT * FROM custody_records ORDER BY issuedAt DESC")
    fun observeCustody(): Flow<List<CustodyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustody(record: CustodyEntity): Long

    @Update
    suspend fun updateCustody(record: CustodyEntity)

    // Material Requests
    @Query("SELECT * FROM material_requests ORDER BY createdAt DESC")
    fun observeMaterialRequests(): Flow<List<MaterialRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterialRequest(req: MaterialRequestEntity): Long

    @Update
    suspend fun updateMaterialRequest(req: MaterialRequestEntity)

    // Material Logs
    @Query("SELECT * FROM material_logs ORDER BY createdAt DESC")
    fun observeMaterialLogs(): Flow<List<MaterialLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterialLog(log: MaterialLogEntity): Long

    // Quizzes
    @Query("SELECT * FROM quiz_attempts ORDER BY createdAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity): Long

    // Deductions
    @Query("SELECT * FROM deductions ORDER BY createdAt DESC")
    fun observeDeductions(): Flow<List<DeductionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeduction(deduction: DeductionEntity): Long

    @Delete
    suspend fun deleteDeduction(deduction: DeductionEntity)

    // Activations
    @Query("SELECT * FROM activations ORDER BY createdAt DESC")
    fun observeActivations(): Flow<List<ActivationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivation(activation: ActivationEntity): Long

    @Update
    suspend fun updateActivation(activation: ActivationEntity)

    @Delete
    suspend fun deleteActivation(activation: ActivationEntity)

    // Weekly Champions
    @Query("SELECT * FROM weekly_champions ORDER BY recordedAt DESC")
    fun observeWeeklyChampions(): Flow<List<WeeklyChampionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyChampion(champion: WeeklyChampionEntity): Long

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)
}
