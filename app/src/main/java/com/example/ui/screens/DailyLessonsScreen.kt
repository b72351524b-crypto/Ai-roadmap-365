package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.DailyLessonsData
import com.example.data.curriculum.PersianUtils
import com.example.data.model.DayProgress
import com.example.data.model.LessonDetail
import com.example.data.model.MainUiState
import com.example.data.model.SubjectType
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PillBadge
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusDanger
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
fun DailyLessonsScreen(
    state: MainUiState,
    onSelectDay: (Int) -> Unit,
    onToggleSubject: (SubjectType) -> Unit,
    onToggleReview: () -> Unit,
    onToggleOptional: () -> Unit,
    onOpenLessonModal: (LessonDetail) -> Unit,
    onMarkFullDayComplete: () -> Unit,
    onClearDayTicks: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDay = state.selectedDay.coerceIn(1, 365)
    val progress = state.progressMap[selectedDay] ?: DayProgress(day = selectedDay)
    val curriculum = remember(selectedDay, state.settings) {
        DailyLessonsData.getDayCurriculum(selectedDay, state.settings)
    }
    val jalaliDate = remember(state.settings.startDateIso, selectedDay) {
        PersianUtils.getFormattedStartDateOffset(state.settings.startDateIso, selectedDay)
    }

    var notesText by remember(selectedDay) { mutableStateOf(progress.notes) }
    LaunchedEffect(progress.notes, selectedDay) {
        if (notesText != progress.notes && notesText.isEmpty()) {
            notesText = progress.notes
        }
    }

    var showJumpDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Day Switcher Header
        item(key = "switcher") {
            ObsidianCard(borderColor = BrandOrangeBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (selectedDay > 1) onSelectDay(selectedDay - 1) },
                        enabled = selectedDay > 1,
                        modifier = Modifier.testTag("daily_prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_prev_day),
                            tint = if (selectedDay > 1) TextPrimary else TextSubtle
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showJumpDialog = true }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "روز ${PersianUtils.toFa(selectedDay)} از ۳۶۵",
                            style = MaterialTheme.typography.titleLarge.merge(TabularNumberStyle),
                            color = BrandOrangeHover,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${curriculum.monthName} (روز ${PersianUtils.toFa(curriculum.dayOfMonth)}) • $jalaliDate",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { if (selectedDay < 365) onSelectDay(selectedDay + 1) },
                        enabled = selectedDay < 365,
                        modifier = Modifier.testTag("daily_next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_next_day),
                            tint = if (selectedDay < 365) TextPrimary else TextSubtle
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillBadge(
                        text = if (curriculum.isReviewDay) "روز مرور هفتگی" else curriculum.themeTitle,
                        backgroundColor = if (curriculum.isReviewDay) SubjectReviewSoft else ObsidianCardElevated,
                        contentColor = if (curriculum.isReviewDay) SubjectReview else TextMuted,
                        borderColor = if (curriculum.isReviewDay) SubjectReview.copy(0.4f) else ObsidianBorder,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { showJumpDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        color = BrandOrangeSoft,
                        border = BorderStroke(1.dp, BrandOrangeBorder)
                    ) {
                        Text(
                            text = "رفتن به روز...",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandOrangeHover,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 3 Subject Cards
        item(key = "math_card") {
            SubjectLessonCard(
                lesson = curriculum.mathLesson,
                completed = progress.math,
                accent = SubjectMath,
                accentSoft = SubjectMathSoft,
                icon = Icons.Rounded.Functions,
                onToggleCompleted = { onToggleSubject(SubjectType.MATH) },
                onOpenDetail = { onOpenLessonModal(curriculum.mathLesson) },
                testTag = "daily_math_card"
            )
        }
        item(key = "python_card") {
            SubjectLessonCard(
                lesson = curriculum.pythonLesson,
                completed = progress.python,
                accent = SubjectPython,
                accentSoft = SubjectPythonSoft,
                icon = Icons.Rounded.Code,
                onToggleCompleted = { onToggleSubject(SubjectType.PYTHON) },
                onOpenDetail = { onOpenLessonModal(curriculum.pythonLesson) },
                testTag = "daily_python_card"
            )
        }
        item(key = "english_card") {
            SubjectLessonCard(
                lesson = curriculum.englishLesson,
                completed = progress.english,
                accent = SubjectEnglish,
                accentSoft = SubjectEnglishSoft,
                icon = Icons.Rounded.Translate,
                onToggleCompleted = { onToggleSubject(SubjectType.ENGLISH) },
                onOpenDetail = { onOpenLessonModal(curriculum.englishLesson) },
                testTag = "daily_english_card"
            )
        }

        // Review & Optional Toggles
        item(key = "toggles") {
            ObsidianCard {
                Text(
                    text = "بخش‌های تکمیلی روز",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleRow(
                    title = "مرور ۱۵ دقیقه‌ای پایان روز",
                    subtitle = "${PersianUtils.toFa(state.settings.reviewDurationMin)} دقیقه • جمع‌بندی و رفع اشکال",
                    checked = progress.review,
                    accent = SubjectReview,
                    accentSoft = SubjectReviewSoft,
                    icon = Icons.Rounded.MenuBook,
                    onToggle = onToggleReview,
                    testTag = "daily_review_switch"
                )
                if (state.settings.enableGermanOptional) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleRow(
                        title = "زبان آلمانی (اختیاری)",
                        subtitle = "${PersianUtils.toFa(state.settings.optionalDurationMin)} دقیقه • تمرین سبک روزانه",
                        checked = progress.optional,
                        accent = SubjectGerman,
                        accentSoft = SubjectGermanSoft,
                        icon = Icons.Rounded.AutoAwesome,
                        onToggle = onToggleOptional,
                        testTag = "daily_german_switch"
                    )
                }
            }
        }

        // Complete Day & Clear Ticks Actions
        item(key = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onMarkFullDayComplete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (progress.isCoreCompleted) StatusSuccess else BrandOrange,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("daily_complete_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (progress.isCoreCompleted) "روز تکمیل شد ✓" else "تکمیل کل روز",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onClearDayTicks,
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("daily_clear_ticks_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "پاک کردن تیک‌ها",
                        tint = StatusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("پاک کردن", color = StatusDanger, maxLines = 1)
                }
            }
        }

        // Persistent Daily Notes
        item(key = "notes") {
            ObsidianCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "یادداشت روزانه",
                        tint = BrandOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "یادداشت و خلاصه روز ${PersianUtils.toFa(selectedDay)}",
                        style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        onUpdateNotes(it)
                    },
                    placeholder = {
                        Text(
                            "نکته‌هایی که امروز یاد گرفتی یا سوال‌هایی که باید مرور کنی را اینجا بنویس...",
                            color = TextSubtle,
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    minLines = 3,
                    maxLines = 8,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandOrange,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCardElevated,
                        unfocusedContainerColor = ObsidianCardElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = BrandOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_notes_input")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ذخیره‌سازی خودکار و آفلاین روی گوشی انجام می‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSubtle
                )
            }
        }
    }

    if (showJumpDialog) {
        var inputVal by remember { mutableStateOf(selectedDay.toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = ObsidianCard,
            title = { Text("پرش به روز دلخواه (۱ تا ۳۶۵)", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = inputVal,
                    onValueChange = { raw -> inputVal = raw.filter { it.isDigit() }.take(3) },
                    label = { Text("شماره روز", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandOrange,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = inputVal.toIntOrNull()?.coerceIn(1, 365) ?: selectedDay
                        onSelectDay(target)
                        showJumpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                ) {
                    Text("برو به روز", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showJumpDialog = false },
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Text("انصراف", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun SubjectLessonCard(
    lesson: LessonDetail,
    completed: Boolean,
    accent: Color,
    accentSoft: Color,
    icon: ImageVector,
    onToggleCompleted: () -> Unit,
    onOpenDetail: () -> Unit,
    testTag: String
) {
    ObsidianCard(
        borderColor = if (completed) StatusSuccess.copy(alpha = 0.5f) else ObsidianBorder,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = lesson.subject.title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.subject.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${PersianUtils.toFa(lesson.durationMin)} دقیقه",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                            color = TextSubtle
                        )
                    }
                }
            }
            if (completed) {
                PillBadge(
                    text = "تکمیل‌شده ✓",
                    backgroundColor = StatusSuccessSoft,
                    contentColor = StatusSuccess,
                    borderColor = StatusSuccess.copy(0.4f)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = lesson.objective,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenDetail,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentSoft,
                    contentColor = accent
                ),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("مشاهده درس کامل", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Surface(
                onClick = onToggleCompleted,
                shape = RoundedCornerShape(12.dp),
                color = if (completed) StatusSuccess else ObsidianCardElevated,
                border = BorderStroke(1.dp, if (completed) StatusSuccess else ObsidianBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (completed) TextPrimary else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (completed) "انجام شد" else "ثبت تیک",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (completed) TextPrimary else TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    accentSoft: Color,
    icon: ImageVector,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCardElevated)
            .border(1.dp, if (checked) accent.copy(alpha = 0.45f) else ObsidianBorder, RoundedCornerShape(14.dp))
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle), color = TextSubtle)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = accent,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = ObsidianCard
            )
        )
    }
}
