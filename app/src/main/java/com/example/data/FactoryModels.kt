package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WorkMode(val label: String) {
    PIECE("计件"),
    HOURLY("计时"),
    HYBRID("计件+计时");

    companion object {
        fun fromRaw(raw: String): WorkMode =
            entries.firstOrNull { it.name == raw } ?: PIECE
    }
}

enum class AdjustmentType(val label: String) {
    SUBSIDY("补贴/奖金"),
    DEDUCTION("扣罚/扣款");

    companion object {
        fun fromRaw(raw: String): AdjustmentType =
            entries.firstOrNull { it.name == raw } ?: SUBSIDY
    }
}

@Entity(tableName = "personal_profile")
data class PersonalProfile(
    @PrimaryKey val id: String = "me",
    val workerName: String = "我的记工本",
    val jobTitle: String = "装配/计件员工",
    val baseSalary: Double = 2200.0,
    val hourlyRate: Double = 24.0,
    val overtimeMultiplier: Double = 1.5,
    val monthlyGoal: Double = 6500.0,
    val seeded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "piece_items")
data class PieceItem(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val category: String = "",
    val unitPrice: Double = 0.0,
    val unitLabel: String = "件",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "work_logs")
data class WorkLog(
    @PrimaryKey val id: String = "",
    val workDate: String = "",
    val monthKey: String = "",
    val workMode: String = WorkMode.PIECE.name,
    val pieceItemId: String = "",
    val pieceItemName: String = "",
    val unitLabel: String = "件",
    val quantity: Long = 0L,
    val defectQuantity: Long = 0L,
    val unitPrice: Double = 0.0,
    val regularHours: Double = 0.0,
    val overtimeHours: Double = 0.0,
    val hourlyRate: Double = 0.0,
    val overtimeMultiplier: Double = 1.5,
    val pieceEarnings: Double = 0.0,
    val hourlyEarnings: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val qualifiedQuantity: Long
        get() = (quantity - defectQuantity).coerceAtLeast(0L)

    val totalHours: Double
        get() = regularHours + overtimeHours

    val modeEnum: WorkMode
        get() = WorkMode.fromRaw(workMode)
}

@Entity(tableName = "adjustments")
data class AdjustmentRecord(
    @PrimaryKey val id: String = "",
    val recordDate: String = "",
    val monthKey: String = "",
    val type: String = AdjustmentType.SUBSIDY.name,
    val category: String = "",
    val amount: Double = 0.0,
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val typeEnum: AdjustmentType
        get() = AdjustmentType.fromRaw(type)
}

@Entity(tableName = "daily_expenses")
data class ExpenseRecord(
    @PrimaryKey val id: String = "",
    val recordDate: String = "",
    val monthKey: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Computed personal daily & monthly summaries
data class PersonalDailySummary(
    val date: String,
    val totalPieces: Long,
    val qualifiedPieces: Long,
    val defectPieces: Long,
    val regularHours: Double,
    val overtimeHours: Double,
    val pieceEarnings: Double,
    val hourlyEarnings: Double,
    val totalEarnings: Double,
    val expenseTotal: Double,
    val netRemaining: Double,
    val logCount: Int,
    val expenseCount: Int
) {
    val totalHours: Double get() = regularHours + overtimeHours
    val yieldRatePercent: Double
        get() = if (totalPieces > 0) (qualifiedPieces.toDouble() / totalPieces.toDouble()) * 100.0 else 100.0
}

data class DailyTrendPoint(
    val dayLabel: String,
    val fullDate: String,
    val qualifiedPieces: Long,
    val totalHours: Double,
    val totalEarnings: Double,
    val totalExpense: Double,
    val netRemaining: Double
)

data class PieceCategorySummary(
    val itemName: String,
    val unitLabel: String,
    val qualifiedPieces: Long,
    val totalPiecePay: Double
)

data class PersonalMonthlyReport(
    val monthKey: String,
    val workDays: Int,
    val totalPieces: Long,
    val defectPieces: Long,
    val qualifiedPieces: Long,
    val regularHours: Double,
    val overtimeHours: Double,
    val baseSalary: Double,
    val piecePay: Double,
    val hourlyPay: Double,
    val subsidyTotal: Double,
    val deductionTotal: Double,
    val netPayable: Double,
    val expenseTotal: Double,
    val netSavings: Double,
    val monthlyGoal: Double,
    val dailyTrend: List<DailyTrendPoint>,
    val pieceBreakdown: List<PieceCategorySummary>
) {
    val totalHours: Double get() = regularHours + overtimeHours
    val yieldRatePercent: Double
        get() = if (totalPieces > 0) (qualifiedPieces.toDouble() / totalPieces.toDouble()) * 100.0 else 100.0
    val goalProgress: Float
        get() = if (monthlyGoal > 0) (netPayable / monthlyGoal).toFloat().coerceIn(0f, 1f) else 0f
}
