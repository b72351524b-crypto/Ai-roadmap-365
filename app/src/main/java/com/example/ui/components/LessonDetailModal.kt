package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.curriculum.PersianUtils
import com.example.data.model.LessonDetail
import com.example.data.model.SubjectType
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.LatinTextStyle
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSidebar
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectEnglishSoft
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectMathSoft
import com.example.ui.theme.SubjectPython
import com.example.ui.theme.SubjectPythonSoft
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun LessonDetailModal(
    lesson: LessonDetail,
    isCompleted: Boolean,
    onDismiss: () -> Unit,
    onMarkLearned: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    val (accent, accentSoft) = when (lesson.subject) {
        SubjectType.MATH -> SubjectMath to SubjectMathSoft
        SubjectType.PYTHON -> SubjectPython to SubjectPythonSoft
        SubjectType.ENGLISH -> SubjectEnglish to SubjectEnglishSoft
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp)
                    .fillMaxHeight(0.92f),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianSidebar)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PillBadge(
                                    text = "${lesson.subject.title} • روز ${PersianUtils.toFa(lesson.day)}",
                                    backgroundColor = accentSoft,
                                    contentColor = accent,
                                    borderColor = accent.copy(alpha = 0.4f)
                                )
                                PillBadge(
                                    text = "${PersianUtils.toFa(lesson.durationMin)} دقیقه",
                                    backgroundColor = ObsidianCardElevated,
                                    contentColor = TextMuted,
                                    borderColor = ObsidianBorder
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("lesson_modal_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_modal),
                                tint = TextMuted
                            )
                        }
                    }

                    HorizontalDivider(color = ObsidianBorder)

                    // Scrollable Content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Objective
                        LessonInfoSection(
                            title = "هدف درس",
                            icon = Icons.Rounded.TrackChanges,
                            accent = accent,
                            content = lesson.objective
                        )

                        // Explanation
                        LessonInfoSection(
                            title = "توضیح ساده و روان",
                            icon = Icons.Rounded.MenuBook,
                            accent = BrandOrange,
                            content = lesson.explanation
                        )

                        // Python Code & Output (LTR isolated)
                        if (!lesson.codeSnippet.isNullOrBlank()) {
                            LtrCodeBlock(
                                title = "نمونه کد پایتون",
                                code = lesson.codeSnippet,
                                isOutput = false
                            )
                        }
                        if (!lesson.codeOutput.isNullOrBlank()) {
                            LtrCodeBlock(
                                title = "خروجی مورد انتظار",
                                code = lesson.codeOutput,
                                isOutput = true
                            )
                        }

                        // English Vocab
                        if (lesson.vocabList.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "واژگان کلیدی امروز",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SubjectEnglish
                                )
                                lesson.vocabList.forEach { item ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ObsidianCardElevated)
                                            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.meaning,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = item.word,
                                                    style = LatinTextStyle.copy(fontWeight = FontWeight.Bold),
                                                    color = SubjectEnglish
                                                )
                                            }
                                        }
                                        if (item.example.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = item.example,
                                                    style = LatinTextStyle,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Grammar note
                        if (!lesson.grammarNote.isNullOrBlank()) {
                            LessonInfoSection(
                                title = "نکته گرامری",
                                icon = Icons.Rounded.Lightbulb,
                                accent = SubjectEnglish,
                                content = lesson.grammarNote
                            )
                        }

                        // English Dialogue
                        if (lesson.dialogueLines.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "مکالمه کوتاه (بلند بخوان!)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SubjectEnglish
                                )
                                LtrTextContainer(lines = lesson.dialogueLines)
                            }
                        }

                        // Exercises
                        if (lesson.exercises.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ObsidianCardElevated)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = "تمرین‌ها",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "تمرین‌های عملی امروز",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                }
                                lesson.exercises.forEachIndexed { idx, ex ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "${PersianUtils.toFa(idx + 1)}.",
                                            style = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle),
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = ex,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Challenge
                        LessonInfoSection(
                            title = "چالش امتیازی",
                            icon = Icons.Rounded.EmojiEvents,
                            accent = BrandOrange,
                            content = lesson.challenge,
                            bgColor = BrandOrangeSoft,
                            borderColor = BrandOrangeBorder
                        )

                        // Mastery check
                        LessonInfoSection(
                            title = "معیار تسلط",
                            icon = Icons.Rounded.AutoAwesome,
                            accent = StatusSuccess,
                            content = lesson.masteryCheck,
                            bgColor = StatusSuccessSoft,
                            borderColor = StatusSuccess.copy(alpha = 0.35f)
                        )
                    }

                    HorizontalDivider(color = ObsidianBorder)

                    // Footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianSidebar)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("بستن", color = TextMuted)
                        }
                        Button(
                            onClick = {
                                onMarkLearned()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) StatusSuccess else BrandOrange,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lesson_modal_learned_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCompleted) "ثبت‌شده ✓ (بستن)" else "این درس را یاد گرفتم",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonInfoSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    content: String,
    bgColor: Color = ObsidianCardElevated,
    borderColor: Color = ObsidianBorder
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
