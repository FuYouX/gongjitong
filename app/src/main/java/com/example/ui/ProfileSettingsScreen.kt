package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PersonalProfile
import com.example.data.PieceItem
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.PersonalDashboardData
import java.util.Locale

@Composable
fun ProfileSettingsScreen(
    data: PersonalDashboardData,
    onSaveProfile: (PersonalProfile) -> Unit,
    onSavePieceItem: (PieceItem) -> Unit,
    onDeletePieceItem: (PieceItem) -> Unit,
    themeStyle: AppThemeStyle = AppThemeStyle.GLASS,
    onThemeStyleChange: (AppThemeStyle) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {}
) {
    val glass = LocalGlassPalette.current
    var showProfileDialog by remember { mutableStateOf(false) }
    var editingPieceItem by remember { mutableStateOf<PieceItem?>(null) }
    var showPieceDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<PieceItem?>(null) }
    // 粒子消散删除：确认后消散+合拢，播完真删
    val dissolveDelete = rememberDissolveDelete({ it.id }, onDeletePieceItem)

    // 消散中途计件项离开列表时，直接真删，防止状态卡死
    LaunchedEffect(data.pieceItems, dissolveDelete.dissolving?.id) {
        dissolveDelete.commitIfMissing(data.pieceItems.map { it.id })
    }

    val profile = data.profile

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "profile_card") {
            LiquidGlassCard(
                cornerRadius = 22.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "个人档案头像",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = profile.workerName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = profile.jobTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { showProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("设置薪资")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricMiniTile(
                            label = "月度底薪",
                            value = formatMoney(profile.baseSalary),
                            accent = MaterialTheme.colorScheme.primary,
                            tileColor = glass.tileBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "标准时薪",
                            value = "${formatMoney(profile.hourlyRate)}/h",
                            accent = glass.subsidyFg,
                            tileColor = glass.tileGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricMiniTile(
                            label = "默认加班倍率",
                            value = "${String.format(Locale.US, "%.1f", profile.overtimeMultiplier)}x",
                            accent = glass.amberFg,
                            tileColor = glass.tileYellow,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "月薪目标",
                            value = formatMoney(profile.monthlyGoal),
                            accent = glass.hybridFg,
                            tileColor = glass.tileBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item(key = "theme_style_card") {
            ThemeStyleCard(
                themeStyle = themeStyle,
                onThemeStyleChange = onThemeStyleChange,
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )
        }

        item(key = "catalog_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "我的常用计件单价库",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "记工时一键点选自动带出单价（共 ${data.pieceItems.size} 项）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                OutlinedButton(
                    onClick = {
                        editingPieceItem = null
                        showPieceDialog = true
                    },
                    modifier = Modifier.testTag("add_piece_item_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("新增单价", maxLines = 1)
                }
            }
        }

        if (data.pieceItems.isEmpty()) {
            item(key = "empty_piece_items") {
                EmptyStatePanel(
                    icon = Icons.Filled.Inventory2,
                    title = "还没有保存常用计件单价",
                    subtitle = "添加您日常负责的工序和单价，每天记工只需填数量"
                )
            }
        } else {
            items(data.pieceItems, key = { it.id }) { item ->
                val isDissolving = dissolveDelete.isDissolving(item)
                ParticleDissolveBox(
                    dissolving = isDissolving,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    onDissolveFinished = { dissolveDelete.finish(item) }
                ) {
                    PieceItemRowCard(
                        item = item,
                        enabled = !isDissolving,
                        onEdit = {
                            editingPieceItem = item
                            showPieceDialog = true
                        },
                        onDelete = {
                            if (!dissolveDelete.isBusy) deleteCandidate = item
                        }
                    )
                }
            }
        }

        item(key = "offline_privacy_card") {
            LiquidGlassCard(
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "本地隐私储存",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "纯本地离线储存 · 无需登录",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "您的记工记录、工价与补贴扣罚均安全保存在手机本地，不上传任何服务器，可随时在「账单」页导出 Excel 备份。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showProfileDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showProfileDialog = false
            }
        )
    }

    if (showPieceDialog) {
        EditPieceItemDialog(
            initialItem = editingPieceItem,
            onDismiss = { showPieceDialog = false },
            onSave = { item ->
                onSavePieceItem(item)
                showPieceDialog = false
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
            title = { Text("删除常用计件项？") },
            text = { Text("确定要从单价库删除「${target.name}」吗？已保存的历史记工记录不会受影响。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteCandidate = null
                        dissolveDelete.start(target)
                    },
                    modifier = Modifier.testTag("confirm_delete_piece_item")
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
private fun PieceItemRowCard(
    item: PieceItem,
    enabled: Boolean = true,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val glass = LocalGlassPalette.current
    LiquidGlassCard(
        cornerRadius = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("piece_item_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.category.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = glass.chipFill,
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "¥${String.format(Locale.US, "%.2f", item.unitPrice)} / ${item.unitLabel}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row {
                IconButton(
                    onClick = onEdit,
                    enabled = enabled,
                    modifier = Modifier.testTag("edit_piece_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "编辑计件项",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    enabled = enabled,
                    modifier = Modifier.testTag("delete_piece_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "删除计件项",
                        tint = glass.deductionFg
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: PersonalProfile,
    onDismiss: () -> Unit,
    onSave: (PersonalProfile) -> Unit
) {
    val glass = LocalGlassPalette.current
    var name by remember { mutableStateOf(profile.workerName) }
    var jobTitle by remember { mutableStateOf(profile.jobTitle) }
    var baseSalary by remember { mutableStateOf(profile.baseSalary.toString()) }
    var hourlyRate by remember { mutableStateOf(profile.hourlyRate.toString()) }
    var overtimeMult by remember { mutableStateOf(profile.overtimeMultiplier.toString()) }
    var monthlyGoal by remember { mutableStateOf(profile.monthlyGoal.toString()) }

    AlertDialog(
        containerColor = glass.dialogFill,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.border(1.dp, glass.borderMid, RoundedCornerShape(28.dp)),
        onDismissRequest = onDismiss,
        title = { Text("设置个人薪资标准", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("称呼 / 记工本名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("岗位 / 工种") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = baseSalary,
                    onValueChange = { baseSalary = it },
                    label = { Text("月度固定底薪 (元，无底薪填 0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = hourlyRate,
                        onValueChange = { hourlyRate = it },
                        label = { Text("标准时薪 (元/h)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = overtimeMult,
                        onValueChange = { overtimeMult = it },
                        label = { Text("加班倍率") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = monthlyGoal,
                    onValueChange = { monthlyGoal = it },
                    label = { Text("月薪目标 (元，用于首页进度条)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            workerName = name.trim().ifBlank { "我的记工本" },
                            jobTitle = jobTitle.trim().ifBlank { "计件员工" },
                            baseSalary = baseSalary.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            hourlyRate = hourlyRate.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            overtimeMultiplier = overtimeMult.toDoubleOrNull()?.coerceIn(1.0, 5.0) ?: 1.5,
                            monthlyGoal = monthlyGoal.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        )
                    )
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("保存设置")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun EditPieceItemDialog(
    initialItem: PieceItem?,
    onDismiss: () -> Unit,
    onSave: (PieceItem) -> Unit
) {
    val glass = LocalGlassPalette.current
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "") }
    var unitPrice by remember {
        mutableStateOf(if (initialItem != null && initialItem.unitPrice > 0) initialItem.unitPrice.toString() else "")
    }
    var unitLabel by remember { mutableStateOf(initialItem?.unitLabel ?: "件") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        containerColor = glass.dialogFill,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.border(1.dp, glass.borderMid, RoundedCornerShape(28.dp)),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) "新增常用计件单价" else "修改计件单价",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("工序 / 产品名称") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("piece_item_name_input")
                )
                OutlinedTextField(
                    colors = dialogTextFieldColors(),
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("分类（选填，如：装配、包装、车缝）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        colors = dialogTextFieldColors(),
                        value = unitPrice,
                        onValueChange = { unitPrice = it },
                        label = { Text("计件单价 (元)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("piece_item_price_input")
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
                errorMsg?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = glass.deductionFg)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = unitPrice.toDoubleOrNull() ?: -1.0
                    if (name.trim().isEmpty()) {
                        errorMsg = "请填写工序或产品名称"
                        return@Button
                    }
                    if (price < 0.0) {
                        errorMsg = "请填写有效的单价"
                        return@Button
                    }
                    onSave(
                        PieceItem(
                            id = initialItem?.id ?: "",
                            name = name.trim(),
                            category = category.trim(),
                            unitPrice = price,
                            unitLabel = unitLabel.trim().ifBlank { "件" },
                            createdAt = initialItem?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_piece_item_button")
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/** Theme style picker: 4 switchable visual themes + light/dark mode. */
@Composable
private fun ThemeStyleCard(
    themeStyle: AppThemeStyle,
    onThemeStyleChange: (AppThemeStyle) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    LiquidGlassCard(
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "界面主题",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "切换即时生效并自动保存；深海夜蓝为深色主题，优先于深浅色模式",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AppThemeStyle.entries.chunked(2).forEach { rowStyles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowStyles.forEach { style ->
                        ThemeStyleOption(
                            style = style,
                            selected = style == themeStyle,
                            onClick = { onThemeStyleChange(style) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowStyles.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = mode == themeMode
                    Surface(
                        onClick = { onThemeModeChange(mode) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 9.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeStyleOption(
    style: AppThemeStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatch = when (style) {
        AppThemeStyle.CYAN -> listOf(Color(0xFF06B6D4), Color(0xFF0284C7), Color(0xFF2563EB))
        AppThemeStyle.DEEP_SEA -> listOf(Color(0xFF164E63), Color(0xFF0C4A6E), Color(0xFF38BDF8))
        AppThemeStyle.GLASS -> listOf(Color(0xFFA5F3FC), Color(0xFFBFDBFE), Color(0xFFDDD6FE))
        AppThemeStyle.MONO -> listOf(Color(0xFFFAFAFA), Color(0xFFA3A3A3), Color(0xFF171717))
    }
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("theme_style_${style.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(swatch))
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "已选主题",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(18.dp)
                )
            }
        }
        Text(
            text = style.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = style.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
