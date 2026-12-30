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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianUtils
import com.example.data.curriculum.RoadmapData
import com.example.data.model.RoadmapMonth
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectPython
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun RoadmapScreen(
    onOpenMonthStartDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "نقشه راه ۱۲ ماهه",
                subtitle = "مسیر کامل کلاس هفتم از چهار عمل و print تا اولین مدل هوش مصنوعی."
            )
        }

        items(RoadmapData.ROADMAP_MONTHS, key = { it.month }) { item ->
            val startDay = PersianUtils.PERSIAN_MONTHS.getOrNull(item.month - 1)?.startDay ?: 1
            RoadmapMonthCard(
                roadmap = item,
                onJumpToMonth = { onOpenMonthStartDay(startDay) }
            )
        }
    }
}

@Composable
private fun RoadmapMonthCard(
    roadmap: RoadmapMonth,
    onJumpToMonth: () -> Unit
) {
    ObsidianCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillBadge(
                        text = "ماه ${PersianUtils.toFa(roadmap.month)}",
                        backgroundColor = BrandOrangeSoft,
                        contentColor = BrandOrangeHover,
                        borderColor = BrandOrangeBorder
                    )
                    PillBadge(
                        text = roadmap.level,
                        backgroundColor = ObsidianCardElevated,
                        contentColor = TextMuted,
                        borderColor = ObsidianBorder
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = roadmap.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = onJumpToMonth,
                shape = RoundedCornerShape(10.dp),
                color = BrandOrangeSoft,
                border = BorderStroke(1.dp, BrandOrangeBorder),
                modifier = Modifier.height(40.dp)
            ) {
                Text(
                    text = "شروع ماه",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandOrangeHover,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TopicGroupBlock("ریاضی", Icons.Rounded.Functions, SubjectMath, roadmap.mathTopics)
        Spacer(modifier = Modifier.height(8.dp))
        TopicGroupBlock("پایتون", Icons.Rounded.Code, SubjectPython, roadmap.pythonTopics)
        Spacer(modifier = Modifier.height(8.dp))
        TopicGroupBlock("انگلیسی", Icons.Rounded.Translate, SubjectEnglish, roadmap.englishTopics)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BrandOrangeSoft)
                .border(1.dp, BrandOrangeBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.RocketLaunch,
                contentDescription = "پروژه ماهانه",
                tint = BrandOrange,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "پروژه ماه: ${roadmap.project}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TopicGroupBlock(
    title: String,
    icon: ImageVector,
    accent: Color,
    topics: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCardElevated)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
        }
        topics.forEach { t ->
            Row(verticalAlignment = Alignment.Top) {
                Text("•", color = accent, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = t,
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
