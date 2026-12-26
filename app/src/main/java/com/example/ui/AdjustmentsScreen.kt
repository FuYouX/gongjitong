package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import com.example.data.AdjustmentRecord
import com.example.data.AdjustmentType
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DayQuickInfo
import com.example.viewmodel.PersonalDashboardData
import java.util.Locale

private val SUBSIDY_PRESETS = listOf(
    "全勤奖", "夜班补贴", "餐补/房补", "高温补贴", "交通补贴", "超产奖金", "工龄奖"
)

private val DEDUCTION_PRESETS = listOf(
    "迟到早退", "请假扣款", "次品扣罚", "社保公积金", "水电住宿费", "其他扣款"
)

@Composable
fun AdjustmentsScreen(
    data: PersonalDashboardData,
    onStepMonth: (Int) -> Unit,
    onSaveAdjustment: (AdjustmentRecord) -> Unit,
    onDeleteAdjustment: (AdjustmentRecord) -> Unit
) {
    val glass = LocalGlassPalette.current
    var typeFilter by remember { mutableStateOf<AdjustmentType?>(null) }
    var editingRecord by remember { mutableStateOf<AdjustmentRecord?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<AdjustmentRecord?>(null) }
    // 粒子消散删除状态机：dissolving（播放动画）→ pendingDelete（已隐藏、5 秒可撤销）
    // → 超时/删下一条/离开页面才真正调用 onDeleteAdjustment；撤销则卡片弹回。
    var dissolvingRecord by remember { mutableStateOf<AdjustmentRecord?>(null) }
    var pendingDelete by remember { mutableStateOf<AdjustmentRecord?>(null) }
    var restoredId by remember { mutableStateOf<String?>(null) }

    fun commitPendingDelete() {
        val target = pendingDelete ?: return
        pendingDelete = null
        onDeleteAdjustment(target)
    }

    // 待删 5 秒超时自动提交真删
    LaunchedEffect(pendingDelete) {
        if (pendingDelete != null) {
            delay(5000)
            commitPendingDelete()
        }
    }
    // 离开页面（切 tab 等）时提交待删，避免删除丢失
    DisposableEffect(Unit) {
        onDispose { commitPendingDelete() }
    }

    // 待删记录先从列表/计数/汇总的显示中扣除（数据本身未动，撤销即恢复）
    val visibleAdjustments = remember(data.monthAdjustments, pendingDelete) {
        data.monthAdjustments.filter { it.id != pendingDelete?.id }
    }
    val filtered = remember(visibleAdjustments, typeFilter) {
        if (typeFilter == null) visibleAdjustments
        else visibleAdjustments.filter { it.typeEnum == typeFilter }
    }

    // 消散中途切筛选/月份导致卡片离开列表时，直接转入待删，防止状态卡死
    LaunchedEffect(filtered, dissolvingRecord?.id) {
        val dissolving = dissolvingRecord
        if (dissolving != null && filtered.none { it.id == dissolving.id }) {
            dissolvingRecord = null
            commitPendingDelete()
            pendingDelete = dissolving
        }
    }

    val pendingInMonth = pendingDelete?.takeIf { it.monthKey == data.selectedMonthKey }
    val subsidyTotal = (data.monthlyReport.subsidyTotal -
        (pendingInMonth?.takeIf { it.typeEnum == AdjustmentType.SUBSIDY }?.amount ?: 0.0))
        .coerceAtLeast(0.0)
    val deductionTotal = (data.monthlyReport.deductionTotal -
        (pendingInMonth?.takeIf { it.typeEnum == AdjustmentType.DEDUCTION }?.amount ?: 0.0))
        .coerceAtLeast(0.0)
    val netDelta = subsidyTotal - deductionTotal

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "month_stepper") {
                PeriodStepperBar(
                    label = data.selectedMonthKey,
                    subtitle = "本月共 ${visibleAdjustments.size} 笔补贴与扣罚记录",
                    onPrevious = { onStepMonth(-1) },
                    onNext = { onStepMonth(1) },
                    testTagPrefix = "adjustment_month"
                )
            }

            item(key = "summary_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(
                        cornerRadius = 18.dp,
                        tintColor = glass.subsidyFg,
                        borderTint = glass.subsidyFg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = "补贴合计",
                                    tint = glass.subsidyFg
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "本月补贴/奖金",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.subsidyFg
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "+${formatMoney(subsidyTotal)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = glass.subsidyFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    LiquidGlassCard(
                        cornerRadius = 18.dp,
                        tintColor = glass.deductionFg,
                        borderTint = glass.deductionFg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingDown,
                                    contentDescription = "扣罚合计",
                                    tint = glass.deductionFg
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "本月扣罚/扣款",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.deductionFg
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "-${formatMoney(deductionTotal)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = glass.deductionFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item(key = "net_bar") {
                LiquidGlassCard(
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "本月奖惩净影响（自动计入月度工资条）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val sign = if (netDelta >= 0) "+" else "-"
                        Text(
                            text = "$sign${formatMoney(kotlin.math.abs(netDelta))}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = if (netDelta >= 0) glass.subsidyFg else glass.deductionFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item(key = "filter_row") {
                val chipColors = FilterChipDefaults.filterChipColors(
                    containerColor = glass.chipFill,
                    selectedContainerColor = glass.chipSelectedFill
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = typeFilter == null,
                        onClick = { typeFilter = null },
                        label = { Text("全部 (${visibleAdjustments.size})") },
                        colors = chipColors,
                        modifier = Modifier.testTag("filter_adj_all")
                    )
                    AdjustmentType.entries.forEach { t ->
                        val cnt = visibleAdjustments.count { it.typeEnum == t }
                        FilterChip(
                            selected = typeFilter == t,
                            onClick = { typeFilter = if (typeFilter == t) null else t },
                            label = { Text("${t.label} ($cnt)") },
                            colors = chipColors,
                            modifier = Modifier.testTag("filter_adj_${t.name.lowercase(Locale.US)}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty_adj") {
                    EmptyStatePanel(
                        icon = Icons.Filled.CardGiftcard,
                        title = "本月暂无补贴或扣罚记录",
                        subtitle = "点击右下角记录全勤奖、夜班/餐补，或请假、迟到、社保水电等扣款"
                    )
                }
            } else {
                items(filtered, key = { it.id }) { record ->
                    val isDissolving = dissolvingRecord?.id == record.id
                    ParticleDissolveBox(
                        dissolving = isDissolving,
                        accentColor = if (record.typeEnum == AdjustmentType.SUBSIDY) {
                            glass.subsidyFg
                        } else {
                            glass.deductionFg
                        },
                        modifier = Modifier.fillMaxWidth(),
                        onDissolveFinished = {
                            if (dissolvingRecord?.id == record.id) {
                                dissolvingRecord = null
                                commitPendingDelete()
                                pendingDelete = record
                            }
                        }
                    ) {
                        PersonalAdjustmentCard(
                            record = record,
                            enabled = !isDissolving,
                            restored = restoredId == record.id,
                            onRestoredShown = { if (restoredId == record.id) restoredId = null },
                            onEdit = {
                                editingRecord = record
                                showSheet = true
                            },
                            onDelete = {
                                if (dissolvingRecord == null) deleteCandidate = record
                            }
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                editingRecord = null
                showSheet = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = "新增补贴或扣罚") },
            text = { Text("记补贴/扣罚", fontWeight = FontWeight.SemiBold) },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 14.dp)
                .testTag("add_adjustment_fab")
        )

        UndoDeleteCapsule(
            visible = pendingDelete != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp)
                .zIndex(10f),
            onUndo = {
                restoredId = pendingDelete?.id
                pendingDelete = null
            }
        )
    }

    if (showSheet) {
        val defaultDate = if (data.selectedDate.startsWith(data.selectedMonthKey)) {
            data.selectedDate
        } else {
            "${data.selectedMonthKey}-01"
        }
        PersonalAdjustmentSheet(
            initialRecord = editingRecord,
            defaultDate = defaultDate,
            dailyQuickStats = data.dailyQuickStats,
            onDismiss = { showSheet = false },
            onSave = { rec ->
                onSaveAdjustment(rec)
                showSheet = false
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("删除该条奖惩记录？") },
            text = {
                Text("将删除 ${target.recordDate}「${target.category}」（${formatMoney(target.amount)}），本月实发工资会重新核算。删除后 5 秒内可撤销。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteCandidate = null
                        if (dissolvingRecord == null) {
                            // 删第二条前，先把上一条待删提交真删
                            commitPendingDelete()
                            restoredId = null
                            dissolvingRecord = target
                        }
                    },
                    modifier = Modifier.testTag("confirm_delete_adjustment")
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
}

@Composable
private fun PersonalAdjustmentCard(
    record: AdjustmentRecord,
    enabled: Boolean = true,
    restored: Boolean = false,
    onRestoredShown: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val isSubsidy = record.typeEnum == AdjustmentType.SUBSIDY
    val accentColor = if (isSubsidy) glass.subsidyFg else glass.deductionFg
    val badgeBg = if (isSubsidy) glass.subsidyBg else glass.deductionBg
    val signedAmount = (if (isSubsidy) "+" else "-") + formatMoney(record.amount)

    // 撤销后弹回入场（缩放+淡入），进度只在 graphicsLayer 阶段读取
    val entrance = remember(record.id) { Animatable(if (restored) 0f else 1f) }
    LaunchedEffect(restored) {
        if (restored) {
            entrance.snapTo(0f)
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            onRestoredShown()
        }
    }

    LiquidGlassCard(
        cornerRadius = 20.dp,
        borderTint = accentColor,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val e = entrance.value
                alpha = e.coerceIn(0f, 1f)
                scaleX = 0.92f + 0.08f * e
                scaleY = 0.92f + 0.08f * e
                translationY = (1f - e) * 10.dp.toPx()
            }
            .testTag("adjustment_card_${record.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            text = record.typeEnum.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = record.category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${record.recordDate} · ${record.reason.ifBlank { record.category }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = signedAmount,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(
                        onClick = onEdit,
                        enabled = enabled,
                        modifier = Modifier.testTag("edit_adjustment_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "编辑记录",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        enabled = enabled,
                        modifier = Modifier.testTag("delete_adjustment_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "删除记录",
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
private fun PersonalAdjustmentSheet(
    initialRecord: AdjustmentRecord?,
    defaultDate: String,
    dailyQuickStats: Map<String, DayQuickInfo>,
    onDismiss: () -> Unit,
    onSave: (AdjustmentRecord) -> Unit
) {
    val glass = LocalGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember { mutableStateOf(initialRecord?.typeEnum ?: AdjustmentType.SUBSIDY) }
    var recordDate by remember { mutableStateOf(initialRecord?.recordDate ?: defaultDate) }
    var showInnerDatePicker by remember { mutableStateOf(false) }
    var category by remember {
        mutableStateOf(initialRecord?.category ?: SUBSIDY_PRESETS.first())
    }
    var amountText by remember {
        mutableStateOf(if (initialRecord != null && initialRecord.amount > 0) initialRecord.amount.toString() else "")
    }
    var reason by remember { mutableStateOf(initialRecord?.reason ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val presets = if (type == AdjustmentType.SUBSIDY) SUBSIDY_PRESETS else DEDUCTION_PRESETS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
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
                text = if (initialRecord == null) "记录个人补贴或扣罚" else "修改补贴/扣罚记录",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AdjustmentType.entries.forEachIndexed { idx, adjType ->
                    SegmentedButton(
                        selected = type == adjType,
                        onClick = {
                            if (type != adjType) {
                                type = adjType
                                val nextPresets = if (adjType == AdjustmentType.SUBSIDY) SUBSIDY_PRESETS else DEDUCTION_PRESETS
                                if (category !in nextPresets) {
                                    category = nextPresets.first()
                                }
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(idx, AdjustmentType.entries.size),
                        modifier = Modifier.testTag("sheet_adj_type_${adjType.name.lowercase(Locale.US)}")
                    ) {
                        Text(adjType.label)
                    }
                }
            }

            Text(
                text = "常用类目快选",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = category == preset,
                        onClick = { category = preset },
                        label = { Text(preset) }
                    )
                }
            }

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("补贴 / 扣罚类目") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adjustment_category_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("金额 (元)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("adjustment_amount_input")
                )
                OutlinedTextField(
                    value = recordDate,
                    onValueChange = { recordDate = it },
                    label = { Text("日期") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showInnerDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "选择日期",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("adjustment_date_input")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("50", "100", "200", "300", "500").forEach { quickAmt ->
                    SuggestionChip(
                        onClick = { amountText = quickAmt },
                        label = { Text("¥$quickAmt") }
                    )
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("说明 / 备注（选填）") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adjustment_reason_input")
            )

            errorMsg?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = glass.deductionFg)
            }

            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val dateRegex = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
                    if (!dateRegex.matches(recordDate.trim())) {
                        errorMsg = "日期格式应为 YYYY-MM-DD"
                        return@Button
                    }
                    if (category.trim().isEmpty()) {
                        errorMsg = "请填写补贴或扣罚类目"
                        return@Button
                    }
                    if (amt <= 0.0) {
                        errorMsg = "请输入大于 0 的金额"
                        return@Button
                    }
                    onSave(
                        AdjustmentRecord(
                            id = initialRecord?.id ?: "",
                            recordDate = recordDate.trim(),
                            monthKey = recordDate.trim().substring(0, 7),
                            type = type.name,
                            category = category.trim(),
                            amount = amt,
                            reason = reason.trim(),
                            createdAt = initialRecord?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_adjustment_button")
            ) {
                Text(
                    text = if (initialRecord == null) "保存记录" else "保存修改",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showInnerDatePicker) {
        LiquidGlassCalendarSheet(
            initialDate = recordDate,
            dailyQuickStats = dailyQuickStats,
            confirmButtonLabel = "使用该日期",
            onDismiss = { showInnerDatePicker = false },
            onDateConfirmed = { picked ->
                recordDate = picked
                showInnerDatePicker = false
            }
        )
    }
}
