package com.example.data.curriculum

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PersianMonthInfo(
    val index: Int, // 0..11
    val name: String,
    val days: Int,
    val startDay: Int // 1..365
)

data class DayMonthLocation(
    val monthIndex: Int, // 0..11
    val monthName: String,
    val dayOfMonth: Int,
    val monthDays: Int
)

object PersianUtils {
    private val faDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    val PERSIAN_MONTHS: List<PersianMonthInfo> = listOf(
        PersianMonthInfo(0, "فروردین", 31, 1),
        PersianMonthInfo(1, "اردیبهشت", 31, 32),
        PersianMonthInfo(2, "خرداد", 31, 63),
        PersianMonthInfo(3, "تیر", 31, 94),
        PersianMonthInfo(4, "مرداد", 31, 125),
        PersianMonthInfo(5, "شهریور", 31, 156),
        PersianMonthInfo(6, "مهر", 30, 187),
        PersianMonthInfo(7, "آبان", 30, 217),
        PersianMonthInfo(8, "آذر", 30, 247),
        PersianMonthInfo(9, "دی", 30, 277),
        PersianMonthInfo(10, "بهمن", 30, 307),
        PersianMonthInfo(11, "اسفند", 29, 337)
    )

    val PERSIAN_WEEKDAYS: List<String> = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    fun toFa(value: Any): String {
        val raw = value.toString()
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(faDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toFaPercent(pct: Int): String = "${toFa(pct.coerceIn(0, 100))}٪"

    fun formatTimer(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "${toFa(mins.toString().padStart(2, '0'))}:${toFa(secs.toString().padStart(2, '0'))}"
    }

    /**
     * Bug-fixed: strictly clamps dayNum to 1..365 so negative or >365 values never produce invalid dates.
     */
    fun getDayMonthInfo(dayNum: Int): DayMonthLocation {
        val safeDay = dayNum.coerceIn(1, 365)
        var rem = safeDay
        for (m in PERSIAN_MONTHS) {
            if (rem <= m.days) {
                return DayMonthLocation(
                    monthIndex = m.index,
                    monthName = m.name,
                    dayOfMonth = rem,
                    monthDays = m.days
                )
            }
            rem -= m.days
        }
        return DayMonthLocation(11, "اسفند", 29, 29)
    }

    fun getTodayIso(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Calendar.getInstance().time)
    }

    fun parseIsoDateSafely(iso: String?): Calendar {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (!iso.isNullOrBlank()) {
            val parts = iso.trim().split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null && y in 1970..2100 && m in 1..12 && d in 1..31) {
                    cal.set(y, m - 1, d)
                }
            }
        }
        return cal
    }

    /**
     * Returns Persian Solar Hijri formatted date offset from startDateIso for a given day (1..365).
     * Pure Kotlin algorithm guarantees offline reliability across Android API 24–37 without Intl bugs.
     */
    fun getFormattedStartDateOffset(startDateIso: String?, dayNum: Int): String {
        val safeDay = dayNum.coerceIn(1, 365)
        val cal = parseIsoDateSafely(startDateIso)
        cal.add(Calendar.DAY_OF_YEAR, safeDay - 1)
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val monthName = PERSIAN_MONTHS.getOrNull((jm - 1).coerceIn(0, 11))?.name ?: "فروردین"
        return "${toFa(jd)} $monthName ${toFa(jy)}"
    }

    fun getWeekdayName(startDateIso: String?, dayNum: Int): String {
        val safeDay = dayNum.coerceIn(1, 365)
        val cal = parseIsoDateSafely(startDateIso)
        cal.add(Calendar.DAY_OF_YEAR, safeDay - 1)
        val idx = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
        return PERSIAN_WEEKDAYS[idx]
    }

    /**
     * Standard Gregorian -> Solar Hijri (Jalali) conversion (Borkowski / Kazimierz algorithm).
     */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    fun formatMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return fmt.format(cal.time)
    }
}
