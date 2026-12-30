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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.DailyLessonsData
import com.example.data.curriculum.PersianUtils
import com.example.data.model.AppScreen
import com.example.data.model.DayProgress
import com.example.data.model.LessonDetail
import com.example.data.model.MainUiState
import com.example.data.model.SubjectType
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.KpiCard
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PillBadge
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectEnglishSoft
import com.example.ui.theme.SubjectGerman
import com.example.ui.theme.SubjectGermanSoft
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectMathSoft
import com.example.ui.theme.SubjectPython
import com.example.ui.theme.SubjectPythonSoft
import com.example.ui.theme.SubjectReview
import com.example.ui.theme.SubjectReviewSoft
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@Composable
fun DashboardScreen(
    state: MainUiState,
    nextExamPair: Pair<String, Int>,
    onOpenDaily: () -> Unit,
    onSelectDay: (Int, Boolean) -> Unit,
    onToggleSubject: (SubjectType) -> Unit,
    onToggleReview: () -> Unit,
    onToggleOptional: () -> Unit,
    onOpenLessonModal: (LessonDetail) -> Unit,
    onSelectTimerPreset: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDay = state.selectedDay.coerceIn(1, 365)
    val dayProgress = state.progressMap[selectedDay] ?: DayProgress(day = selectedDay)
    val curriculum = remember(selectedDay, state.settings) {
        DailyLessonsData.getDayCurriculum(selectedDay, state.settings)
    }
    val jalaliDate = remember(state.settings.startDateIso, selectedDay) {
        PersianUtils.getFormattedStartDateOffset(state.settings.startDateIso, selectedDay)
    }
    val weekStart = remember(selectedDay) {
        val block = (selectedDay - 1) / 7
        (block * 7 + 1).coerceIn(1, 359)
    }
    val weekDays = remember(weekStart) {
        (weekStart..(weekStart + 6).coerceAtMost(365)).toList()
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Card
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1A1512),
                                ObsidianCard,
                                Color(0xFF14141F)
                            )
                        )
                    )
                    .border(1.dp, BrandOrangeBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = "روز ${PersianUtils.toFa(selectedDay)} از ۳۶۵",
                                backgroundColor = BrandOrangeSoft,
                                contentColor = BrandOrangeHover,
                                borderColor = BrandOrangeBorder
                            )
                            PillBadge(
                                text = curriculum.monthName,
                                backgroundColor = ObsidianCardElevated,
                                contentColor = TextMuted,
                                borderColor = ObsidianBorder
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "سلام ${state.settings.displayName}!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${curriculum.themeTitle} • $jalaliDate",
                            style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                            color = TextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onOpenDaily,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandOrange,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_start_today_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "شروع درس‌های امروز",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    CircularProgressRing(
                        progress = state.analytics.completedDays / 365f,
                        percentValue = state.analytics.yearPercent,
                        size = 92.dp,
                        strokeWidth = 9.dp,
                        subtitle = "پیشرفت کل"
                    )
                }
            }
        }

        // 2. 4 KPI Cards (Responsive 2x2 on phone, 4x1 on tablet)
        item(key = "kpis") {
            val a = state.analytics
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 680.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiCard(
                            title = "روزهای تکمیل‌شده",
                            value = "${PersianUtils.toFa(a.completedDays)} / ۳۶۵",
                            subtitle = "${PersianUtils.toFa(a.partialDays)} روز نیمه‌کامل",
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = BrandOrange,
                            accentSoft = BrandOrangeSoft,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "زنجیره تمرکز",
                            value = "${PersianUtils.toFa(a.currentStreak)} روز",
                            subtitle = "بهترین: ${PersianUtils.toFa(a.bestStreak)} روز",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = Color(0xFFF97316),
                            accentSoft = Color(0x22F97316),
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "جلسات و پروژه‌ها",
                            value = "${PersianUtils.toFa(a.completedSessions)} جلسه",
                            subtitle = "${PersianUtils.toFa(a.completedProjects)} از ۱۲ پروژه",
                            icon = Icons.Rounded.AutoAwesome,
                            accentColor = SubjectEnglish,
                            accentSoft = SubjectEnglishSoft,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "آزمون بعدی",
                            value = if (nextExamPair.second == 0) "امروز!" else "${PersianUtils.toFa(nextExamPair.second)} روز مانده",
                            subtitle = nextExamPair.first,
                            icon = Icons.Rounded.Quiz,
                            accentColor = StatusInfo,
                            accentSoft = StatusInfoSoft,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiCard(
                                title = "روزهای تکمیل‌شده",
                                value = "${PersianUtils.toFa(a.completedDays)} / ۳۶۵",
                                subtitle = "${PersianUtils.toFa(a.partialDays)} روز نیمه‌کامل",
                                icon = Icons.Rounded.CheckCircle,
                                accentColor = BrandOrange,
                                accentSoft = BrandOrangeSoft,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "زنجیره تمرکز",
                                value = "${PersianUtils.toFa(a.currentStreak)} روز",
                                subtitle = "بهترین: ${PersianUtils.toFa(a.bestStreak)} روز",
                                icon = Icons.Rounded.LocalFireDepartment,
                                accentColor = Color(0xFFF97316),
                                accentSoft = Color(0x22F97316),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiCard(
                                title = "جلسات و پروژه‌ها",
                                value = "${PersianUtils.toFa(a.completedSessions)} جلسه",
                                subtitle = "${PersianUtils.toFa(a.completedProjects)} از ۱۲ پروژه",
                                icon = Icons.Rounded.AutoAwesome,
                                accentColor = SubjectEnglish,
                                accentSoft = SubjectEnglishSoft,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = "آزمون بعدی",
                                value = if (nextExamPair.second == 0) "امروز!" else "${PersianUtils.toFa(nextExamPair.second)} روز مانده",
                                subtitle = nextExamPair.first,
                                icon = Icons.Rounded.Quiz,
                                accentColor = StatusInfo,
                                accentSoft = StatusInfoSoft,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Daily 4+1 Checklist
        item(key = "checklist") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "چک‌لیست روزانه (روز ${PersianUtils.toFa(selectedDay)})",
                        style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    PillBadge(
                        text = "${PersianUtils.toFa(dayProgress.completedCoreCount)} از ۴ بخش اصلی",
                        backgroundColor = if (dayProgress.isCoreCompleted) StatusSuccessSoft else BrandOrangeSoft,
                        contentColor = if (dayProgress.isCoreCompleted) StatusSuccess else BrandOrange,
                        borderColor = if (dayProgress.isCoreCompleted) StatusSuccess.copy(0.4f) else BrandOrangeBorder
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                ChecklistRowItem(
                    title = "ریاضی — ${curriculum.mathLesson.title}",
                    durationMin = state.settings.mathDurationMin,
                    checked = dayProgress.math,
                    accent = SubjectMath,
                    accentSoft = SubjectMathSoft,
                    icon = Icons.Rounded.Functions,
                    onToggleCheck = { onToggleSubject(SubjectType.MATH) },
                    onOpenLesson = { onOpenLessonModal(curriculum.mathLesson) },
                    testTag = "check_math_row"
                )
                Spacer(modifier = Modifier.height(8.dp))
                ChecklistRowItem(
                    title = "پایتون — ${curriculum.pythonLesson.title}",
                    durationMin = state.settings.pythonDurationMin,
                    checked = dayProgress.python,
                    accent = SubjectPython,
                    accentSoft = SubjectPythonSoft,
                    icon = Icons.Rounded.Code,
                    onToggleCheck = { onToggleSubject(SubjectType.PYTHON) },
                    onOpenLesson = { onOpenLessonModal(curriculum.pythonLesson) },
                    testTag = "check_python_row"
                )
                Spacer(modifier = Modifier.height(8.dp))
                ChecklistRowItem(
                    title = "انگلیسی — ${curriculum.englishLesson.title}",
                    durationMin = state.settings.englishDurationMin,
                    checked = dayProgress.english,
                    accent = SubjectEnglish,
                    accentSoft = SubjectEnglishSoft,
                    icon = Icons.Rounded.Translate,
                    onToggleCheck = { onToggleSubject(SubjectType.ENGLISH) },
                    onOpenLesson = { onOpenLessonModal(curriculum.englishLesson) },
                    testTag = "check_english_row"
                )
                Spacer(modifier = Modifier.height(8.dp))
                ChecklistRowItem(
                    title = "مرور و یادداشت کلیدی روز",
                    durationMin = state.settings.reviewDurationMin,
                    checked = dayProgress.review,
                    accent = SubjectReview,
                    accentSoft = SubjectReviewSoft,
                    icon = Icons.Rounded.MenuBook,
                    onToggleCheck = onToggleReview,
                    onOpenLesson = onOpenDaily,
                    actionLabel = "یادداشت",
                    testTag = "check_review_row"
                )
                if (state.settings.enableGermanOptional) {
                    Spacer(modifier = Modifier.height(8.dp))
                    ChecklistRowItem(
                        title = "بخش اختیاری: زبان آلمانی (A1)",
                        durationMin = state.settings.optionalDurationMin,
                        checked = dayProgress.optional,
                        accent = SubjectGerman,
                        accentSoft = SubjectGermanSoft,
                        icon = Icons.Rounded.AutoAwesome,
                        onToggleCheck = onToggleOptional,
                        onOpenLesson = null,
                        testTag = "check_german_row"
                    )
                }
            }
        }

        // 4. 7-Day Week Strip
        item(key = "week_strip") {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "نوار ۷ روز این هفته",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        onClick = { onNavigate(AppScreen.CALENDAR) },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCardElevated,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.testTag("week_strip_calendar_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تقویم کامل", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(weekDays, key = { it }) { d ->
                        val p = state.progressMap[d]
                        val isDone = p?.isCoreCompleted == true
                        val isPartial = (p?.completedCoreCount ?: 0) in 1..3
                        val isSelected = d == selectedDay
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
                        Surface(
                            onClick = { onSelectDay(d, false) },
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, border),
                            modifier = Modifier
                                .width(64.dp)
                                .height(70.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = PersianUtils.getWeekdayName(state.settings.startDateIso, d).take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = PersianUtils.toFa(d),
                                    style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                                    color = fg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (isDone && !isSelected) {
                                    Text(
                                        text = "✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Built-in Focus Timer
        item(key = "focus_timer") {
            val timer = state.timerState
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "تایمر تمرکز",
                                tint = BrandOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تایمر تمرکز مطالعه",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (timer.isRunning) "در حال تمرکز عمیق..." else "یک بازه زمانی انتخاب کن",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                    Text(
                        text = PersianUtils.formatTimer(timer.remainingSeconds),
                        style = MaterialTheme.typography.headlineMedium.merge(TabularNumberStyle).copy(fontSize = 26.sp),
                        color = if (timer.isRunning) BrandOrange else TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Preset buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 25, 45).forEach { mins ->
                        val active = timer.selectedPresetMin == mins
                        Surface(
                            onClick = { onSelectTimerPreset(mins) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) BrandOrangeSoft else ObsidianCardElevated,
                            border = BorderStroke(1.dp, if (active) BrandOrange else ObsidianBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("timer_preset_$mins")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${PersianUtils.toFa(mins)} دقیقه",
                                    style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle),
                                    color = if (active) BrandOrangeHover else TextMuted,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("timer_start_pause_button")
                    ) {
                        Icon(
                            imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (timer.isRunning) "توقف موقت" else "شروع تمرکز",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onResetTimer,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("timer_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "بازنشانی تایمر",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRowItem(
    title: String,
    durationMin: Int,
    checked: Boolean,
    accent: Color,
    accentSoft: Color,
    icon: ImageVector,
    onToggleCheck: () -> Unit,
    onOpenLesson: (() -> Unit)?,
    actionLabel: String = "درس",
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) StatusSuccessSoft.copy(alpha = 0.5f) else ObsidianCardElevated)
            .border(
                width = 1.dp,
                color = if (checked) StatusSuccess.copy(alpha = 0.45f) else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onToggleCheck() }
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (checked) StatusSuccess else Color.Transparent)
                .border(2.dp, if (checked) StatusSuccess else TextSubtle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "انجام شد",
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (checked) TextPrimary.copy(alpha = 0.85f) else TextPrimary,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = TextSubtle,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${PersianUtils.toFa(durationMin)} دقیقه",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = TextSubtle
                )
            }
        }
        if (onOpenLesson != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                onClick = onOpenLesson,
                shape = RoundedCornerShape(10.dp),
                color = accentSoft,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
