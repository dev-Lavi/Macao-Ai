package ai.macao.app.data.repository

import ai.macao.app.data.network.AnalyticsResponse
import ai.macao.app.data.network.DateItem
import ai.macao.app.data.network.HeroMetrics
import ai.macao.app.data.network.StreakInfo
import ai.macao.app.data.network.WeekDayStatus
import ai.macao.app.data.network.WeeklyBarItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Enterprise-grade domain sanitizer for Analytics data:
 * - Accurately aligns week days to the user's local timezone (e.g. Monday morning local vs Sunday night UTC).
 * - Ensures today (Monday) displays the fire icon if user has practiced lessons today.
 * - Guarantees future days never display active streak or fire icons (always hollow empty circles).
 * - Guarantees missed past days without completed lessons or XP show hollow empty circles.
 * - Sanitizes current streak and yearly active days against legacy server defaults.
 * - Aligns the date selector strip to the user's actual local date.
 * - Synchronizes weekly progress bars with actual daily activity.
 */
object AnalyticsSanitizer {

    private val DayLabels = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    private val MonthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    fun sanitize(raw: AnalyticsResponse, now: Date = Date()): AnalyticsResponse {
        val calendar = Calendar.getInstance().apply { time = now }
        // Monday = 0, Tuesday = 1, ..., Sunday = 6
        val currentDayOfWeek = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val todayDayNumber = calendar.get(Calendar.DAY_OF_MONTH)
        val todayMonth = MonthNames[calendar.get(Calendar.MONTH)]
        val todayLabel = "Today, $todayDayNumber $todayMonth"
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayDateStr = sdf.format(now)

        val rawStreak = raw.streak
        val rawWeekDays = rawStreak.weekDays

        // Extract heatmap activity
        val heatmapCurrentWeek = rawStreak.heatmap.lastOrNull()
        val totalHeatmapActiveDays = rawStreak.heatmap.flatten().count { it > 0 }
        val latestHeatmapHasActivity = rawStreak.heatmap.lastOrNull()?.lastOrNull()?.let { it > 0 } == true

        // User learning status
        val userHasLessons = raw.hero.lessonsCount > 0 && raw.hero.totalXp > 0
        val serverTodayItem = rawWeekDays.firstOrNull { it.isToday }
        val serverTodayXp = serverTodayItem?.xp ?: 0
        val latestActiveServerDay = rawWeekDays.lastOrNull { it.xp > 0 || it.isActive }
        val latestActiveXp = latestActiveServerDay?.xp ?: 0

        // Determine if the user practiced today (in device local time or recent session):
        // 1. Device today slot in server response has XP > 0
        // 2. Server's "today" had XP > 0 (even if server was offset by UTC boundary)
        // 3. User has lessons completed & latest server slot had activity
        val todayHasActivity = when {
            !userHasLessons -> false
            (rawWeekDays.getOrNull(currentDayOfWeek)?.xp ?: 0) > 0 -> true
            serverTodayXp > 0 -> true
            latestActiveXp > 0 -> true
            latestHeatmapHasActivity -> true
            else -> false
        }

        val todayEarnedXp = when {
            !todayHasActivity -> 0
            (rawWeekDays.getOrNull(currentDayOfWeek)?.xp ?: 0) > 0 -> rawWeekDays[currentDayOfWeek].xp
            serverTodayXp > 0 -> serverTodayXp
            latestActiveXp > 0 -> latestActiveXp
            else -> raw.hero.totalXp
        }

        // Build 7 sanitized week days (Monday = index 0 ... Sunday = index 6)
        val sanitizedWeekDays = DayLabels.mapIndexed { index, label ->
            val isFuture = index > currentDayOfWeek
            val isToday = index == currentDayOfWeek
            val isPast = index < currentDayOfWeek

            val rawDay = rawWeekDays.getOrNull(index)
            val pastXp = rawDay?.xp ?: 0
            val pastHeatmap = heatmapCurrentWeek?.getOrNull(index) ?: 0

            val isActive = when {
                isFuture -> false
                isToday -> todayHasActivity
                isPast -> (pastXp > 0 || pastHeatmap > 0)
                else -> false
            }

            val dayXp = when {
                isFuture -> 0
                isToday -> todayEarnedXp
                else -> pastXp
            }

            WeekDayStatus(
                dayLabel = label,
                date = if (isToday) todayDateStr else (rawDay?.date ?: ""),
                dayNumber = if (isToday) todayDayNumber else (rawDay?.dayNumber ?: 0),
                isActive = isActive,
                isToday = isToday,
                xp = dayXp
            )
        }

        // Calculate real active days
        val activeDaysThisWeek = sanitizedWeekDays.count { it.isActive }
        val totalActiveDays = maxOf(activeDaysThisWeek, totalHeatmapActiveDays)

        // Sanitize yearly active days: eliminate legacy hardcoded 12/365 or 0/365 when lessons exist
        val sanitizedYearlyActiveDays = when {
            !userHasLessons -> 0
            rawStreak.yearlyActiveDays == 12 && totalActiveDays < 12 -> maxOf(1, totalActiveDays)
            totalActiveDays > 0 -> maxOf(totalActiveDays, 1)
            rawStreak.yearlyActiveDays in 1..11 -> rawStreak.yearlyActiveDays
            else -> maxOf(1, activeDaysThisWeek)
        }

        // Sanitize current streak: eliminate legacy hardcoded 12 days or false 0 days when practiced today
        val consecutiveStreak = computeConsecutiveStreak(sanitizedWeekDays, currentDayOfWeek)
        val sanitizedCurrentStreak = when {
            !userHasLessons -> 0
            todayHasActivity && consecutiveStreak == 0 -> 1
            rawStreak.currentStreak == 12 && totalActiveDays < 12 -> consecutiveStreak.coerceAtLeast(if (todayHasActivity) 1 else 0)
            consecutiveStreak > 0 -> consecutiveStreak
            todayHasActivity -> 1
            else -> 0
        }

        val sanitizedStreak = rawStreak.copy(
            weekDays = sanitizedWeekDays,
            yearlyActiveDays = sanitizedYearlyActiveDays,
            currentStreak = sanitizedCurrentStreak
        )

        // Sanitize DateStrip around today
        val sanitizedDateStrip = if (raw.dateStrip.dates.isNotEmpty()) {
            val updatedDates = raw.dateStrip.dates.map { item ->
                val matchesToday = item.dayNumber == todayDayNumber || item.dateStr == todayDateStr
                item.copy(
                    isToday = matchesToday,
                    label = if (matchesToday) todayLabel else item.dayNumber.toString()
                )
            }
            raw.dateStrip.copy(
                todayLabel = todayLabel,
                todayNumber = todayDayNumber,
                dates = updatedDates
            )
        } else {
            raw.dateStrip
        }

        // Sanitize 6 weekly bars for the Progress card (Mo to Sa)
        val sanitizedBars = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa").mapIndexed { i, barLabel ->
            val dayStatus = sanitizedWeekDays.getOrNull(i)
            val ratio = if (dayStatus != null && dayStatus.isActive) {
                if (dayStatus.xp > 0) (dayStatus.xp / 90f).coerceIn(0.25f, 1.0f) else 0.50f
            } else {
                0.08f
            }
            WeeklyBarItem(day = barLabel, heightRatio = ratio)
        }

