package com.example.data.local

import com.example.data.curriculum.PersianUtils
import com.example.data.model.DayProgress
import com.example.data.model.ExamRecord
import com.example.data.model.ProjectRecord
import com.example.data.model.ProjectStatus
import com.example.data.model.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PersistedSnapshot(
    val progressMap: Map<Int, DayProgress>,
    val examsMap: Map<String, ExamRecord>,
    val projectsMap: Map<String, ProjectRecord>,
    val germanSessions: Int,
    val selectedDay: Int,
    val selectedMonthFilter: Int,
    val settings: UserSettings
)

class AppRepository(private val db: AppDatabase) {

    private object MetaKeys {
        const val SELECTED_DAY = "selectedDay"
        const val SELECTED_MONTH_FILTER = "selectedMonthFilter"
        const val GERMAN_SESSIONS = "germanSessions"
        const val DISPLAY_NAME = "settings_displayName"
        const val START_DATE = "settings_startDate"
        const val MATH_MIN = "settings_mathMin"
        const val PYTHON_MIN = "settings_pythonMin"
        const val ENGLISH_MIN = "settings_englishMin"
        const val REVIEW_MIN = "settings_reviewMin"
        const val OPTIONAL_MIN = "settings_optionalMin"
        const val ENABLE_GERMAN = "settings_enableGerman"
    }

