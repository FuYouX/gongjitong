package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

class FactoryRepository(
    private val dao: FactoryDao
) {
    fun observeProfile(): Flow<PersonalProfile?> = dao.observeProfile()
    fun observePieceItems(): Flow<List<PieceItem>> = dao.observePieceItems()
    fun observeWorkLogs(): Flow<List<WorkLog>> = dao.observeWorkLogs()
    fun observeAdjustments(): Flow<List<AdjustmentRecord>> = dao.observeAdjustments()
    fun observeExpenses(): Flow<List<ExpenseRecord>> = dao.observeExpenses()

    suspend fun ensureLocalDataSeeded(): Result<Unit> = runSafe {
        val existing = dao.getProfileOnce()
        if (existing != null && existing.seeded) return@runSafe

        val now = System.currentTimeMillis()
        dao.upsertProfile(
            PersonalProfile(
                id = "me",
                workerName = "我的记工本",
                jobTitle = "一线计件/装配技工",
                baseSalary = 2200.0,
                hourlyRate = 24.0,
                overtimeMultiplier = 1.5,
                monthlyGoal = 6500.0,
                seeded = true,
                updatedAt = now
            )
        )

        val starterItems = listOf(
            PieceItem("item_01", "精密外壳打磨", "机加工", 2.4, "件", true, now, now),
            PieceItem("item_02", "主板模块装配", "总装", 5.8, "套", true, now - 1000, now - 1000),
            PieceItem("item_03", "线束压接检测", "线束", 1.5, "条", true, now - 2000, now - 2000),
            PieceItem("item_04", "成品贴标装箱", "包装", 0.85, "箱", true, now - 3000, now - 3000)
        )
        dao.insertPieceItems(starterItems)

        val cal = Calendar.getInstance()
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val todayStr = dateFmt.format(cal.time)
        val monthKey = monthFmt.format(cal.time)

        val day1 = (cal.clone() as Calendar).apply {
            if (get(Calendar.DAY_OF_MONTH) > 1) add(Calendar.DAY_OF_MONTH, -1)
        }
        val day1Str = dateFmt.format(day1.time)

        val day2 = (cal.clone() as Calendar).apply {
            if (get(Calendar.DAY_OF_MONTH) > 2) add(Calendar.DAY_OF_MONTH, -2)
        }
        val day2Str = dateFmt.format(day2.time)

        val day3 = (cal.clone() as Calendar).apply {
            if (get(Calendar.DAY_OF_MONTH) > 3) add(Calendar.DAY_OF_MONTH, -3)
        }
        val day3Str = dateFmt.format(day3.time)

        val starterLogs = listOf(
            buildCalculatedLog("log_01", todayStr, monthKey, WorkMode.HYBRID, "item_02", "主板模块装配", "套", 36, 0, 5.8, 8.0, 2.0, 24.0, 1.5, "白班赶急单，零次品", now),
            buildCalculatedLog("log_02", day1Str, monthKey, WorkMode.PIECE, "item_01", "精密外壳打磨", "件", 125, 2, 2.4, 8.0, 1.5, 24.0, 1.5, "A线常规计件", now - 1000),
            buildCalculatedLog("log_03", day2Str, monthKey, WorkMode.HOURLY, "", "日常保底计时班", "件", 0, 0, 0.0, 8.0, 2.5, 24.0, 1.5, "换线调试按计时算", now - 2000),
            buildCalculatedLog("log_04", day3Str, monthKey, WorkMode.PIECE, "item_03", "线束压接检测", "条", 190, 1, 1.5, 8.0, 0.0, 24.0, 1.5, "正常班完成指标", now - 3000)
        )
        dao.insertWorkLogs(starterLogs)

        val starterAdj = listOf(
            AdjustmentRecord("adj_01", todayStr, monthKey, AdjustmentType.SUBSIDY.name, "全勤奖", 300.0, "本月无请假迟到", now, now),
            AdjustmentRecord("adj_02", day1Str, monthKey, AdjustmentType.SUBSIDY.name, "餐补/房补", 200.0, "月度生活津贴", now - 1000, now - 1000),
            AdjustmentRecord("adj_03", day2Str, monthKey, AdjustmentType.DEDUCTION.name, "迟到早退", 30.0, "早班打卡晚到5分钟", now - 2000, now - 2000)
        )
        dao.insertAdjustments(starterAdj)

        val starterExpenses = listOf(
            ExpenseRecord("exp_01", todayStr, monthKey, "餐饮吃饭", 32.0, "午餐+晚餐盒饭", now, now),
            ExpenseRecord("exp_02", todayStr, monthKey, "交通通勤", 8.0, "公交往返", now - 500, now - 500),
            ExpenseRecord("exp_03", day1Str, monthKey, "餐饮吃饭", 28.0, "厂区食堂消费", now - 1000, now - 1000),
            ExpenseRecord("exp_04", day2Str, monthKey, "日用购物", 25.0, "超市买水与洗漱用品", now - 2000, now - 2000)
        )
        dao.insertExpenses(starterExpenses)
    }

    suspend fun saveProfile(profile: PersonalProfile): Result<Unit> = runSafe {
        val cleanName = profile.workerName.trim().take(40).ifEmpty { "我的记工本" }
        val cleanJob = profile.jobTitle.trim().take(40).ifEmpty { "计件员工" }
        dao.upsertProfile(
            profile.copy(
                id = "me",
                workerName = cleanName,
                jobTitle = cleanJob,
                baseSalary = round2(profile.baseSalary.coerceIn(0.0, 1_000_000.0)),
                hourlyRate = round2(profile.hourlyRate.coerceIn(0.0, 10_000.0)),
                overtimeMultiplier = round2(profile.overtimeMultiplier.coerceIn(1.0, 5.0)),
                monthlyGoal = round2(profile.monthlyGoal.coerceIn(0.0, 1_000_000.0)),
                seeded = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun savePieceItem(item: PieceItem): Result<Unit> = runSafe {
        val name = item.name.trim().take(60)
        require(name.isNotEmpty()) { "请输入工序或产品名称" }
        val category = item.category.trim().take(30).ifEmpty { "默认分类" }
        val unitLabel = item.unitLabel.trim().take(12).ifEmpty { "件" }
        val now = System.currentTimeMillis()
        val id = item.id.ifBlank { "item_${UUID.randomUUID().toString().take(8)}" }
        dao.upsertPieceItem(
            item.copy(
                id = id,
                name = name,
                category = category,
                unitPrice = round2(item.unitPrice.coerceIn(0.0, 100_000.0)),
                unitLabel = unitLabel,
                active = true,
                createdAt = if (item.id.isBlank()) now else item.createdAt,
                updatedAt = now
            )
        )
    }

    suspend fun deletePieceItem(id: String): Result<Unit> = runSafe {
        require(id.isNotBlank()) { "工序ID不能为空" }
        dao.deletePieceItemById(id)
    }

    suspend fun saveWorkLog(log: WorkLog): Result<Unit> = runSafe {
        val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
        require(dateRegex.matches(log.workDate)) { "日期格式须为 YYYY-MM-DD" }
        val monthKey = log.workDate.substring(0, 7)

        val qty = log.quantity.coerceIn(0L, 1_000_000L)
        val defect = log.defectQuantity.coerceIn(0L, qty)
        val unitPrice = round2(log.unitPrice.coerceIn(0.0, 100_000.0))
        val regHours = round2(log.regularHours.coerceIn(0.0, 24.0))
        val otHours = round2(log.overtimeHours.coerceIn(0.0, 24.0))
        val hourlyRate = round2(log.hourlyRate.coerceIn(0.0, 10_000.0))
        val otMult = round2(log.overtimeMultiplier.coerceIn(1.0, 5.0))
        val mode = WorkMode.fromRaw(log.workMode)
        val now = System.currentTimeMillis()
        val id = log.id.ifBlank { "log_${UUID.randomUUID().toString().take(8)}" }

        val calculated = buildCalculatedLog(
            id = id,
            workDate = log.workDate,
            monthKey = monthKey,
            mode = mode,
            pieceItemId = log.pieceItemId,
            pieceItemName = log.pieceItemName.trim().take(60),
            unitLabel = log.unitLabel.trim().take(12).ifEmpty { "件" },
            qty = qty,
            defect = defect,
            unitPrice = unitPrice,
            regH = regHours,
            otH = otHours,
            hourlyRate = hourlyRate,
            otMult = otMult,
            notes = log.notes.trim().take(300),
            timestamp = if (log.id.isBlank()) now else log.createdAt
        ).copy(updatedAt = now)

        dao.upsertWorkLog(calculated)
    }

    suspend fun deleteWorkLog(id: String): Result<Unit> = runSafe {
        require(id.isNotBlank()) { "记工单ID不能为空" }
        dao.deleteWorkLogById(id)
    }

    suspend fun saveAdjustment(adjustment: AdjustmentRecord): Result<Unit> = runSafe {
        val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
        require(dateRegex.matches(adjustment.recordDate)) { "日期格式须为 YYYY-MM-DD" }
        val monthKey = adjustment.recordDate.substring(0, 7)
        require(adjustment.amount > 0.0 && adjustment.amount <= 1_000_000.0) { "金额须大于 0" }
        val category = adjustment.category.trim().take(40)
        val reason = adjustment.reason.trim().take(300)
        require(category.isNotEmpty()) { "请填写类目" }

        val now = System.currentTimeMillis()
        val id = adjustment.id.ifBlank { "adj_${UUID.randomUUID().toString().take(8)}" }
        dao.upsertAdjustment(
            adjustment.copy(
                id = id,
                monthKey = monthKey,
                type = AdjustmentType.fromRaw(adjustment.type).name,
                category = category,
                amount = round2(adjustment.amount),
                reason = reason.ifEmpty { category },
                createdAt = if (adjustment.id.isBlank()) now else adjustment.createdAt,
                updatedAt = now
            )
        )
    }

    suspend fun deleteAdjustment(id: String): Result<Unit> = runSafe {
        require(id.isNotBlank()) { "记录ID不能为空" }
        dao.deleteAdjustmentById(id)
    }

    suspend fun saveExpense(expense: ExpenseRecord): Result<Unit> = runSafe {
        val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
        require(dateRegex.matches(expense.recordDate)) { "日期格式须为 YYYY-MM-DD" }
        val monthKey = expense.recordDate.substring(0, 7)
        require(expense.amount > 0.0 && expense.amount <= 1_000_000.0) { "支出金额须大于 0" }
        val category = expense.category.trim().take(40)
        require(category.isNotEmpty()) { "请填写支出分类" }
        val notes = expense.notes.trim().take(300)

        val now = System.currentTimeMillis()
        val id = expense.id.ifBlank { "exp_${UUID.randomUUID().toString().take(8)}" }
        dao.upsertExpense(
            expense.copy(
                id = id,
                monthKey = monthKey,
                category = category,
                amount = round2(expense.amount),
                notes = notes,
                createdAt = if (expense.id.isBlank()) now else expense.createdAt,
                updatedAt = now
            )
        )
    }

    suspend fun deleteExpense(id: String): Result<Unit> = runSafe {
        require(id.isNotBlank()) { "支出记录ID不能为空" }
        dao.deleteExpenseById(id)
    }

    private fun buildCalculatedLog(
        id: String,
        workDate: String,
        monthKey: String,
        mode: WorkMode,
        pieceItemId: String,
        pieceItemName: String,
        unitLabel: String,
        qty: Long,
        defect: Long,
        unitPrice: Double,
        regH: Double,
        otH: Double,
        hourlyRate: Double,
        otMult: Double,
        notes: String,
        timestamp: Long
    ): WorkLog {
        val qualified = (qty - defect).coerceAtLeast(0L)
        val pieceEarnings = if (mode == WorkMode.HOURLY) 0.0 else round2(qualified * unitPrice)
        val hourlyEarnings = if (mode == WorkMode.PIECE) 0.0 else round2(regH * hourlyRate + otH * hourlyRate * otMult)
        val totalEarnings = round2(pieceEarnings + hourlyEarnings)
        return WorkLog(
            id = id,
            workDate = workDate,
            monthKey = monthKey,
            workMode = mode.name,
            pieceItemId = pieceItemId,
            pieceItemName = pieceItemName,
            unitLabel = unitLabel,
            quantity = qty,
            defectQuantity = defect,
            unitPrice = unitPrice,
            regularHours = regH,
            overtimeHours = otH,
            hourlyRate = hourlyRate,
            overtimeMultiplier = otMult,
            pieceEarnings = pieceEarnings,
            hourlyEarnings = hourlyEarnings,
            totalEarnings = totalEarnings,
            notes = notes,
            createdAt = timestamp,
            updatedAt = timestamp
        )
    }

    private suspend fun runSafe(block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
