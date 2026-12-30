package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PersianUtils
import com.example.data.model.MainUiState
import com.example.ui.components.KpiCard
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBorder
import com.example.ui.theme.BrandOrangeHover
import com.example.ui.theme.BrandOrangeSoft
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectEnglishSoft
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSubtle

@Composable
fun AnalyticsScreen(
    state: MainUiState,
    onStartStudying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val a = state.analytics
    val hasAnyData = a.completedDays > 0 || a.completedSessions > 0 || a.savedExamsCount > 0 || a.completedProjects > 0

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            SectionHeader(
                title = "آمار و پیشرفت",
                subtitle = "نمای کلی عملکرد یک‌ساله و مقایسه ۱۲ ماه شمسی."
            )
        }

        if (!hasAnyData) {
            item(key = "empty") {
                ObsidianCard(
                    borderColor = BrandOrangeBorder,
                    contentPadding = 28.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(BrandOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BarChart,
                                contentDescription = "نمودار خالی",
                                tint = BrandOrange,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "هنوز آماری ثبت نشده!",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "با تکمیل اولین درس روزانه یا ثبت یک آزمون، نمودار پیشرفت ۱۲ ماهه و آمار ساعت مطالعه تو اینجا روشن می‌شود.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onStartStudying,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandOrange,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("analytics_empty_cta_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("شروع اولین روز", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item(key = "summary_kpis") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiCard(
                            title = "روزهای کامل",
                            value = PersianUtils.toFa(a.completedDays),
                            subtitle = "${PersianUtils.toFaPercent(a.yearPercent)} از کل سال",
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = BrandOrange,
                            accentSoft = BrandOrangeSoft,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "ساعت مطالعه",
                            value = "${PersianUtils.toFa(a.totalStudyHoursEstimate)} ساعت",
                            subtitle = "${PersianUtils.toFa(a.completedSessions)} جلسه تکمیل‌شده",
                            icon = Icons.Rounded.Schedule,
                            accentColor = SubjectEnglish,
                            accentSoft = SubjectEnglishSoft,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiCard(
                            title = "بهترین زنجیره",
                            value = "${PersianUtils.toFa(a.bestStreak)} روز",
                            subtitle = "فعلی: ${PersianUtils.toFa(a.currentStreak)} روز",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = Color(0xFFF97316),
                            accentSoft = Color(0x22F97316),
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "میانگین آزمون‌ها",
                            value = if (a.savedExamsCount > 0) "${PersianUtils.toFa(a.avgExamScore)} / ۱۰۰" else "ثبت نشده",
                            subtitle = "${PersianUtils.toFa(a.savedExamsCount)} از ۱۵ آزمون",
                            icon = Icons.Rounded.Quiz,
                            accentColor = StatusInfo,
                            accentSoft = StatusInfoSoft,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "monthly_chart") {
                ObsidianCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = "نمودار ۱۲ ماهه",
                                tint = BrandOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نمودار پیشرفت ۱۲ ماهه",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "تعداد روزهای کامل هر ماه",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        a.monthlyStats.forEach { stat ->
                            val pct = (stat.fraction * 100f).toInt().coerceIn(0, 100)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stat.monthName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted,
                                    modifier = Modifier.width(62.dp),
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ObsidianCardElevated)
                                        .border(1.dp, ObsidianBorder, RoundedCornerShape(999.dp))
                                ) {
                                    if (stat.fraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(stat.fraction.coerceIn(0.04f, 1f))
                                                .height(14.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(BrandOrange, BrandOrangeHover)
                                                    )
                                                )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${PersianUtils.toFa(stat.completedDays)}/${PersianUtils.toFa(stat.totalDays)}",
                                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                                    color = if (pct > 0) BrandOrangeHover else TextSubtle,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(42.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
