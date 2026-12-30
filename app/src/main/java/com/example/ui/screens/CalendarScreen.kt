package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianMonthInfo
import com.example.data.curriculum.PersianUtils
import com.example.data.model.DayProgress
import com.example.data.model.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@Composable
fun CalendarScreen(
    state: MainUiState,
    onSelectMonthFilter: (Int) -> Unit,
    onOpenDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFilter = state.selectedMonthFilter.coerceIn(0, 12)
    val monthsToDisplay = remember(activeFilter) {
        if (activeFilter == 0) {
            PersianUtils.PERSIAN_MONTHS
        } else {
            listOf(PersianUtils.PERSIAN_MONTHS[(activeFilter - 1).coerceIn(0, 11)])
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "تقویم ۳۶۵ روزه",
                subtitle = "روی هر روز بزن تا مستقیم وارد درس‌های همان روز شوی."
            )
        }

        // Legend
        item(key = "legend") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = BrandOrange, label = "تکمیل‌شده")
                LegendItem(color = TextPrimary, label = "انتخاب‌شده")
                LegendItem(color = BrandOrangeSoft, borderColor = BrandOrangeBorder, label = "نیمه‌کامل")
                LegendItem(color = ObsidianCardElevated, borderColor = ObsidianBorder, label = "باقیمانده")
            }
        }

        // Month Filter Chips
        item(key = "month_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "all") {
                    FilterChipItem(
                        label = "کل سال",
                        selected = activeFilter == 0,
                        onClick = { onSelectMonthFilter(0) },
                        testTag = "calendar_filter_all"
                    )
                }
                items(PersianUtils.PERSIAN_MONTHS, key = { it.index }) { m ->
                    FilterChipItem(
                        label = m.name,
                        selected = activeFilter == m.index + 1,
                        onClick = { onSelectMonthFilter(m.index + 1) },
                        testTag = "calendar_filter_month_${m.index + 1}"
                    )
                }
            }
        }

        // Month Cards with responsive grid cells
        items(monthsToDisplay, key = { it.index }) { month ->
            MonthCalendarCard(
                month = month,
                selectedDay = state.selectedDay,
                progressMap = state.progressMap,
                onOpenDay = onOpenDay
            )
        }
    }
}

@Composable
private fun MonthCalendarCard(
    month: PersianMonthInfo,
    selectedDay: Int,
    progressMap: Map<Int, DayProgress>,
    onOpenDay: (Int) -> Unit
) {
    val endDay = (month.startDay + month.days - 1).coerceAtMost(365)
    val completedInMonth = remember(progressMap, month) {
        var count = 0
        for (d in month.startDay..endDay) {
            if (progressMap[d]?.isCoreCompleted == true) count++
        }
        count
    }
    val pct = ((completedInMonth * 100f) / month.days).toInt().coerceIn(0, 100)

    ObsidianCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ماه ${PersianUtils.toFa(month.index + 1)}: ${month.name}",
                    style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "روز ${PersianUtils.toFa(month.startDay)} تا ${PersianUtils.toFa(endDay)}",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = TextSubtle
                )
            }
            Text(
                text = "${PersianUtils.toFa(completedInMonth)} / ${PersianUtils.toFa(month.days)} (${PersianUtils.toFaPercent(pct)})",
                style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                color = if (completedInMonth > 0) BrandOrangeHover else TextMuted,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { completedInMonth.toFloat() / month.days.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = BrandOrange,
            trackColor = ObsidianCardElevated
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Responsive 7-column grid (safe on compact phones without overflow or clipping)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 560.dp) 10 else 7
            val rows = (month.days + cols - 1) / cols
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until cols) {
                            val offset = r * cols + c
                            if (offset < month.days) {
                                val absDay = month.startDay + offset
                                val p = progressMap[absDay]
                                val isDone = p?.isCoreCompleted == true
                                val isPartial = (p?.completedCoreCount ?: 0) in 1..3
                                val isSelected = absDay == selectedDay

                                val bg = when {
                                    isSelected -> TextPrimary
                                    isDone -> BrandOrange
                                    isPartial -> BrandOrangeSoft
                                    else -> ObsidianCardElevated
                                }
                                val fg = when {
                                    isSelected -> Color(0xFF09090C)
                                    isDone -> TextPrimary
                                    isPartial -> BrandOrangeHover
                                    else -> TextMuted
                                }
                                val border = when {
                                    isSelected -> TextPrimary
                                    isDone -> BrandOrange
                                    isPartial -> BrandOrangeBorder
                                    else -> ObsidianBorder
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .border(1.dp, border, RoundedCornerShape(10.dp))
                                        .clickable { onOpenDay(absDay) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = PersianUtils.toFa(offset + 1),
                                        style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                                        color = fg,
                                        fontWeight = if (isSelected || isDone) FontWeight.ExtraBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) BrandOrange else ObsidianCardElevated,
        border = BorderStroke(1.dp, if (selected) BrandOrange else ObsidianBorder),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextMuted,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    borderColor: Color = color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, borderColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1
        )
    }
}