    val snapshotFlow: Flow<PersistedSnapshot> = combine(
        db.progressDao().observeAll(),
        db.examDao().observeAll(),
        db.projectDao().observeAll(),
        db.metaDao().observeAll()
    ) { progressRows, examRows, projectRows, metaRows ->
        val progressMap = progressRows.associate { row ->
            row.day to DayProgress(
                day = row.day,
                math = row.math,
                python = row.python,
                english = row.english,
                review = row.review,
                optional = row.optional,
                notes = row.notes
            )
        }
        val examsMap = examRows.associate { row ->
            row.id to ExamRecord(
                id = row.id,
                mathScore = row.mathScore.coerceIn(0, 30),
                pythonScore = row.pythonScore.coerceIn(0, 40),
                englishScore = row.englishScore.coerceIn(0, 20),
                problemScore = row.problemScore.coerceIn(0, 10),
                weaknessNotes = row.weaknessNotes,
                saved = row.saved
            )
        }
        val projectsMap = projectRows.associate { row ->
            row.id to ProjectRecord(
                id = row.id,
                status = ProjectStatus.fromKey(row.status),
                notes = row.notes
            )
        }
        val meta = metaRows.associate { it.key to it.value }
        val settings = UserSettings(
            displayName = meta[MetaKeys.DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: "دانش‌آموز پرتلاش",
            startDateIso = meta[MetaKeys.START_DATE]?.takeIf { it.isNotBlank() } ?: PersianUtils.getTodayIso(),
            mathDurationMin = meta[MetaKeys.MATH_MIN]?.toIntOrNull()?.coerceIn(5, 180) ?: 35,
            pythonDurationMin = meta[MetaKeys.PYTHON_MIN]?.toIntOrNull()?.coerceIn(5, 180) ?: 45,
            englishDurationMin = meta[MetaKeys.ENGLISH_MIN]?.toIntOrNull()?.coerceIn(5, 180) ?: 25,
            reviewDurationMin = meta[MetaKeys.REVIEW_MIN]?.toIntOrNull()?.coerceIn(5, 120) ?: 15,
            optionalDurationMin = meta[MetaKeys.OPTIONAL_MIN]?.toIntOrNull()?.coerceIn(5, 120) ?: 20,
            enableGermanOptional = meta[MetaKeys.ENABLE_GERMAN]?.toBooleanStrictOrNull() ?: false
        )
        PersistedSnapshot(
            progressMap = progressMap,
            examsMap = examsMap,
            projectsMap = projectsMap,
            germanSessions = meta[MetaKeys.GERMAN_SESSIONS]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            selectedDay = meta[MetaKeys.SELECTED_DAY]?.toIntOrNull()?.coerceIn(1, 365) ?: 1,
            selectedMonthFilter = meta[MetaKeys.SELECTED_MONTH_FILTER]?.toIntOrNull()?.coerceIn(0, 12) ?: 0,
            settings = settings
        )
    }

    suspend fun saveDayProgress(progress: DayProgress) = withContext(Dispatchers.IO) {
        val safeDay = progress.day.coerceIn(1, 365)
        if (!progress.hasAnyActivity) {
            db.progressDao().deleteDay(safeDay)
        } else {
            db.progressDao().upsert(
                DayProgressEntity(
                    day = safeDay,
                    math = progress.math,
                    python = progress.python,
                    english = progress.english,
                    review = progress.review,
                    optional = progress.optional,
                    notes = progress.notes
                )
            )
        }
    }

    suspend fun saveExam(exam: ExamRecord) = withContext(Dispatchers.IO) {
        db.examDao().upsert(
            ExamRecordEntity(
                id = exam.id,
                mathScore = exam.mathScore.coerceIn(0, 30),
                pythonScore = exam.pythonScore.coerceIn(0, 40),
                englishScore = exam.englishScore.coerceIn(0, 20),
                problemScore = exam.problemScore.coerceIn(0, 10),
                weaknessNotes = exam.weaknessNotes,
                saved = exam.saved
            )
        )
    }

    suspend fun saveProject(project: ProjectRecord) = withContext(Dispatchers.IO) {
        db.projectDao().upsert(
            ProjectRecordEntity(
                id = project.id,
                status = project.status.key,
                notes = project.notes
            )
        )
    }

    suspend fun setSelectedDay(day: Int) = withContext(Dispatchers.IO) {
        db.metaDao().upsert(MetaEntryEntity(MetaKeys.SELECTED_DAY, day.coerceIn(1, 365).toString()))
    }

    suspend fun setSelectedMonthFilter(monthFilter: Int) = withContext(Dispatchers.IO) {
        db.metaDao().upsert(MetaEntryEntity(MetaKeys.SELECTED_MONTH_FILTER, monthFilter.coerceIn(0, 12).toString()))
    }

    suspend fun setGermanSessions(count: Int) = withContext(Dispatchers.IO) {
        db.metaDao().upsert(MetaEntryEntity(MetaKeys.GERMAN_SESSIONS, count.coerceAtLeast(0).toString()))
    }

    suspend fun saveSettings(settings: UserSettings) = withContext(Dispatchers.IO) {
        db.metaDao().upsertAll(
            listOf(
                MetaEntryEntity(MetaKeys.DISPLAY_NAME, settings.displayName.trim().ifBlank { "دانش‌آموز پرتلاش" }),
                MetaEntryEntity(MetaKeys.START_DATE, settings.startDateIso.ifBlank { PersianUtils.getTodayIso() }),
                MetaEntryEntity(MetaKeys.MATH_MIN, settings.mathDurationMin.coerceIn(5, 180).toString()),
                MetaEntryEntity(MetaKeys.PYTHON_MIN, settings.pythonDurationMin.coerceIn(5, 180).toString()),
                MetaEntryEntity(MetaKeys.ENGLISH_MIN, settings.englishDurationMin.coerceIn(5, 180).toString()),
                MetaEntryEntity(MetaKeys.REVIEW_MIN, settings.reviewDurationMin.coerceIn(5, 120).toString()),
                MetaEntryEntity(MetaKeys.OPTIONAL_MIN, settings.optionalDurationMin.coerceIn(5, 120).toString()),
                MetaEntryEntity(MetaKeys.ENABLE_GERMAN, settings.enableGermanOptional.toString())
            )
        )
    }

    suspend fun resetAll() = withContext(Dispatchers.IO) {
        db.wipeAllData()
    }

    /**
     * Exports data in the exact JSON shape compatible with `ai_eng_365_grade7_dark_v2`.
     */
    fun buildBackupJson(
        progressMap: Map<Int, DayProgress>,
        examsMap: Map<String, ExamRecord>,
        projectsMap: Map<String, ProjectRecord>,
        germanSessions: Int,
        selectedDay: Int,
        selectedMonthFilter: Int,
        settings: UserSettings
    ): String {
        val root = JSONObject()
        root.put("schema", "ai_eng_365_grade7_dark_v2")
        root.put("version", 2)
        root.put("selectedDay", selectedDay.coerceIn(1, 365))
        root.put("selectedMonthFilter", selectedMonthFilter.coerceIn(0, 12))
        root.put("germanSessions", germanSessions.coerceAtLeast(0))

        val progressObj = JSONObject()
        progressMap.toSortedMap().forEach { (day, p) ->
            val pObj = JSONObject()
            pObj.put("math", p.math)
            pObj.put("python", p.python)
            pObj.put("english", p.english)
            pObj.put("review", p.review)
            pObj.put("optional", p.optional)
            pObj.put("notes", p.notes)
            progressObj.put(day.toString(), pObj)
        }
        root.put("progress", progressObj)

        val examsObj = JSONObject()
        examsMap.forEach { (id, e) ->
            val eObj = JSONObject()
            eObj.put("math", e.mathScore.coerceIn(0, 30))
            eObj.put("python", e.pythonScore.coerceIn(0, 40))
            eObj.put("english", e.englishScore.coerceIn(0, 20))
            eObj.put("problem", e.problemScore.coerceIn(0, 10))
            eObj.put("weakness", e.weaknessNotes)
            eObj.put("saved", e.saved)
            examsObj.put(id, eObj)
        }
        root.put("exams", examsObj)

        val projectsObj = JSONObject()
        projectsMap.forEach { (id, p) ->
            val pObj = JSONObject()
            pObj.put("status", p.status.key)
            pObj.put("notes", p.notes)
            projectsObj.put(id, pObj)
        }
        root.put("projects", projectsObj)

        val settingsObj = JSONObject()
        settingsObj.put("displayName", settings.displayName)
        settingsObj.put("startDate", settings.startDateIso)
        settingsObj.put("mathMin", settings.mathDurationMin)
        settingsObj.put("pythonMin", settings.pythonDurationMin)
        settingsObj.put("englishMin", settings.englishDurationMin)
        settingsObj.put("reviewMin", settings.reviewDurationMin)
        settingsObj.put("optionalMin", settings.optionalDurationMin)
        settingsObj.put("enableGerman", settings.enableGermanOptional)
        root.put("settings", settingsObj)

        return root.toString(2)
    }

    /**
     * Validates and imports JSON backup cleanly with strict clamping to prevent corrupted state.
     */
    suspend fun importBackupJson(rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (rawJson.isBlank() || rawJson.length > 5_000_000) {
                return@withContext Result.failure(IllegalArgumentException("فایل پشتیبان خالی یا بیش از حد بزرگ است."))
            }
            val root = JSONObject(rawJson)
            if (!root.has("progress") && !root.has("settings") && !root.has("exams") && !root.has("projects")) {
                return@withContext Result.failure(IllegalArgumentException("ساختار فایل پشتیبان معتبر نیست."))
            }

            val progressEntities = mutableListOf<DayProgressEntity>()
            val progressObj = root.optJSONObject("progress")
            if (progressObj != null) {
                val keys = progressObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val day = key.toIntOrNull() ?: continue
                    if (day !in 1..365) continue
                    val pObj = progressObj.optJSONObject(key) ?: continue
                    progressEntities.add(
                        DayProgressEntity(
                            day = day,
                            math = pObj.optBoolean("math", false),
                            python = pObj.optBoolean("python", false),
                            english = pObj.optBoolean("english", false),
                            review = pObj.optBoolean("review", false),
                            optional = pObj.optBoolean("optional", false),
                            notes = pObj.optString("notes", "").take(2000)
                        )
                    )
                }
            }

            val examEntities = mutableListOf<ExamRecordEntity>()
            val examsObj = root.optJSONObject("exams")
            if (examsObj != null) {
                val keys = examsObj.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    if (!id.startsWith("exam_")) continue
                    val eObj = examsObj.optJSONObject(id) ?: continue
                    examEntities.add(
                        ExamRecordEntity(
                            id = id,
                            mathScore = eObj.optInt("math", eObj.optInt("mathScore", 0)).coerceIn(0, 30),
                            pythonScore = eObj.optInt("python", eObj.optInt("pythonScore", 0)).coerceIn(0, 40),
                            englishScore = eObj.optInt("english", eObj.optInt("englishScore", 0)).coerceIn(0, 20),
                            problemScore = eObj.optInt("problem", eObj.optInt("problemScore", 0)).coerceIn(0, 10),
                            weaknessNotes = eObj.optString("weakness", eObj.optString("weaknessNotes", "")).take(2000),
                            saved = eObj.optBoolean("saved", true)
                        )
                    )
                }
            }

