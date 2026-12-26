package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseRecord
import com.example.data.PersonalDailySummary
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DayQuickInfo
import kotlin.math.abs

private val EXPENSE_CATEGORY_PRESETS = listOf(
    "餐饮吃饭", "交通通勤", "房租水电", "日用购物", "烟酒零食", "话费网费", "人情往来", "其他支出"
)

fun formatSignedMoney(amount: Double): String {
    val prefix = if (amount < 0.0) "-" else ""
    return "$prefix${formatMoney(abs(amount))}"
}

/**
 * Liquid Glass Daily Cashflow Card showing:
 *   当日工资  -  当日支出  =  当日剩余
 * Plus a clean bottom strip with piece/hour stats and a direct "+ 记支出" pill button.
 */
@Composable
fun DailyCashflowCard(
    summary: PersonalDailySummary,
    onAddExpense: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val isPositive = summary.netRemaining >= 0.0
    val remainingColor = if (isPositive) glass.subsidyFg else glass.deductionFg

    LiquidGlassCard(
        cornerRadius = 20.dp,
        borderTint = remainingColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_cashflow_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "当日收支结余",
                        tint = remainingColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "当日工资与支出结余",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    onClick = onAddExpense,
                    shape = RoundedCornerShape(12.dp),
                    color = glass.deductionBg,
                    modifier = Modifier.testTag("quick_add_expense_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "记一笔支出",
                            tint = glass.deductionFg,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "记支出",
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.deductionFg,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CashflowCell(
                    label = "当日工资",
                    value = formatMoney(summary.totalEarnings),
                    valueColor = MaterialTheme.colorScheme.primary,
                    bgColor = glass.chipFill,
                    modifier = Modifier.weight(1f)
                )
                CashflowCell(
                    label = "当日支出",
                    value = "-${formatMoney(summary.expenseTotal)}",
                    valueColor = glass.deductionFg,
                    bgColor = glass.deductionBg.copy(alpha = if (glass.isDark) 0.30f else 0.35f),
                    modifier = Modifier.weight(1f)
                )
                CashflowCell(
                    label = "当日剩余",
                    value = formatSignedMoney(summary.netRemaining),
                    valueColor = remainingColor,
                    bgColor = if (isPositive) {
                        glass.subsidyBg.copy(alpha = if (glass.isDark) 0.32f else 0.40f)
                    } else {
                        glass.deductionBg.copy(alpha = if (glass.isDark) 0.32f else 0.40f)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "合格 ${summary.qualifiedPieces} 件 · 工时 ${formatHours(summary.totalHours)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "支出 ${summary.expenseCount} 笔",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CashflowCell(
    label: String,
    value: String,
    valueColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DailyExpensesCard(
    date: String,
    expenses: List<ExpenseRecord>,
    totalExpense: Double,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseRecord) -> Unit,
    dissolvingExpenseId: String? = null,
    onExpenseDissolveFinished: (ExpenseRecord) -> Unit = {},
    onDeleteExpense: (ExpenseRecord) -> Unit
) {
    val glass = LocalGlassPalette.current
    LiquidGlassCard(
        cornerRadius = 20.dp,
        borderTint = if (expenses.isNotEmpty()) glass.deductionFg else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_expenses_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = "当日支出明细",
                        tint = glass.deductionFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "当日支出明细 (${expenses.size}笔)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "-${formatMoney(totalExpense)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                    color = glass.deductionFg,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (expenses.isEmpty()) {
                Surface(
                    onClick = onAddExpense,
                    shape = RoundedCornerShape(14.dp),
                    color = glass.chipFill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_add_expense_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$date 暂无支出，点击记一笔日常开销",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                expenses.forEachIndexed { idx, expense ->
                    val isDissolving = dissolvingExpenseId == expense.id
                    ParticleDissolveBox(
                        dissolving = isDissolving,
                        accentColor = glass.deductionFg,
                        modifier = Modifier.fillMaxWidth(),
                        onDissolveFinished = { onExpenseDissolveFinished(expense) }
                    ) {
                    Column {
                    if (idx > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        Spacer(Modifier.height(10.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expense_row_${expense.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(glass.deductionFg)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = expense.category,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (expense.notes.isNotBlank()) {
                                Text(
                                    text = expense.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "-${formatMoney(expense.amount)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = glass.deductionFg,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        IconButton(
                            onClick = { onEditExpense(expense) },
                            enabled = !isDissolving,
                            modifier = Modifier.testTag("edit_expense_${expense.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "编辑支出",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDeleteExpense(expense) },
                            enabled = !isDissolving,
                            modifier = Modifier.testTag("delete_expense_${expense.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "删除支出",
                                tint = glass.deductionFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalExpenseSheet(
    initialExpense: ExpenseRecord?,
    selectedDate: String,
    dailyQuickStats: Map<String, DayQuickInfo>,
    onDismiss: () -> Unit,
    onSave: (ExpenseRecord) -> Unit
) {
    val glass = LocalGlassPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recordDate by remember { mutableStateOf(initialExpense?.recordDate ?: selectedDate) }
    var showInnerDatePicker by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(initialExpense?.category ?: EXPENSE_CATEGORY_PRESETS.first()) }
    var amountText by remember {
        mutableStateOf(if (initialExpense != null && initialExpense.amount > 0.0) initialExpense.amount.toString() else "")
    }
    var notes by remember { mutableStateOf(initialExpense?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val dayStats = dailyQuickStats[recordDate]
    val dayEarnings = dayStats?.totalEarnings ?: 0.0
    val existingExpense = (dayStats?.expenseTotal ?: 0.0) -
        (if (initialExpense != null && initialExpense.recordDate == recordDate) initialExpense.amount else 0.0)
    val enteredAmount = amountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val projectedExpense = (existingExpense + enteredAmount).coerceAtLeast(0.0)
    val projectedRemaining = dayEarnings - projectedExpense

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
                text = if (initialExpense == null) "记录每日支出" else "修改支出记录",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "常用支出分类",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EXPENSE_CATEGORY_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = category == preset,
                        onClick = { category = preset },
                        label = { Text(preset, maxLines = 1) },
                        colors = dialogFilterChipColors(),
                        border = dialogFilterChipBorder(category == preset)
                    )
                }
            }

            OutlinedTextField(
                colors = dialogTextFieldColors(),
                value = category,
                onValueChange = { category = it },
                label = { Text("支出分类") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_category_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("支出金额 (元)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("expense_amount_input")
                )
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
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
                        .testTag("expense_date_input")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("15", "25", "35", "50", "100", "200").forEach { quickAmt ->
                    SuggestionChip(
                        onClick = { amountText = quickAmt },
                        label = { Text("¥$quickAmt") },
                        colors = dialogSuggestionChipColors(),
                        border = dialogSuggestionChipBorder()
                    )
                }
            }

            OutlinedTextField(
                colors = dialogTextFieldColors(),
                value = notes,
                onValueChange = { notes = it },
                label = { Text("备注（选填，如：午餐盒饭、电动车充电）") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_notes_input")
            )

            // Live Remaining Balance Preview
            val remainAccent = if (projectedRemaining >= 0.0) glass.subsidyFg else glass.deductionFg
            LiquidGlassCard(
                cornerRadius = 16.dp,
                tintColor = remainAccent,
                borderTint = remainAccent,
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
                            text = "扣掉本笔支出后当日剩余",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "工资 ${formatMoney(dayEarnings)} - 支出 ${formatMoney(projectedExpense)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = formatSignedMoney(projectedRemaining),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                        color = remainAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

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
                        errorMsg = "请填写支出分类"
                        return@Button
                    }
                    if (amt <= 0.0) {
                        errorMsg = "请输入大于 0 的支出金额"
                        return@Button
                    }
                    onSave(
                        ExpenseRecord(
                            id = initialExpense?.id ?: "",
                            recordDate = recordDate.trim(),
                            monthKey = recordDate.trim().substring(0, 7),
                            category = category.trim(),
                            amount = amt,
                            notes = notes.trim(),
                            createdAt = initialExpense?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_expense_button")
            ) {
                Text(
                    text = if (initialExpense == null) "保存支出" else "保存修改",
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
