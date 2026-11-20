package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdjustmentRecord
import com.example.data.AdjustmentType
import com.example.data.DailyTrendPoint
import com.example.data.FactoryRepository
import com.example.data.PersonalDailySummary
import com.example.data.PersonalMonthlyReport
import com.example.data.PersonalProfile
import com.example.data.PieceCategorySummary
import com.example.data.PieceItem
import com.example.data.WorkLog
import com.example.data.WorkMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DayQuickInfo(
    val date: String,
    val logCount: Int,
    val qualifiedPieces: Long,
    val totalHours: Double,
    val totalEarnings: Double,
    val adjustmentCount: Int
)

data class PersonalDashboardData(
    val profile: PersonalProfile,
    val pieceItems: List<PieceItem>,
    val selectedDate: String,
    val selectedMonthKey: String,
    val dailyLogs: List<WorkLog>,
    val dailyAdjustments: List<AdjustmentRecord>,
    val dailySummary: PersonalDailySummary,
    val dailyQuickStats: Map<String, DayQuickInfo>,
    val monthWorkLogs: List<WorkLog>,
    val monthAdjustments: List<AdjustmentRecord>,
    val monthlyReport: PersonalMonthlyReport
)

class FactoryViewModel(
    private val repository: FactoryRepository
) : ViewModel() {

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormatter = SimpleDateFormat("yyyy-MM", Locale.US)

    private val _selectedDate = MutableStateFlow(dateFormatter.format(Calendar.getInstance().time))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedMonthKey = MutableStateFlow(monthFormatter.format(Calendar.getInstance().time))
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureLocalDataSeeded().onFailure { err ->
                Log.w(TAG, "Local seed failed: ${err.message}")
            }
        }
    }

    private data class RawData(
        val profile: PersonalProfile,
        val pieceItems: List<PieceItem>,
        val workLogs: List<WorkLog>,
        val adjustments: List<AdjustmentRecord>
    )

    private val rawDataFlow = combine(
        repository.observeProfile(),
        repository.observePieceItems(),
        repository.observeWorkLogs(),
        repository.observeAdjustments()
    ) { profile, items, logs, adjustments ->
        RawData(
            profile = profile ?: PersonalProfile(),
            pieceItems = items,
            workLogs = logs.sortedWith(
                compareByDescending<WorkLog> { it.workDate }.thenByDescending { it.createdAt }
            ),
            adjustments = adjustments.sortedWith(
                compareByDescending<AdjustmentRecord> { it.recordDate }.thenByDescending { it.createdAt }
            )
        )
    }

    val uiState: StateFlow<UiState<PersonalDashboardData>> = combine(
        rawDataFlow,
        _selectedDate,
        _selectedMonthKey
    ) { raw, selDate, selMonth ->
        val dailyLogs = raw.workLogs.filter { it.workDate == selDate }
        val dailyAdjustments = raw.adjustments.filter { it.recordDate == selDate }
        val dailySummary = computeDailySummary(selDate, dailyLogs)
        val monthLogs = raw.workLogs.filter { it.monthKey == selMonth }
        val monthAdjustments = raw.adjustments.filter { it.monthKey == selMonth }
        val monthlyReport = computeMonthlyReport(selMonth, raw.profile, monthLogs, monthAdjustments)

        val logsByDate = raw.workLogs.groupBy { it.workDate }
        val adjByDate = raw.adjustments.groupBy { it.recordDate }
        val allDates = logsByDate.keys + adjByDate.keys
        val dailyQuickStats = allDates.associateWith { d ->
            val dLogs = logsByDate[d].orEmpty()
            val dAdj = adjByDate[d].orEmpty()
            DayQuickInfo(
                date = d,
                logCount = dLogs.size,
                qualifiedPieces = dLogs.sumOf { it.qualifiedQuantity },
                totalHours = round2(dLogs.sumOf { it.totalHours }),
                totalEarnings = round2(dLogs.sumOf { it.totalEarnings }),
                adjustmentCount = dAdj.size
            )
        }

        PersonalDashboardData(
            profile = raw.profile,
            pieceItems = raw.pieceItems,
            selectedDate = selDate,
            selectedMonthKey = selMonth,
            dailyLogs = dailyLogs,
            dailyAdjustments = dailyAdjustments,
            dailySummary = dailySummary,
            dailyQuickStats = dailyQuickStats,
            monthWorkLogs = monthLogs,
            monthAdjustments = monthAdjustments,
            monthlyReport = monthlyReport
        )
    }
        .map<PersonalDashboardData, UiState<PersonalDashboardData>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing personal database", error)
            emit(UiState.Error(error.message ?: "读取本地记工数据失败"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun stepDate(deltaDays: Int) {
        val cal = Calendar.getInstance()
        try {
            dateFormatter.parse(_selectedDate.value)?.let { cal.time = it }
        } catch (_: Exception) {
        }
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        val next = dateFormatter.format(cal.time)
        _selectedDate.value = next
        _selectedMonthKey.value = next.substring(0, 7)
    }

    fun selectDate(dateStr: String) {
        val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
        if (!dateRegex.matches(dateStr)) return
        _selectedDate.value = dateStr
        _selectedMonthKey.value = dateStr.substring(0, 7)
    }

    fun selectToday() {
        val now = Calendar.getInstance().time
        _selectedDate.value = dateFormatter.format(now)
        _selectedMonthKey.value = monthFormatter.format(now)
    }

    fun stepMonth(deltaMonths: Int) {
        val cal = Calendar.getInstance()
        try {
            monthFormatter.parse(_selectedMonthKey.value)?.let { cal.time = it }
        } catch (_: Exception) {
        }
        cal.add(Calendar.MONTH, deltaMonths)
        _selectedMonthKey.value = monthFormatter.format(cal.time)
    }

    fun saveProfile(profile: PersonalProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile).fold(
                onSuccess = { _snackbarEvents.emit("个人薪资标准已保存") },
                onFailure = { e -> _snackbarEvents.emit("保存失败：${e.message}") }
            )
        }
    }

    fun savePieceItem(item: PieceItem) {
        viewModelScope.launch {
            repository.savePieceItem(item).fold(
                onSuccess = {
                    _snackbarEvents.emit(if (item.id.isBlank()) "已添加常用计件单价" else "计件单价已更新")
                },
                onFailure = { e -> _snackbarEvents.emit("保存失败：${e.message}") }
            )
        }
    }

    fun deletePieceItem(item: PieceItem) {
        viewModelScope.launch {
            repository.deletePieceItem(item.id).fold(
                onSuccess = { _snackbarEvents.emit("已删除「${item.name}」") },
                onFailure = { e -> _snackbarEvents.emit("删除失败：${e.message}") }
            )
        }
    }

    fun saveWorkLog(log: WorkLog) {
        val isEdit = log.id.isNotBlank()
        viewModelScope.launch {
            repository.saveWorkLog(log).fold(
                onSuccess = {
                    _snackbarEvents.emit(if (isEdit) "记工记录已修改" else "记工成功，月度工资条已自动更新")
                },
                onFailure = { e -> _snackbarEvents.emit("保存失败：${e.message}") }
            )
        }
    }

    fun deleteWorkLog(log: WorkLog) {
        viewModelScope.launch {
            repository.deleteWorkLog(log.id).fold(
                onSuccess = { _snackbarEvents.emit("已删除该条记工记录") },
                onFailure = { e -> _snackbarEvents.emit("删除失败：${e.message}") }
            )
        }
    }

    fun saveAdjustment(adjustment: AdjustmentRecord) {
        viewModelScope.launch {
            repository.saveAdjustment(adjustment).fold(
                onSuccess = {
                    _snackbarEvents.emit("已记录${adjustment.typeEnum.label}：${adjustment.category}")
                },
                onFailure = { e -> _snackbarEvents.emit("保存失败：${e.message}") }
            )
        }
    }

    fun deleteAdjustment(adjustment: AdjustmentRecord) {
        viewModelScope.launch {
            repository.deleteAdjustment(adjustment.id).fold(
                onSuccess = { _snackbarEvents.emit("已删除该条奖惩记录") },
                onFailure = { e -> _snackbarEvents.emit("删除失败：${e.message}") }
            )
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch { _snackbarEvents.emit(msg) }
    }

    private fun computeDailySummary(date: String, logs: List<WorkLog>): PersonalDailySummary {
        return PersonalDailySummary(
            date = date,
            totalPieces = logs.sumOf { it.quantity },
            qualifiedPieces = logs.sumOf { it.qualifiedQuantity },
            defectPieces = logs.sumOf { it.defectQuantity },
            regularHours = round2(logs.sumOf { it.regularHours }),
            overtimeHours = round2(logs.sumOf { it.overtimeHours }),
            pieceEarnings = round2(logs.sumOf { it.pieceEarnings }),
            hourlyEarnings = round2(logs.sumOf { it.hourlyEarnings }),
            totalEarnings = round2(logs.sumOf { it.totalEarnings }),
            logCount = logs.size
        )
    }

    private fun computeMonthlyReport(
        monthKey: String,
        profile: PersonalProfile,
        monthLogs: List<WorkLog>,
        monthAdjustments: List<AdjustmentRecord>
    ): PersonalMonthlyReport {
        val workDays = monthLogs.map { it.workDate }.distinct().size
        val totalPieces = monthLogs.sumOf { it.quantity }
        val defectPieces = monthLogs.sumOf { it.defectQuantity }
        val qualifiedPieces = monthLogs.sumOf { it.qualifiedQuantity }
        val regularHours = round2(monthLogs.sumOf { it.regularHours })
        val overtimeHours = round2(monthLogs.sumOf { it.overtimeHours })
        val piecePay = round2(monthLogs.sumOf { it.pieceEarnings })
        val hourlyPay = round2(monthLogs.sumOf { it.hourlyEarnings })
        val subsidyTotal = round2(monthAdjustments.filter { it.typeEnum == AdjustmentType.SUBSIDY }.sumOf { it.amount })
        val deductionTotal = round2(monthAdjustments.filter { it.typeEnum == AdjustmentType.DEDUCTION }.sumOf { it.amount })
        val netPayable = round2((profile.baseSalary + piecePay + hourlyPay + subsidyTotal - deductionTotal).coerceAtLeast(0.0))

        val dailyTrend = monthLogs
            .groupBy { it.workDate }
            .entries
            .sortedBy { it.key }
            .map { (dateStr, logs) ->
                DailyTrendPoint(
                    dayLabel = dateStr.takeLast(2) + "日",
                    fullDate = dateStr,
                    qualifiedPieces = logs.sumOf { it.qualifiedQuantity },
                    totalHours = round2(logs.sumOf { it.totalHours }),
                    totalEarnings = round2(logs.sumOf { it.totalEarnings })
                )
            }

        val pieceBreakdown = monthLogs
            .filter { it.modeEnum != WorkMode.HOURLY && it.qualifiedQuantity > 0 }
            .groupBy { it.pieceItemName.ifBlank { "计件任务" } to it.unitLabel.ifBlank { "件" } }
            .map { (key, logs) ->
                PieceCategorySummary(
                    itemName = key.first,
                    unitLabel = key.second,
                    qualifiedPieces = logs.sumOf { it.qualifiedQuantity },
                    totalPiecePay = round2(logs.sumOf { it.pieceEarnings })
                )
            }
            .sortedByDescending { it.totalPiecePay }

        return PersonalMonthlyReport(
            monthKey = monthKey,
            workDays = workDays,
            totalPieces = totalPieces,
            defectPieces = defectPieces,
            qualifiedPieces = qualifiedPieces,
            regularHours = regularHours,
            overtimeHours = overtimeHours,
            baseSalary = profile.baseSalary,
            piecePay = piecePay,
            hourlyPay = hourlyPay,
            subsidyTotal = subsidyTotal,
            deductionTotal = deductionTotal,
            netPayable = netPayable,
            monthlyGoal = profile.monthlyGoal,
            dailyTrend = dailyTrend,
            pieceBreakdown = pieceBreakdown
        )
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToLong() / 100.0

    private companion object {
        const val TAG = "PersonalWorkVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
