package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppScreen(
    val id: String,
    val title: String,
    val shortTitle: String,
    val showInBottomBar: Boolean = false
) {
    DASHBOARD("dashboard", "داشبورد", "داشبورد", true),
    DAILY("daily", "درس‌های امروز من", "درس امروز", true),
    CALENDAR("calendar", "تقویم ۳۶۵ روزه", "تقویم", true),
    ROADMAP("roadmap", "نقشه راه ۱۲ ماهه", "نقشه راه", false),
    EXAMS("exams", "آزمون‌ها", "آزمون‌ها", true),
    PROJECTS("projects", "پروژه‌ها", "پروژه‌ها", false),
    ANALYTICS("analytics", "آمار و پیشرفت", "آمار", false),
    RESOURCES("resources", "منابع رایگان", "منابع", false),
    SETTINGS("settings", "تنظیمات", "تنظیمات", true)
}

enum class SubjectType(val title: String, val key: String) {
    MATH("ریاضی", "math"),
    PYTHON("پایتون", "python"),
    ENGLISH("انگلیسی", "english")
}

enum class ProjectStatus(val key: String, val label: String) {
    NOT_STARTED("not_started", "شروع نشده"),
    IN_PROGRESS("in_progress", "در حال انجام"),
    COMPLETED("completed", "تکمیل شده");

    companion object {
        fun fromKey(key: String?): ProjectStatus =
            entries.firstOrNull { it.key == key } ?: NOT_STARTED
    }
}

@Immutable
data class DayProgress(
    val day: Int,
    val math: Boolean = false,
    val python: Boolean = false,
    val english: Boolean = false,
    val review: Boolean = false,
    val optional: Boolean = false,
    val notes: String = ""
) {
    val completedCoreCount: Int
        get() = (if (math) 1 else 0) + (if (python) 1 else 0) + (if (english) 1 else 0) + (if (review) 1 else 0)

    val isCoreCompleted: Boolean
        get() = math && python && english && review

    val hasAnyActivity: Boolean
        get() = math || python || english || review || optional || notes.isNotBlank()
}

@Immutable
data class ExamRecord(
    val id: String,
    val mathScore: Int = 0,
    val pythonScore: Int = 0,
    val englishScore: Int = 0,
    val problemScore: Int = 0,
    val weaknessNotes: String = "",
    val saved: Boolean = false
) {
    val totalScore: Int
        get() = mathScore.coerceIn(0, 30) +
            pythonScore.coerceIn(0, 40) +
            englishScore.coerceIn(0, 20) +
            problemScore.coerceIn(0, 10)

    val badgeLabel: String
        get() = when {
            !saved && totalScore == 0 -> "ثبت نشده"
            totalScore >= 85 -> "عالی"
            totalScore >= 65 -> "قابل قبول"
            else -> "نیاز به مرور"
        }
}

@Immutable
data class ProjectRecord(
    val id: String,
    val status: ProjectStatus = ProjectStatus.NOT_STARTED,
    val notes: String = ""
)

@Immutable
data class UserSettings(
    val displayName: String = "دانش‌آموز پرتلاش",
    val startDateIso: String = "", // yyyy-MM-dd
    val mathDurationMin: Int = 35,
    val pythonDurationMin: Int = 45,
    val englishDurationMin: Int = 25,
    val reviewDurationMin: Int = 15,
    val optionalDurationMin: Int = 20,
    val enableGermanOptional: Boolean = false
)

@Immutable
data class RoadmapMonth(
    val month: Int,
    val title: String,
    val level: String,
    val mathTopics: List<String>,
    val pythonTopics: List<String>,
    val englishTopics: List<String>,
    val project: String
)

@Immutable
data class VocabItem(
    val word: String,
    val meaning: String,
    val example: String = ""
)

@Immutable
data class LessonDetail(
    val subject: SubjectType,
    val day: Int,
    val title: String,
    val durationMin: Int,
    val objective: String,
    val explanation: String,
    val codeSnippet: String? = null,
    val codeOutput: String? = null,
    val vocabList: List<VocabItem> = emptyList(),
    val grammarNote: String? = null,
    val dialogueLines: List<String> = emptyList(),
    val exercises: List<String> = emptyList(),
    val challenge: String,
    val masteryCheck: String
)

@Immutable
data class DayCurriculum(
    val day: Int,
    val monthIndex: Int,
    val monthName: String,
    val dayOfMonth: Int,
    val isReviewDay: Boolean,
    val themeTitle: String,
    val mathLesson: LessonDetail,
    val pythonLesson: LessonDetail,
    val englishLesson: LessonDetail
)

@Immutable
data class ExamTemplate(
    val id: String,
    val title: String,
    val targetDay: Int,
    val monthNumber: Int,
    val scope: String
)

@Immutable
data class ProjectTemplate(
    val id: String,
    val monthNumber: Int,
    val title: String,
    val description: String,
    val skills: List<String>
)

@Immutable
data class ResourceItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val url: String,
    val badge: String
)

@Immutable
data class TimerState(
    val selectedPresetMin: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
)

@Immutable
data class MonthCompletionStat(
    val monthIndex: Int,
    val monthName: String,
    val completedDays: Int,
    val totalDays: Int
) {
    val fraction: Float
        get() = if (totalDays > 0) completedDays.toFloat() / totalDays.toFloat() else 0f
}

@Immutable
data class AnalyticsSummary(
    val completedDays: Int = 0,
    val partialDays: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val completedSessions: Int = 0,
    val completedProjects: Int = 0,
    val savedExamsCount: Int = 0,
    val avgExamScore: Int = 0,
    val totalStudyHoursEstimate: Int = 0,
    val monthlyStats: List<MonthCompletionStat> = emptyList()
) {
    val yearPercent: Int
        get() = ((completedDays * 100f) / 365f).toInt().coerceIn(0, 100)
}

@Immutable
data class ConfirmDialogState(
    val title: String,
    val description: String,
    val confirmLabel: String = "تایید",
    val isDestructive: Boolean = false,
    val onConfirm: () -> Unit = {}
)

@Immutable
data class MainUiState(
    val isLoaded: Boolean = false,
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val selectedDay: Int = 1,
    val selectedMonthFilter: Int = 0, // 0 = کل سال, 1..12 = فروردین..اسفند
    val progressMap: Map<Int, DayProgress> = emptyMap(),
    val examsMap: Map<String, ExamRecord> = emptyMap(),
    val projectsMap: Map<String, ProjectRecord> = emptyMap(),
    val germanSessions: Int = 0,
    val settings: UserSettings = UserSettings(),
    val analytics: AnalyticsSummary = AnalyticsSummary(),
    val timerState: TimerState = TimerState(),
    val activeLessonModal: LessonDetail? = null,
    val confirmDialog: ConfirmDialogState? = null
)
