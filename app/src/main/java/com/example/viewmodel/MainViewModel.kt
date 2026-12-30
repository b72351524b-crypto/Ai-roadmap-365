package com.example.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.PersianUtils
import com.example.data.curriculum.RoadmapData
import com.example.data.local.AppRepository
import com.example.data.model.AnalyticsSummary
import com.example.data.model.AppScreen
import com.example.data.model.ConfirmDialogState
import com.example.data.model.DayProgress
import com.example.data.model.ExamRecord
import com.example.data.model.LessonDetail
import com.example.data.model.MainUiState
import com.example.data.model.MonthCompletionStat
import com.example.data.model.ProjectRecord
import com.example.data.model.ProjectStatus
import com.example.data.model.SubjectType
import com.example.data.model.TimerState
import com.example.data.model.UserSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ToastMessage(
    val message: String,
    val isWarning: Boolean = false
)

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastMessage>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<ToastMessage> = _toastEvents.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.snapshotFlow.collect { snapshot ->
                val analytics = computeAnalytics(
                    progressMap = snapshot.progressMap,
                    examsMap = snapshot.examsMap,
                    projectsMap = snapshot.projectsMap,
                    settings = snapshot.settings,
                    selectedDay = snapshot.selectedDay
                )
                _uiState.update { state ->
                    state.copy(
                        isLoaded = true,
                        selectedDay = snapshot.selectedDay,
                        selectedMonthFilter = snapshot.selectedMonthFilter,
                        progressMap = snapshot.progressMap,
                        examsMap = snapshot.examsMap,
                        projectsMap = snapshot.projectsMap,
                        germanSessions = snapshot.germanSessions,
                        settings = snapshot.settings,
                        analytics = analytics
                    )
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun selectDay(day: Int, openDailyScreen: Boolean = false) {
        val safeDay = day.coerceIn(1, 365)
        viewModelScope.launch { repository.setSelectedDay(safeDay) }
        _uiState.update {
            it.copy(
                selectedDay = safeDay,
                currentScreen = if (openDailyScreen) AppScreen.DAILY else it.currentScreen
            )
        }
    }

    fun setMonthFilter(monthFilter: Int) {
        val safe = monthFilter.coerceIn(0, 12)
        viewModelScope.launch { repository.setSelectedMonthFilter(safe) }
    }

    fun getProgressForDay(day: Int): DayProgress =
        _uiState.value.progressMap[day] ?: DayProgress(day = day)

    fun toggleSubject(day: Int, subject: SubjectType) {
        val current = getProgressForDay(day)
        val updated = when (subject) {
            SubjectType.MATH -> current.copy(math = !current.math)
            SubjectType.PYTHON -> current.copy(python = !current.python)
            SubjectType.ENGLISH -> current.copy(english = !current.english)
        }
        saveProgress(updated)
    }

    fun markSubjectLearned(day: Int, subject: SubjectType) {
        val current = getProgressForDay(day)
        val updated = when (subject) {
            SubjectType.MATH -> current.copy(math = true)
            SubjectType.PYTHON -> current.copy(python = true)
            SubjectType.ENGLISH -> current.copy(english = true)
        }
        saveProgress(updated)
        emitToast("آفرین! تیک «${subject.title}» روز ${PersianUtils.toFa(day)} ثبت شد.")
    }

    fun toggleReview(day: Int) {
        val current = getProgressForDay(day)
        saveProgress(current.copy(review = !current.review))
    }

    fun toggleOptionalGerman(day: Int) {
        val current = getProgressForDay(day)
        val next = !current.optional
        saveProgress(current.copy(optional = next))
        viewModelScope.launch {
            val delta = if (next) 1 else -1
            val newCount = (_uiState.value.germanSessions + delta).coerceAtLeast(0)
            repository.setGermanSessions(newCount)
        }
    }

    fun updateDayNotes(day: Int, notes: String) {
        val current = getProgressForDay(day)
        saveProgress(current.copy(notes = notes))
    }

    fun markFullDayComplete(day: Int) {
        val current = getProgressForDay(day)
        val updated = current.copy(
            math = true,
            python = true,
            english = true,
            review = true
        )
        saveProgress(updated)
        emitToast("فوق‌العاده! روز ${PersianUtils.toFa(day)} کامل ثبت شد.")
    }

    fun requestClearDayTicks(day: Int) {
        showConfirmDialog(
            title = "پاک کردن تیک‌های روز ${PersianUtils.toFa(day)}",
            description = "آیا مطمئن هستی که تیک‌های ریاضی، پایتون، انگلیسی و مرور این روز پاک شوند؟ یادداشت‌هایت حفظ خواهند شد.",
            confirmLabel = "پاک کردن تیک‌ها",
            isDestructive = true
        ) {
            val current = getProgressForDay(day)
            val wasGerman = current.optional
            saveProgress(
                current.copy(
                    math = false,
                    python = false,
                    english = false,
                    review = false,
                    optional = false
                )
            )
            if (wasGerman) {
                viewModelScope.launch {
                    repository.setGermanSessions((_uiState.value.germanSessions - 1).coerceAtLeast(0))
                }
            }
            emitToast("تیک‌های روز ${PersianUtils.toFa(day)} پاک شد.", isWarning = true)
        }
    }

    private fun saveProgress(progress: DayProgress) {
        viewModelScope.launch {
            repository.saveDayProgress(progress)
        }
    }

    // Lesson Modal
    fun openLessonModal(lesson: LessonDetail) {
        _uiState.update { it.copy(activeLessonModal = lesson) }
    }

    fun closeLessonModal() {
        _uiState.update { it.copy(activeLessonModal = null) }
    }

    // Confirm Dialog
    fun showConfirmDialog(
        title: String,
        description: String,
        confirmLabel: String = "تایید",
        isDestructive: Boolean = false,
        onConfirm: () -> Unit
    ) {
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogState(
                    title = title,
                    description = description,
                    confirmLabel = confirmLabel,
                    isDestructive = isDestructive,
                    onConfirm = onConfirm
                )
            )
        }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(confirmDialog = null) }
    }

    // Exams
    fun saveExamRecord(record: ExamRecord) {
        val clamped = record.copy(
            mathScore = record.mathScore.coerceIn(0, 30),
            pythonScore = record.pythonScore.coerceIn(0, 40),
            englishScore = record.englishScore.coerceIn(0, 20),
            problemScore = record.problemScore.coerceIn(0, 10),
            saved = true
        )
        viewModelScope.launch {
            repository.saveExam(clamped)
            emitToast("نتیجه آزمون ذخیره شد (${PersianUtils.toFa(clamped.totalScore)} از ۱۰۰).")
        }
    }

    // Projects
    fun updateProjectStatus(projectId: String, status: ProjectStatus) {
        val current = _uiState.value.projectsMap[projectId] ?: ProjectRecord(id = projectId)
        viewModelScope.launch {
            repository.saveProject(current.copy(status = status))
            emitToast("وضعیت پروژه به «${status.label}» تغییر کرد.")
        }
    }

    fun updateProjectNotes(projectId: String, notes: String) {
        val current = _uiState.value.projectsMap[projectId] ?: ProjectRecord(id = projectId)
        viewModelScope.launch {
            repository.saveProject(current.copy(notes = notes))
        }
    }

    // Settings
    fun saveSettings(settings: UserSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            emitToast("تنظیمات با موفقیت ذخیره شد.")
        }
    }

    fun buildBackupJson(): String {
        val s = _uiState.value
        return repository.buildBackupJson(
            progressMap = s.progressMap,
            examsMap = s.examsMap,
            projectsMap = s.projectsMap,
            germanSessions = s.germanSessions,
            selectedDay = s.selectedDay,
            selectedMonthFilter = s.selectedMonthFilter,
            settings = s.settings
        )
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson)
            result.onSuccess { msg ->
                emitToast(msg)
            }.onFailure { err ->
                emitToast(err.message ?: "خطا در بازیابی فایل پشتیبان.", isWarning = true)
            }
        }
    }

    fun requestFullReset() {
        showConfirmDialog(
            title = "بازنشانی کامل برنامه",
            description = "همه تیک‌های ۳۶۵ روز، یادداشت‌ها، نمرات آزمون‌ها و وضعیت پروژه‌ها پاک می‌شود. این کار برگشت‌پذیر نیست.",
            confirmLabel = "بله، پاک شود",
            isDestructive = true
        ) {
            pauseTimer()
            viewModelScope.launch {
                repository.resetAll()
                emitToast("همه اطلاعات برنامه بازنشانی شد.", isWarning = true)
            }
        }
    }

    // Focus Timer — monotonic clock, single cancellable coroutine job (zero leak / zero drift)
    fun selectTimerPreset(minutes: Int) {
        val safe = minutes.coerceIn(1, 120)
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(
                timerState = TimerState(
                    selectedPresetMin = safe,
                    remainingSeconds = safe * 60,
                    isRunning = false
                )
            )
        }
    }

    fun toggleTimer() {
        if (_uiState.value.timerState.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        val initialSeconds = _uiState.value.timerState.remainingSeconds.let {
            if (it <= 0) _uiState.value.timerState.selectedPresetMin * 60 else it
        }
        val endRealtimeMs = SystemClock.elapsedRealtime() + initialSeconds * 1000L

        _uiState.update {
            it.copy(timerState = it.timerState.copy(remainingSeconds = initialSeconds, isRunning = true))
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                val leftMs = endRealtimeMs - SystemClock.elapsedRealtime()
                if (leftMs <= 0L) {
                    _uiState.update {
                        it.copy(
                            timerState = it.timerState.copy(
                                remainingSeconds = 0,
                                isRunning = false
                            )
                        )
                    }
                    emitToast("عالی! زمان تمرکز تمام شد. یک استراحت کوتاه بگیر!")
                    break
                }
                val leftSeconds = ((leftMs + 999L) / 1000L).toInt()
                _uiState.update {
                    if (it.timerState.remainingSeconds != leftSeconds) {
                        it.copy(timerState = it.timerState.copy(remainingSeconds = leftSeconds))
                    } else it
                }
                delay(250L)
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(timerState = it.timerState.copy(isRunning = false))
        }
    }

    fun resetTimer() {
        selectTimerPreset(_uiState.value.timerState.selectedPresetMin)
    }

    fun emitToast(message: String, isWarning: Boolean = false) {
        _toastEvents.tryEmit(ToastMessage(message, isWarning))
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    /**
     * Bug-fixed streak & analytics calculation across all 365 days.
     */
    private fun computeAnalytics(
        progressMap: Map<Int, DayProgress>,
        examsMap: Map<String, ExamRecord>,
        projectsMap: Map<String, ProjectRecord>,
        settings: UserSettings,
        selectedDay: Int
    ): AnalyticsSummary {
        var completedDays = 0
        var partialDays = 0
        var completedSessions = 0
        var totalMinutes = 0

        var runningStreak = 0
        var bestStreak = 0
        val completedFlags = BooleanArray(366)

        for (d in 1..365) {
            val p = progressMap[d]
            if (p != null) {
                if (p.math) { completedSessions++; totalMinutes += settings.mathDurationMin }
                if (p.python) { completedSessions++; totalMinutes += settings.pythonDurationMin }
                if (p.english) { completedSessions++; totalMinutes += settings.englishDurationMin }
                if (p.review) { completedSessions++; totalMinutes += settings.reviewDurationMin }
                if (p.optional) { completedSessions++; totalMinutes += settings.optionalDurationMin }

                if (p.isCoreCompleted) {
                    completedDays++
                    completedFlags[d] = true
                    runningStreak++
                    if (runningStreak > bestStreak) bestStreak = runningStreak
                } else {
                    if (p.completedCoreCount > 0) partialDays++
                    runningStreak = 0
                }
            } else {
                runningStreak = 0
            }
        }

        // Current streak anchored at selectedDay (or the latest completed day if selectedDay is pending)
        var currentStreak = 0
        var cursor = selectedDay.coerceIn(1, 365)
        if (!completedFlags[cursor] && cursor > 1 && completedFlags[cursor - 1]) {
            cursor -= 1
        }
        while (cursor >= 1 && completedFlags[cursor]) {
            currentStreak++
            cursor--
        }

        val completedProjects = projectsMap.values.count { it.status == ProjectStatus.COMPLETED }
        val savedExams = examsMap.values.filter { it.saved }
        val avgExam = if (savedExams.isNotEmpty()) {
            savedExams.sumOf { it.totalScore } / savedExams.size
        } else 0

        val monthlyStats = PersianUtils.PERSIAN_MONTHS.map { m ->
            var done = 0
            val endDay = (m.startDay + m.days - 1).coerceAtMost(365)
            for (d in m.startDay..endDay) {
                if (completedFlags[d]) done++
            }
            MonthCompletionStat(
                monthIndex = m.index,
                monthName = m.name,
                completedDays = done,
                totalDays = m.days
            )
        }

        return AnalyticsSummary(
            completedDays = completedDays,
            partialDays = partialDays,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            completedSessions = completedSessions,
            completedProjects = completedProjects,
            savedExamsCount = savedExams.size,
            avgExamScore = avgExam,
            totalStudyHoursEstimate = totalMinutes / 60,
            monthlyStats = monthlyStats
        )
    }

    fun getNextExamInfo(selectedDay: Int): Pair<String, Int> {
        val next = RoadmapData.EXAM_TEMPLATES.firstOrNull { it.targetDay >= selectedDay }
            ?: RoadmapData.EXAM_TEMPLATES.last()
        val daysLeft = (next.targetDay - selectedDay).coerceAtLeast(0)
        return next.title to daysLeft
    }

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
