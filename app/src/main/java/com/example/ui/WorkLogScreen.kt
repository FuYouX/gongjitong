package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdjustmentRecord
import com.example.data.AdjustmentType
import com.example.data.ExpenseRecord
import com.example.data.PersonalProfile
import com.example.data.PieceItem
import com.example.data.WorkLog
import com.example.data.WorkMode
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DayQuickInfo
import com.example.viewmodel.PersonalDashboardData
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun WorkLogScreen(
    data: PersonalDashboardData,
    onStepDate: (Int) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectToday: () -> Unit,
    onSaveWorkLog: (WorkLog) -> Unit,
    onDeleteWorkLog: (WorkLog) -> Unit,
    onSaveExpense: (ExpenseRecord) -> Unit,
    onDeleteExpense: (ExpenseRecord) -> Unit
) {
    val glass = LocalGlassPalette.current
    var modeFilter by remember { mutableStateOf<WorkMode?>(null) }
    var editingLog by remember { mutableStateOf<WorkLog?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseRecord?>(null) }
    var showExpenseSheet by remember { mutableStateOf(false) }
    var showCalendarPicker by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<WorkLog?>(null) }
    var deleteExpenseCandidate by remember { mutableStateOf<ExpenseRecord?>(null) }
    // 粒子消散删除（记工+支出共用忙碌状态：消散中其它删除忽略）
    val workLogDissolve = rememberDissolveDelete({ it.id }, onDeleteWorkLog)
    val expenseDissolve = rememberDissolveDelete({ it.id }, onDeleteExpense)
    val deleteBusy = workLogDissolve.isBusy || expenseDissolve.isBusy

    val filteredLogs = remember(data.dailyLogs, modeFilter) {
        if (modeFilter == null) data.dailyLogs
        else data.dailyLogs.filter { it.modeEnum == modeFilter }
    }

    // 消散中途切筛选/日期导致卡片离开列表时，直接真删，防止状态卡死
    LaunchedEffect(filteredLogs, workLogDissolve.dissolving?.id) {
        workLogDissolve.commitIfMissing(filteredLogs.map { it.id })
    }
    LaunchedEffect(data.dailyExpenses, expenseDissolve.dissolving?.id) {
        expenseDissolve.commitIfMissing(data.dailyExpenses.map { it.id })
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero_banner") {
                PersonalHeroBanner(data = data)
            }

            item(key = "date_selector") {
                DailyDateSelectorCard(
                    selectedDate = data.selectedDate,
                    logCount = data.dailySummary.logCount,
                    expenseCount = data.dailySummary.expenseCount,
                    adjustmentCount = data.dailyAdjustments.size,
                    onPreviousDay = { onStepDate(-1) },
                    onNextDay = { onStepDate(1) },
                    onOpenDatePicker = { showCalendarPicker = true },
                    onJumpToday = onSelectToday
                )
            }

            item(key = "daily_cashflow") {
                DailyCashflowCard(
                    summary = data.dailySummary,
                    onAddExpense = {
                        editingExpense = null
                        showExpenseSheet = true
                    }
                )
            }

            item(key = "mode_filters") {
                val chipColors = FilterChipDefaults.filterChipColors(
                    containerColor = glass.chipFill,
                    selectedContainerColor = glass.chipSelectedFill
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = modeFilter == null,
                        onClick = { modeFilter = null },
                        label = { Text("全部 (${data.dailyLogs.size})", maxLines = 1) },
                        colors = chipColors,
                        modifier = Modifier.testTag("filter_mode_all")
                    )
                    WorkMode.entries.forEach { mode ->
                        val count = data.dailyLogs.count { it.modeEnum == mode }
                        FilterChip(
                            selected = modeFilter == mode,
                            onClick = { modeFilter = if (modeFilter == mode) null else mode },
                            label = { Text("${mode.label} ($count)", maxLines = 1) },
                            colors = chipColors,
                            modifier = Modifier.testTag("filter_mode_${mode.name.lowercase(Locale.US)}")
                        )
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item(key = "empty_logs") {
                    EmptyStatePanel(
                        icon = Icons.Filled.EventNote,
                        title = "${data.selectedDate} 暂无记工记录",
                        subtitle = "点击上方「选日期」切换其他日期查看，或点右下角「记一笔」新增记录"
                    )
                }
            } else {
                items(filteredLogs, key = { it.id }) { log ->
                    val isDissolving = workLogDissolve.isDissolving(log)
                    ParticleDissolveBox(
                        dissolving = isDissolving,
                        accentColor = when (log.modeEnum) {
                            WorkMode.PIECE -> MaterialTheme.colorScheme.primary
                            WorkMode.HOURLY -> glass.amberFg
                            WorkMode.HYBRID -> glass.hybridFg
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onDissolveFinished = { workLogDissolve.finish(log) }
                    ) {
                        PersonalWorkLogCard(
                            log = log,
                            enabled = !isDissolving,
                            onEdit = {
                                editingLog = log
                                showSheet = true
                            },
                            onDelete = {
                                if (!deleteBusy) deleteCandidate = log
                            }
                        )
                    }
                }
            }

            item(key = "daily_expenses_section") {
                DailyExpensesCard(
                    date = data.selectedDate,
                    expenses = data.dailyExpenses,
                    totalExpense = data.dailySummary.expenseTotal,
                    onAddExpense = {
                        editingExpense = null
                        showExpenseSheet = true
                    },
                    onEditExpense = { exp ->
                        editingExpense = exp
                        showExpenseSheet = true
                    },
                    dissolvingExpenseId = expenseDissolve.dissolving?.id,
                    onExpenseDissolveFinished = { exp -> expenseDissolve.finish(exp) },
                    onDeleteExpense = { exp ->
                        if (!deleteBusy) deleteExpenseCandidate = exp
                    }
                )
            }

            if (data.dailyAdjustments.isNotEmpty()) {
                item(key = "daily_adjustments_card") {
                    DailyAdjustmentsSummaryCard(
                        date = data.selectedDate,
                        adjustments = data.dailyAdjustments
                    )
                }
            }
        }

        val fabInteractionSource = remember { MutableInteractionSource() }
        ExtendedFloatingActionButton(
            interactionSource = fabInteractionSource,
            onClick = {
                editingLog = null
                showSheet = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = "新增记工") },
            text = { Text("记一笔", fontWeight = FontWeight.SemiBold, maxLines = 1) },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 14.dp)
                .pressScale(fabInteractionSource, pressedScale = 0.94f)
                .testTag("add_worklog_fab")
        )
    }

    if (showCalendarPicker) {
        LiquidGlassCalendarSheet(
            initialDate = data.selectedDate,
            dailyQuickStats = data.dailyQuickStats,
            confirmButtonLabel = "查看当日数据",
            onDismiss = { showCalendarPicker = false },
            onDateConfirmed = { picked ->
                onSelectDate(picked)
                showCalendarPicker = false
            }
        )
    }

    if (showSheet) {
        PersonalWorkLogSheet(
            initialLog = editingLog,
            selectedDate = data.selectedDate,
            profile = data.profile,
            pieceItems = data.pieceItems,
            dailyQuickStats = data.dailyQuickStats,
            onDismiss = { showSheet = false },
            onSave = { log ->
                onSaveWorkLog(log)
                showSheet = false
            }
        )
    }

    if (showExpenseSheet) {
        PersonalExpenseSheet(
            initialExpense = editingExpense,
            selectedDate = data.selectedDate,
            dailyQuickStats = data.dailyQuickStats,
            onDismiss = { showExpenseSheet = false },
            onSave = { exp ->
                onSaveExpense(exp)
                showExpenseSheet = false
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            containerColor = glass.dialogFill,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.border(1.dp, glass.borderMid, RoundedCornerShape(28.dp)),
            onDismissRequest = { deleteCandidate = null },
            title = { Text("删除该条记工记录？") },
            text = {
                Text(
                    "将删除 ${target.workDate}「${target.pieceItemName.ifBlank { target.modeEnum.label }}」" +
                        "（${formatMoney(target.totalEarnings)}），当日结余与月度账单会同步重新计算。"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteCandidate = null
                        if (!expenseDissolve.isBusy) workLogDissolve.start(target)
                    },
                    modifier = Modifier.testTag("confirm_delete_worklog")
                ) {
                    Text("确认删除", color = glass.deductionFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("取消")
                }
            }
        )
    }

    deleteExpenseCandidate?.let { target ->
        AlertDialog(
            containerColor = glass.dialogFill,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.border(1.dp, glass.borderMid, RoundedCornerShape(28.dp)),
            onDismissRequest = { deleteExpenseCandidate = null },
            title = { Text("删除该笔支出记录？") },
            text = {
                Text("将删除 ${target.recordDate}「${target.category}」（${formatMoney(target.amount)}），当日剩余金额会同步重新计算。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteExpenseCandidate = null
                        if (!workLogDissolve.isBusy) expenseDissolve.start(target)
                    },
                    modifier = Modifier.testTag("confirm_delete_expense")
                ) {
                    Text("确认删除", color = glass.deductionFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteExpenseCandidate = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun PersonalHeroBanner(data: PersonalDashboardData) {
    val report = data.monthlyReport
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(24.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 168.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            )
            .clip(shape)
            .border(1.2.dp, rimBrush, shape)
    ) {
        if (!glass.heroGlass) Image(
            painter = painterResource(id = R.drawable.img_factory_hero_1795046732033),
            contentDescription = "个人工计通概览横幅",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    if (glass.heroGlass) {
                        Brush.linearGradient(
                            colors = listOf(glass.cardFillTop, glass.cardFillBottom)
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(glass.heroStart, glass.heroMid, glass.heroEnd)
                        )
                    }
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${report.monthKey} 本月预计实发",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.heroContentVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    AnimatedMoneyText(
                        amount = report.netPayable,
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                        color = glass.heroContent,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.linearGradient(
                            colors = listOf(glass.heroAmountStart, glass.heroAmountEnd)
                        )
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    color = glass.heroChipFill,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(
                        width = 0.8.dp,
                        color = glass.heroChipBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "本月已出勤",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.heroContentVariant,
                            maxLines = 1
                        )
                        Text(
                            text = "${report.workDays} 天",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = glass.heroContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pct = (report.goalProgress * 100f).toInt()
                    Text(
                        text = if (report.monthlyGoal > 0) {
                            "月薪目标 ${formatMoney(report.monthlyGoal)} · 已达 $pct%"
                        } else {
                            "计件 ${formatMoney(report.piecePay)} · 计时 ${formatMoney(report.hourlyPay)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.heroContentVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "累计 ${formatHours(report.totalHours)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = glass.heroContent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (report.monthlyGoal > 0) {
                    val animatedGoalProgress = rememberAnimatedProgress(report.goalProgress)
                    LinearProgressIndicator(
                        progress = { animatedGoalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = glass.heroProgress,
                        trackColor = glass.heroTrack
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyAdjustmentsSummaryCard(
    date: String,
    adjustments: List<AdjustmentRecord>
) {
    val glass = LocalGlassPalette.current
    LiquidGlassCard(
        cornerRadius = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_adjustments_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "当日奖惩",
                    tint = glass.amberFg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$date 当日补贴与扣罚 (${adjustments.size}笔)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            adjustments.forEach { adj ->
                val isSub = adj.typeEnum == AdjustmentType.SUBSIDY
                val fg = if (isSub) glass.subsidyFg else glass.deductionFg
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${adj.category} · ${adj.reason.ifBlank { adj.typeEnum.label }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = (if (isSub) "+" else "-") + formatMoney(adj.amount),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalWorkLogCard(
    log: WorkLog,
    enabled: Boolean = true,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val (modeBg, modeFg) = when (log.modeEnum) {
        WorkMode.PIECE -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) to MaterialTheme.colorScheme.onPrimaryContainer
        WorkMode.HOURLY -> glass.amberBg to glass.amberFg
        WorkMode.HYBRID -> glass.hybridBg to glass.hybridFg
    }

    LiquidGlassCard(
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worklog_card_${log.id}")
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = modeBg,
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            text = log.modeEnum.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = modeFg,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = log.pieceItemName.ifBlank {
                            if (log.modeEnum == WorkMode.HOURLY) "计时/加班记录" else "日常计件"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = formatMoney(log.totalEarnings),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (log.modeEnum != WorkMode.HOURLY) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "合格产量",
                            tint = glass.subsidyFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${log.qualifiedQuantity}${log.unitLabel} × ¥${String.format(Locale.US, "%.2f", log.unitPrice)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
                if (log.totalHours > 0.0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "工时",
                            tint = glass.amberFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        val hoursDesc = if (log.overtimeHours > 0.0) {
                            "${formatHours(log.regularHours)} + 加班${formatHours(log.overtimeHours)}"
                        } else {
                            formatHours(log.regularHours)
                        }
                        Text(
                            text = hoursDesc,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            if (log.defectQuantity > 0L || log.modeEnum == WorkMode.HYBRID) {
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (log.defectQuantity > 0L) {
                        Surface(
                            color = glass.deductionBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "次品 ${log.defectQuantity}${log.unitLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.deductionFg,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (log.modeEnum == WorkMode.HYBRID) {
                        Text(
                            text = "计件 ${formatMoney(log.pieceEarnings)} · 计时 ${formatMoney(log.hourlyEarnings)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (log.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "备注：${log.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.workDate,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Row {
                    IconButton(
                        onClick = onEdit,
                        enabled = enabled,
                        modifier = Modifier.testTag("edit_worklog_${log.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "编辑记工",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        enabled = enabled,
                        modifier = Modifier.testTag("delete_worklog_${log.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "删除记工",
                            tint = glass.deductionFg
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalWorkLogSheet(
    initialLog: WorkLog?,
    selectedDate: String,
    profile: PersonalProfile,
    pieceItems: List<PieceItem>,
    dailyQuickStats: Map<String, DayQuickInfo>,
    onDismiss: () -> Unit,
    onSave: (WorkLog) -> Unit
) {
    val glass = LocalGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var workMode by remember { mutableStateOf(initialLog?.modeEnum ?: WorkMode.PIECE) }
    var workDate by remember { mutableStateOf(initialLog?.workDate ?: selectedDate) }
    var showInnerDatePicker by remember { mutableStateOf(false) }
    var selectedPieceItemId by remember {
        mutableStateOf(initialLog?.pieceItemId ?: pieceItems.firstOrNull()?.id.orEmpty())
    }
    var pieceItemName by remember {
        mutableStateOf(
            initialLog?.pieceItemName ?: pieceItems.firstOrNull()?.name ?: ""
        )
    }
    var unitLabel by remember {
        mutableStateOf(
            initialLog?.unitLabel ?: pieceItems.firstOrNull()?.unitLabel ?: "件"
        )
    }
    var unitPriceText by remember {
        val price = initialLog?.unitPrice ?: pieceItems.firstOrNull()?.unitPrice ?: 0.0
        mutableStateOf(if (price > 0.0) price.toString() else "")
    }
    var quantityText by remember {
        mutableStateOf(if (initialLog != null && initialLog.quantity > 0) initialLog.quantity.toString() else "")
    }
    var defectText by remember {
        mutableStateOf(if (initialLog != null && initialLog.defectQuantity > 0) initialLog.defectQuantity.toString() else "0")
    }
    var regularHoursText by remember {
        val h = initialLog?.regularHours ?: 8.0
        mutableStateOf(if (h > 0.0) h.toString() else "")
    }
    var overtimeHoursText by remember {
        val ot = initialLog?.overtimeHours ?: 0.0
        mutableStateOf(if (ot > 0.0) ot.toString() else "0")
    }
    var hourlyRateText by remember {
        val r = initialLog?.hourlyRate?.takeIf { it > 0.0 } ?: profile.hourlyRate
        mutableStateOf(r.toString())
    }
    var overtimeMultiplierText by remember {
        val m = initialLog?.overtimeMultiplier?.takeIf { it > 0.0 } ?: profile.overtimeMultiplier
        mutableStateOf(m.toString())
    }
    var notes by remember { mutableStateOf(initialLog?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val qty = quantityText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val defect = defectText.toLongOrNull()?.coerceIn(0L, qty) ?: 0L
    val qualified = (qty - defect).coerceAtLeast(0L)
    val unitPrice = unitPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val regH = regularHoursText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val otH = overtimeHoursText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val hourlyRate = hourlyRateText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val otMult = overtimeMultiplierText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 1.5

    val previewPiecePay = if (workMode == WorkMode.HOURLY) 0.0 else round2(qualified * unitPrice)
    val previewHourlyPay = if (workMode == WorkMode.PIECE) 0.0 else round2(regH * hourlyRate + otH * hourlyRate * otMult)
    val previewTotal = round2(previewPiecePay + previewHourlyPay)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.dialogFill,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = glass.dialogScrim
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialLog == null) "新增个人记工" else "修改记工记录",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                WorkMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        colors = dialogSegmentedButtonColors(),
                        selected = workMode == mode,
                        onClick = { workMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index, WorkMode.entries.size),
                        modifier = Modifier.testTag("sheet_mode_${mode.name.lowercase(Locale.US)}")
                    ) {
                        Text(mode.label, maxLines = 1)
                    }
                }
            }

            OutlinedTextField(
                colors = dialogTextFieldColors(),
                value = workDate,
                onValueChange = { workDate = it },
                label = { Text("记工日期 (YYYY-MM-DD)") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { showInnerDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "打开日历选择日期",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("worklog_date_input")
            )

            if (workMode != WorkMode.HOURLY) {
                if (pieceItems.isNotEmpty()) {
                    Text(
                        text = "快选常用计件单价",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pieceItems.forEach { item ->
                            val selected = selectedPieceItemId == item.id && pieceItemName == item.name
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedPieceItemId = item.id
                                    pieceItemName = item.name
                                    unitPriceText = item.unitPrice.toString()
                                    unitLabel = item.unitLabel
                                },
                                label = { Text("${item.name} ¥${item.unitPrice}/${item.unitLabel}", maxLines = 1) },
                                colors = dialogFilterChipColors(),
                                border = dialogFilterChipBorder(selected)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = pieceItemName,
                    onValueChange = { pieceItemName = it },
                    label = { Text("工序 / 产品名称") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worklog_item_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = unitPriceText,
                        onValueChange = { unitPriceText = it },
                        label = { Text("单价 (元)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("worklog_unit_price_input")
                    )
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = unitLabel,
                        onValueChange = { unitLabel = it },
                        label = { Text("单位") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = quantityText,
                        onValueChange = { quantityText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("完成总数 ($unitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("worklog_quantity_input")
                    )
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = defectText,
                        onValueChange = { defectText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("次品数") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("worklog_defect_input")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10L, 50L).forEach { delta ->
                        SuggestionChip(
                            onClick = { quantityText = (qty - delta).coerceAtLeast(0L).toString() },
                            label = { Text("-$delta$unitLabel") },
                            colors = dialogSuggestionChipColors(),
                            border = dialogSuggestionChipBorder()
                        )
                    }
                    listOf(20L, 50L, 100L, 200L).forEach { delta ->
                        SuggestionChip(
                            onClick = { quantityText = (qty + delta).toString() },
                            label = { Text("+$delta$unitLabel") },
                            colors = dialogSuggestionChipColors(),
                            border = dialogSuggestionChipBorder()
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = pieceItemName,
                    onValueChange = { pieceItemName = it },
                    label = { Text("工作内容（选填，如：白班装配、换线调试）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = regularHoursText,
                    onValueChange = { regularHoursText = it },
                    label = { Text("正常工时 (h)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worklog_regular_hours_input")
                )
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = overtimeHoursText,
                    onValueChange = { overtimeHoursText = it },
                    label = { Text("加班工时 (h)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worklog_overtime_hours_input")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuggestionChip(onClick = { regularHoursText = "8.0" }, label = { Text("正班 8h") }, colors = dialogSuggestionChipColors(), border = dialogSuggestionChipBorder())
                SuggestionChip(onClick = { regularHoursText = "10.0" }, label = { Text("长白班 10h") }, colors = dialogSuggestionChipColors(), border = dialogSuggestionChipBorder())
                SuggestionChip(onClick = { overtimeHoursText = "2.0" }, label = { Text("加班 2h") }, colors = dialogSuggestionChipColors(), border = dialogSuggestionChipBorder())
                SuggestionChip(onClick = { overtimeHoursText = "3.0" }, label = { Text("加班 3h") }, colors = dialogSuggestionChipColors(), border = dialogSuggestionChipBorder())
            }

            if (workMode != WorkMode.PIECE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = hourlyRateText,
                        onValueChange = { hourlyRateText = it },
                        label = { Text("标准时薪 (元/h)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("worklog_hourly_rate_input")
                    )
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = overtimeMultiplierText,
                        onValueChange = { overtimeMultiplierText = it },
                        label = { Text("加班倍率") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1.5" to "平时 1.5x", "2.0" to "周末 2.0x", "3.0" to "节假 3.0x").forEach { (m, lbl) ->
                        SuggestionChip(
                            onClick = { overtimeMultiplierText = m },
                            label = { Text(lbl) },
                            colors = dialogSuggestionChipColors(),
                            border = dialogSuggestionChipBorder()
                        )
                    }
                }
            }

            OutlinedTextField(
                colors = dialogTextFieldColors(),
                value = notes,
                onValueChange = { notes = it },
                label = { Text("备注（选填）") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("worklog_notes_input")
            )

            LiquidGlassCard(
                cornerRadius = 16.dp,
                tintColor = MaterialTheme.colorScheme.primary,
                borderTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "本笔预计工钱",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when (workMode) {
                                WorkMode.PIECE -> "合格 $qualified$unitLabel × ¥${String.format(Locale.US, "%.2f", unitPrice)}"
                                WorkMode.HOURLY -> "${formatHours(regH)} + 加班${formatHours(otH)} (${otMult}x)"
                                WorkMode.HYBRID -> "计件 ${formatMoney(previewPiecePay)} + 计时 ${formatMoney(previewHourlyPay)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    AnimatedMoneyText(
                        amount = previewTotal,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            errorMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.deductionFg
                )
            }

            Button(
                onClick = {
                    val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
                    if (!dateRegex.matches(workDate.trim())) {
                        errorMsg = "日期格式应为 YYYY-MM-DD（例如 2025-05-12）"
                        return@Button
                    }
                    if (workMode != WorkMode.HOURLY && (qty <= 0L || unitPrice <= 0.0)) {
                        errorMsg = "请填写大于 0 的计件数量和计件单价"
                        return@Button
                    }
                    if (workMode != WorkMode.PIECE && (regH + otH) <= 0.0) {
                        errorMsg = "请填写正常工时或加班工时"
                        return@Button
                    }
                    onSave(
                        WorkLog(
                            id = initialLog?.id ?: "",
                            workDate = workDate.trim(),
                            monthKey = workDate.trim().substring(0, 7),
                            workMode = workMode.name,
                            pieceItemId = if (workMode == WorkMode.HOURLY) "" else selectedPieceItemId,
                            pieceItemName = pieceItemName.trim().ifBlank {
                                if (workMode == WorkMode.HOURLY) "计时工作" else "计件任务"
                            },
                            unitLabel = unitLabel.trim().ifBlank { "件" },
                            quantity = if (workMode == WorkMode.HOURLY) 0L else qty,
                            defectQuantity = if (workMode == WorkMode.HOURLY) 0L else defect,
                            unitPrice = if (workMode == WorkMode.HOURLY) 0.0 else unitPrice,
                            regularHours = regH,
                            overtimeHours = otH,
                            hourlyRate = hourlyRate,
                            overtimeMultiplier = otMult,
                            notes = notes.trim(),
                            createdAt = initialLog?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_worklog_button")
            ) {
                Text(
                    text = if (initialLog == null) "保存记工记录" else "保存修改",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showInnerDatePicker) {
        LiquidGlassCalendarSheet(
            initialDate = workDate,
            dailyQuickStats = dailyQuickStats,
            confirmButtonLabel = "使用该日期",
            onDismiss = { showInnerDatePicker = false },
            onDateConfirmed = { picked ->
                workDate = picked
                showInnerDatePicker = false
            }
        )
    }
}

private fun round2(v: Double): Double = (v * 100.0).roundToLong() / 100.0