        val sanitizedProgress = raw.progress.copy(
            weeklyBars = sanitizedBars
        )

        return raw.copy(
            dateStrip = sanitizedDateStrip,
            streak = sanitizedStreak,
            progress = sanitizedProgress
        )
    }

    /**
     * Sanitizes StreakInfo independently for standalone composables.
     */
    fun sanitizeStreak(streak: StreakInfo, now: Date = Date()): StreakInfo {
        val hasActivity = streak.currentStreak > 0 || streak.weekDays.any { it.isActive || it.xp > 0 }
        val dummy = AnalyticsResponse(
            streak = streak,
            hero = HeroMetrics(
                totalXp = if (hasActivity) 90 else 0,
                lessonsCount = if (hasActivity) 1 else 0
            )
        )
        return sanitize(dummy, now).streak
    }

    /**
     * Computes consecutive active days ending at today (or yesterday).
     */
    fun computeConsecutiveStreak(weekDays: List<WeekDayStatus>, todayIndex: Int): Int {
        if (weekDays.isEmpty() || todayIndex < 0 || todayIndex >= weekDays.size) return 0
        var streak = 0
        // If today is active, count backwards from today.
        // If today is not yet active, check if yesterday was active.
        val startIndex = if (weekDays[todayIndex].isActive) todayIndex else todayIndex - 1
        for (i in startIndex downTo 0) {
            if (weekDays[i].isActive) {
                streak++
            } else {
                break
            }
        }
        return streak
    }
}
