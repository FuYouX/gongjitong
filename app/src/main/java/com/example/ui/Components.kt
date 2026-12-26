package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

/**
 * Themed colors for controls inside popups (AlertDialog / bottom sheets).
 * Material defaults use scheme outline/outlineVariant, which in the glass
 * themes are near-white and vanish on the dialog fill; these derive from
 * the palette instead so all 4 themes x light/dark stay readable.
 */
@Composable
fun dialogTextFieldColors(): TextFieldColors {
    val glass = LocalGlassPalette.current
    val scheme = MaterialTheme.colorScheme
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = scheme.onSurface,
        unfocusedTextColor = scheme.onSurface,
        // Container must match the popup fill exactly: the floating label
        // straddles the top border, so any container/dialog contrast shows
        // as a dark/light block behind the label text.
        focusedContainerColor = glass.dialogFill,
        unfocusedContainerColor = glass.dialogFill,
        disabledContainerColor = glass.dialogFill,
        cursorColor = scheme.primary,
        focusedBorderColor = scheme.primary,
        unfocusedBorderColor = scheme.onSurfaceVariant.copy(alpha = 0.45f),
        focusedLabelColor = scheme.primary,
        unfocusedLabelColor = scheme.onSurfaceVariant
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dialogFilterChipColors(): SelectableChipColors {
    val glass = LocalGlassPalette.current
    val scheme = MaterialTheme.colorScheme
    return FilterChipDefaults.filterChipColors(
        containerColor = glass.chipFill,
        labelColor = scheme.onSurfaceVariant,
        selectedContainerColor = glass.chipSelectedFill,
        selectedLabelColor = scheme.onSurface
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dialogFilterChipBorder(selected: Boolean): BorderStroke {
    val scheme = MaterialTheme.colorScheme
    return FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = scheme.onSurfaceVariant.copy(alpha = 0.35f),
        selectedBorderColor = scheme.primary.copy(alpha = 0.60f)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dialogSuggestionChipColors(): ChipColors {
    val glass = LocalGlassPalette.current
    return SuggestionChipDefaults.suggestionChipColors(
        containerColor = glass.quickChipBg,
        labelColor = glass.quickChipFg
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dialogSuggestionChipBorder(): BorderStroke {
    val scheme = MaterialTheme.colorScheme
    return SuggestionChipDefaults.suggestionChipBorder(
        enabled = true,
        borderColor = scheme.onSurfaceVariant.copy(alpha = 0.35f)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun dialogSegmentedButtonColors(): SegmentedButtonColors {
    val glass = LocalGlassPalette.current
    val scheme = MaterialTheme.colorScheme
    return SegmentedButtonDefaults.colors(
        activeContainerColor = glass.chipSelectedFill,
        activeContentColor = scheme.onSurface,
        inactiveContainerColor = glass.chipFill,
        inactiveContentColor = scheme.onSurfaceVariant,
        activeBorderColor = scheme.primary.copy(alpha = 0.55f),
        inactiveBorderColor = scheme.onSurfaceVariant.copy(alpha = 0.35f)
    )
}

fun formatMoney(amount: Double): String = "¥${String.format(Locale.US, "%,.2f", amount)}"
fun formatHours(hours: Double): String = "${String.format(Locale.US, "%.1f", hours)}h"
fun formatPercent(pct: Double): String = "${String.format(Locale.US, "%.1f", pct)}%"

@Composable
fun PeriodStepperBar(
    label: String,
    subtitle: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCenterClick: (() -> Unit)? = null,
    testTagPrefix: String
) {
    LiquidGlassCard(
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("${testTagPrefix}_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "上一周期",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                onClick = { onCenterClick?.invoke() },
                enabled = onCenterClick != null,
                color = Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("${testTagPrefix}_label")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("${testTagPrefix}_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "下一周期",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun MetricMiniTile(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    tileColor: Color? = null,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        cornerRadius = 22.dp,
        tintColor = tileColor,
        tintAlpha = 0.9f,
        borderTint = accent,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            AnimatedValueText(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        cornerRadius = 20.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class ChartBarItem(
    val label: String,
    val value: Double,
    val valueLabel: String,
    val isAccent: Boolean = false
)

@Composable
fun IndustrialBarChart(
    items: List<ChartBarItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val glass = LocalGlassPalette.current
    val maxValue = (items.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1.0)
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = glass.amberFg
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    val growth by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "chart_growth"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
        ) {
            val h = size.height
            val w = size.width
            for (step in 0..3) {
                val y = h * (step / 3f)
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val count = items.size
            val slotWidth = w / count.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.52f).coerceIn(14.dp.toPx(), 40.dp.toPx())
            val cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            items.forEachIndexed { idx, item ->
                val ratio = (item.value / maxValue).toFloat().coerceIn(0.05f, 1f)
                val barHeight = (h - 8.dp.toPx()) * ratio * growth
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = h - barHeight
                val brush = if (item.isAccent) {
                    Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.75f)))
                } else {
                    Brush.verticalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.72f)))
                }
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = cornerRadius
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.valueLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = if (item.isAccent) accentColor else primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
