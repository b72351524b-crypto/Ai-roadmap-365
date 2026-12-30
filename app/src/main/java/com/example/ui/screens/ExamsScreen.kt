package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianUtils
import com.example.data.curriculum.RoadmapData
import com.example.data.model.ExamRecord
import com.example.data.model.ExamTemplate
import com.example.data.model.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@Composable
fun ExamsScreen(
    state: MainUiState,
    onSaveExam: (ExamRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedCount = state.examsMap.values.count { it.saved }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "مرکز آزمون‌ها",
                subtitle = "۱۵ آزمون استاندارد از ۱۰۰ نمره (ریاضی ۳۰ + پایتون ۴۰ + انگلیسی ۲۰ + مسئله ۱۰)",
                trailing = {
                    PillBadge(
                        text = "${PersianUtils.toFa(savedCount)} / ۱۵ ثبت‌شده",
                        backgroundColor = BrandOrangeSoft,
                        contentColor = BrandOrangeHover,
                        borderColor = BrandOrangeBorder
                    )
                }
            )
        }

        items(RoadmapData.EXAM_TEMPLATES, key = { it.id }) { template ->
            val saved = state.examsMap[template.id] ?: ExamRecord(id = template.id)
            ExamCard(
                template = template,
                record = saved,
                onSave = onSaveExam
            )
        }
    }
}

@Composable
private fun ExamCard(
    template: ExamTemplate,
    record: ExamRecord,
    onSave: (ExamRecord) -> Unit
) {
    var mathText by remember(record) { mutableStateOf(if (record.saved || record.mathScore > 0) record.mathScore.toString() else "") }
    var pyText by remember(record) { mutableStateOf(if (record.saved || record.pythonScore > 0) record.pythonScore.toString() else "") }
    var enText by remember(record) { mutableStateOf(if (record.saved || record.englishScore > 0) record.englishScore.toString() else "") }
    var probText by remember(record) { mutableStateOf(if (record.saved || record.problemScore > 0) record.problemScore.toString() else "") }
    var weakness by remember(record) { mutableStateOf(record.weaknessNotes) }

    val mathVal = mathText.toIntOrNull()?.coerceIn(0, 30) ?: 0
    val pyVal = pyText.toIntOrNull()?.coerceIn(0, 40) ?: 0
    val enVal = enText.toIntOrNull()?.coerceIn(0, 20) ?: 0
    val probVal = probText.toIntOrNull()?.coerceIn(0, 10) ?: 0
    val total = mathVal + pyVal + enVal + probVal
    val hasInput = mathText.isNotEmpty() || pyText.isNotEmpty() || enText.isNotEmpty() || probText.isNotEmpty() || record.saved

    val badgeLabel = when {
        !hasInput -> "ثبت نشده"
        total >= 85 -> "عالی"
        total >= 65 -> "قابل قبول"
        else -> "نیاز به مرور"
    }
    val (badgeBg, badgeFg) = when (badgeLabel) {
        "عالی" -> StatusSuccessSoft to StatusSuccess
        "قابل قبول" -> StatusWarningSoft to StatusWarning
        "نیاز به مرور" -> StatusDangerSoft to StatusDanger
        else -> ObsidianCardElevated to TextSubtle
    }

    ObsidianCard(
        borderColor = if (record.saved) badgeFg.copy(alpha = 0.45f) else ObsidianBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "روز هدف: ${PersianUtils.toFa(template.targetDay)} • ${template.scope}",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PillBadge(
                text = badgeLabel,
                backgroundColor = badgeBg,
                contentColor = badgeFg,
                borderColor = badgeFg.copy(alpha = 0.35f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Score Inputs (2x2 safe layout)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClampedScoreField(
                label = "ریاضی (۳۰)",
                value = mathText,
                maxVal = 30,
                onValueChange = { mathText = it },
                modifier = Modifier.weight(1f)
            )
            ClampedScoreField(
                label = "پایتون (۴۰)",
                value = pyText,
                maxVal = 40,
                onValueChange = { pyText = it },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClampedScoreField(
                label = "انگلیسی (۲۰)",
                value = enText,
                maxVal = 20,
                onValueChange = { enText = it },
                modifier = Modifier.weight(1f)
            )
            ClampedScoreField(
                label = "مسئله (۱۰)",
                value = probText,
                maxVal = 10,
                onValueChange = { probText = it },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = weakness,
            onValueChange = { weakness = it },
            placeholder = { Text("نقاط ضعف یا مباحث نیازمند مرور...", color = TextSubtle, style = MaterialTheme.typography.bodySmall) },
            minLines = 1,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandOrange,
                unfocusedBorderColor = ObsidianBorder,
                focusedContainerColor = ObsidianCardElevated,
                unfocusedContainerColor = ObsidianCardElevated,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = BrandOrange
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianCardElevated)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "جمع کل: ${PersianUtils.toFa(total)} از ۱۰۰",
                style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                color = if (hasInput) badgeFg else TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Button(
                onClick = {
                    onSave(
                        ExamRecord(
                            id = template.id,
                            mathScore = mathVal,
                            pythonScore = pyVal,
                            englishScore = enVal,
                            problemScore = probVal,
                            weaknessNotes = weakness.trim(),
                            saved = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = TextPrimary),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_${template.id}_button")
            ) {
                Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (record.saved) "به‌روزرسانی" else "ذخیره نمره", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ClampedScoreField(
    label: String,
    value: String,
    maxVal: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }
            if (digits.isEmpty()) {
                onValueChange("")
            } else {
                val parsed = digits.toIntOrNull() ?: 0
                onValueChange(parsed.coerceIn(0, maxVal).toString())
            }
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle).copy(fontWeight = FontWeight.Bold),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandOrange,
            unfocusedBorderColor = ObsidianBorder,
            focusedContainerColor = ObsidianCardElevated,
            unfocusedContainerColor = ObsidianCardElevated,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = BrandOrange
        ),
        modifier = modifier
    )
}
