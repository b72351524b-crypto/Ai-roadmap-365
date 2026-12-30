package com.example

import com.example.data.curriculum.DailyLessonsData
import com.example.data.curriculum.PersianUtils
import com.example.data.curriculum.RoadmapData
import com.example.data.model.ExamRecord
import com.example.data.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumLogicTest {

    @Test
    fun toFa_convertsAsciiDigitsToPersian() {
        assertEquals("۳۶۵", PersianUtils.toFa(365))
        assertEquals("روز ۱۴ از ۳۶۵", PersianUtils.toFa("روز 14 از 365"))
        assertEquals("۰٪", PersianUtils.toFaPercent(0))
        assertEquals("۱۰۰٪", PersianUtils.toFaPercent(120))
    }

    @Test
    fun getDayMonthInfo_clampsBoundsAndMaps365Days() {
        val underflow = PersianUtils.getDayMonthInfo(-5)
        assertEquals("فروردین", underflow.monthName)
        assertEquals(1, underflow.dayOfMonth)

        val overflow = PersianUtils.getDayMonthInfo(999)
        assertEquals("اسفند", overflow.monthName)
        assertEquals(29, overflow.dayOfMonth)

        val totalDays = PersianUtils.PERSIAN_MONTHS.sumOf { it.days }
        assertEquals(365, totalDays)

        val day32 = PersianUtils.getDayMonthInfo(32)
        assertEquals("اردیبهشت", day32.monthName)
        assertEquals(1, day32.dayOfMonth)
    }

    @Test
    fun gregorianToJalali_nowruzCheck() {
        // 2025-03-21 is 1 Farvardin 1404
        val (jy, jm, jd) = PersianUtils.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, jy)
        assertEquals(1, jm)
        assertEquals(1, jd)
    }

    @Test
    fun curriculum_coversAll365DaysWithValidContent() {
        assertEquals(12, RoadmapData.ROADMAP_MONTHS.size)
        assertEquals(15, RoadmapData.EXAM_TEMPLATES.size)
        assertEquals(12, RoadmapData.DEFAULT_PROJECTS.size)
        assertTrue(RoadmapData.RESOURCES.isNotEmpty())

        val settings = UserSettings()
        for (d in 1..365) {
            val c = DailyLessonsData.getDayCurriculum(d, settings)
            assertEquals(d, c.day)
            assertTrue(c.mathLesson.title.isNotBlank())
            assertTrue(c.pythonLesson.title.isNotBlank())
            assertTrue(c.englishLesson.title.isNotBlank())
        }
    }

    @Test
    fun examRecord_clampsScoresAndComputesBadges() {
        val high = ExamRecord("exam_1", mathScore = 40, pythonScore = 50, englishScore = 25, problemScore = 15, saved = true)
        assertEquals(100, high.totalScore)
        assertEquals("عالی", high.badgeLabel)

        val mid = ExamRecord("exam_2", mathScore = 20, pythonScore = 25, englishScore = 15, problemScore = 5, saved = true)
        assertEquals(65, mid.totalScore)
        assertEquals("قابل قبول", mid.badgeLabel)

        val low = ExamRecord("exam_3", mathScore = 10, pythonScore = 10, englishScore = 10, problemScore = 5, saved = true)
        assertEquals(35, low.totalScore)
        assertEquals("نیاز به مرور", low.badgeLabel)
    }
}
