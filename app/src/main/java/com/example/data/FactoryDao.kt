package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FactoryDao {

    @Query("SELECT * FROM personal_profile WHERE id = 'me' LIMIT 1")
    fun observeProfile(): Flow<PersonalProfile?>

    @Query("SELECT * FROM personal_profile WHERE id = 'me' LIMIT 1")
    suspend fun getProfileOnce(): PersonalProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PersonalProfile)

    @Query("SELECT * FROM piece_items ORDER BY createdAt ASC")
    fun observePieceItems(): Flow<List<PieceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPieceItem(item: PieceItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPieceItems(items: List<PieceItem>)

    @Query("DELETE FROM piece_items WHERE id = :id")
    suspend fun deletePieceItemById(id: String)

    @Query("SELECT * FROM work_logs ORDER BY workDate DESC, createdAt DESC")
    fun observeWorkLogs(): Flow<List<WorkLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkLog(log: WorkLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkLogs(logs: List<WorkLog>)

    @Query("DELETE FROM work_logs WHERE id = :id")
    suspend fun deleteWorkLogById(id: String)

    @Query("SELECT * FROM adjustments ORDER BY recordDate DESC, createdAt DESC")
    fun observeAdjustments(): Flow<List<AdjustmentRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdjustment(adjustment: AdjustmentRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustments(adjustments: List<AdjustmentRecord>)

    @Query("DELETE FROM adjustments WHERE id = :id")
    suspend fun deleteAdjustmentById(id: String)

    @Query("SELECT * FROM daily_expenses ORDER BY recordDate DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseRecord>)

    @Query("DELETE FROM daily_expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)
}
