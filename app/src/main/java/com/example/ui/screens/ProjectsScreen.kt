package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianUtils
import com.example.data.curriculum.RoadmapData
import com.example.data.model.MainUiState
import com.example.data.model.ProjectRecord
import com.example.data.model.ProjectStatus
import com.example.data.model.ProjectTemplate
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@Composable
fun ProjectsScreen(
    state: MainUiState,
    onUpdateStatus: (String, ProjectStatus) -> Unit,
    onUpdateNotes: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = state.projectsMap.values.count { it.status == ProjectStatus.COMPLETED }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "نمونه‌کار و پروژه‌ها",
                subtitle = "۱۲ پروژه عملی ماهانه برای ساختن رزومه واقعی هوش مصنوعی.",
                trailing = {
                    PillBadge(
                        text = "${PersianUtils.toFa(completedCount)} / ۱۲ تکمیل‌شده",
                        backgroundColor = if (completedCount > 0) StatusSuccessSoft else BrandOrangeSoft,
                        contentColor = if (completedCount > 0) StatusSuccess else BrandOrangeHover,
                        borderColor = if (completedCount > 0) StatusSuccess.copy(0.4f) else BrandOrangeBorder
                    )
                }
            )
        }

        items(RoadmapData.DEFAULT_PROJECTS, key = { it.id }) { template ->
            val rec = state.projectsMap[template.id] ?: ProjectRecord(id = template.id)
            ProjectCard(
                template = template,
                record = rec,
                onStatusChange = { st -> onUpdateStatus(template.id, st) },
                onNotesChange = { note -> onUpdateNotes(template.id, note) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectCard(
    template: ProjectTemplate,
    record: ProjectRecord,
    onStatusChange: (ProjectStatus) -> Unit,
    onNotesChange: (String) -> Unit
) {
    var notes by remember(template.id) { mutableStateOf(record.notes) }
    val (statusBg, statusFg) = when (record.status) {
        ProjectStatus.COMPLETED -> StatusSuccessSoft to StatusSuccess
        ProjectStatus.IN_PROGRESS -> StatusWarningSoft to StatusWarning
        ProjectStatus.NOT_STARTED -> ObsidianCardElevated to TextMuted
    }

    ObsidianCard(
        borderColor = if (record.status == ProjectStatus.COMPLETED) StatusSuccess.copy(alpha = 0.45f) else ObsidianBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PillBadge(
                text = "ماه ${PersianUtils.toFa(template.monthNumber)}",
                backgroundColor = BrandOrangeSoft,
                contentColor = BrandOrangeHover,
                borderColor = BrandOrangeBorder
            )
            PillBadge(
                text = record.status.label,
                backgroundColor = statusBg,
                contentColor = statusFg,
                borderColor = statusFg.copy(alpha = 0.35f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = template.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = template.description,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            template.skills.forEach { skill ->
                PillBadge(
                    text = skill,
                    backgroundColor = ObsidianCardElevated,
                    contentColor = TextMuted,
                    borderColor = ObsidianBorder
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Status Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ProjectStatus.entries.forEach { st ->
                val selected = record.status == st
                val activeColor = when (st) {
                    ProjectStatus.COMPLETED -> StatusSuccess
                    ProjectStatus.IN_PROGRESS -> StatusWarning
                    ProjectStatus.NOT_STARTED -> BrandOrange
                }
                Surface(
                    onClick = { onStatusChange(st) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) activeColor.copy(alpha = 0.2f) else ObsidianCardElevated,
                    border = BorderStroke(1.dp, if (selected) activeColor else ObsidianBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("${template.id}_status_${st.key}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) activeColor else TextMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
                onNotesChange(it)
            },
            placeholder = {
                Text(
                    "لینک گیت‌هاب / کولب یا یادداشت مراحل ساخت پروژه...",
                    color = TextSubtle,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            minLines = 1,
            maxLines = 4,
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
    }
}
