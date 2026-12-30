package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CompanyAccountEntity::class,
        TaskEntity::class,
        StaffEntity::class,
        InventoryItemEntity::class,
        CustodyEntity::class,
        MaterialRequestEntity::class,
        MaterialLogEntity::class,
        QuizAttemptEntity::class,
        DeductionEntity::class,
        ActivationEntity::class,
        WeeklyChampionEntity::class,
        AppSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SnapTaskDatabase : RoomDatabase() {
    abstract fun snapTaskDao(): SnapTaskDao

    companion object {
        @Volatile
        private var INSTANCE: SnapTaskDatabase? = null

        fun getInstance(context: Context): SnapTaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SnapTaskDatabase::class.java,
                    "snaptask_local.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    INSTANCE?.let { database ->
                        val dao = database.snapTaskDao()
                        if (dao.getStaffCount() == 0) {
                            val managerId = dao.insertStaff(
                                StaffEntity(
                                    name = "مصطفى دريد",
                                    phone = "07700000001",
                                    role = StaffRole.MANAGER.key,
                                    specialty = "إدارة العمليات",
                                    isActive = true
                                )
                            )
                            dao.insertStaff(
                                StaffEntity(
                                    name = "هشام",
                                    phone = "07712345678",
                                    role = StaffRole.TECHNICIAN.key,
                                    specialty = "منظف / يتلوك آلي",
                                    isActive = true
                                )
                            )
                            dao.upsertSettings(
                                AppSettingsEntity(
                                    orgName = "تاج راس هشام",
                                    activeUserId = managerId,
                                    isLoggedIn = false
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