            val projectEntities = mutableListOf<ProjectRecordEntity>()
            val projectsObj = root.optJSONObject("projects")
            if (projectsObj != null) {
                val keys = projectsObj.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    if (!id.startsWith("proj_")) continue
                    val pObj = projectsObj.optJSONObject(id) ?: continue
                    val safeStatus = ProjectStatus.fromKey(pObj.optString("status", "not_started")).key
                    projectEntities.add(
                        ProjectRecordEntity(
                            id = id,
                            status = safeStatus,
                            notes = pObj.optString("notes", "").take(2000)
                        )
                    )
                }
            }

            val metaEntities = mutableListOf<MetaEntryEntity>()
            metaEntities.add(MetaEntryEntity(MetaKeys.SELECTED_DAY, root.optInt("selectedDay", 1).coerceIn(1, 365).toString()))
            metaEntities.add(MetaEntryEntity(MetaKeys.SELECTED_MONTH_FILTER, root.optInt("selectedMonthFilter", 0).coerceIn(0, 12).toString()))
            metaEntities.add(MetaEntryEntity(MetaKeys.GERMAN_SESSIONS, root.optInt("germanSessions", 0).coerceAtLeast(0).toString()))

            val sObj = root.optJSONObject("settings")
            if (sObj != null) {
                metaEntities.add(
                    MetaEntryEntity(
                        MetaKeys.DISPLAY_NAME,
                        sObj.optString("displayName", "دانش‌آموز پرتلاش").trim().ifBlank { "دانش‌آموز پرتلاش" }.take(60)
                    )
                )
                val startDate = sObj.optString("startDate", sObj.optString("startDateIso", PersianUtils.getTodayIso()))
                metaEntities.add(MetaEntryEntity(MetaKeys.START_DATE, startDate.ifBlank { PersianUtils.getTodayIso() }))
                metaEntities.add(MetaEntryEntity(MetaKeys.MATH_MIN, sObj.optInt("mathMin", 35).coerceIn(5, 180).toString()))
                metaEntities.add(MetaEntryEntity(MetaKeys.PYTHON_MIN, sObj.optInt("pythonMin", 45).coerceIn(5, 180).toString()))
                metaEntities.add(MetaEntryEntity(MetaKeys.ENGLISH_MIN, sObj.optInt("englishMin", 25).coerceIn(5, 180).toString()))
                metaEntities.add(MetaEntryEntity(MetaKeys.REVIEW_MIN, sObj.optInt("reviewMin", 15).coerceIn(5, 120).toString()))
                metaEntities.add(MetaEntryEntity(MetaKeys.OPTIONAL_MIN, sObj.optInt("optionalMin", 20).coerceIn(5, 120).toString()))
                metaEntities.add(MetaEntryEntity(MetaKeys.ENABLE_GERMAN, sObj.optBoolean("enableGerman", false).toString()))
            }

            db.clearAndRestoreAll(progressEntities, examEntities, projectEntities, metaEntities)
            Result.success("پشتیبان با موفقیت بازیابی شد (${PersianUtils.toFa(progressEntities.size)} روز ثبت‌شده).")
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("خطا در خواندن فایل JSON. لطفاً یک فایل پشتیبان سالم انتخاب کنید."))
        }
    }
}
