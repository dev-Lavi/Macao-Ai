package ai.macao.app

import ai.macao.app.data.network.*
import ai.macao.app.data.repository.AnalyticsSanitizer
import java.text.SimpleDateFormat
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class AnalyticsUnitTest {

    @Test
    fun testAnalyticsResponseDefaults() {
        val response = AnalyticsResponse()
        assertEquals("Today", response.dateStrip.todayLabel)
        assertEquals(0, response.streak.currentStreak)
        assertEquals(365, response.streak.yearTotalDays)
        assertEquals(0, response.hero.totalXp)
        assertEquals("Improving", response.progress.status)
        assertEquals(0, response.fluency.score)
        assertEquals("Beginner", response.fluency.level)
    }

    @Test
    fun testFirstTimeUserZeroState() {
        val initialWeekDays = listOf(
            WeekDayStatus("Mo", isActive = false),
            WeekDayStatus("Tu", isActive = false),
            WeekDayStatus("We", isActive = false),
            WeekDayStatus("Th", isActive = false),
            WeekDayStatus("Fr", isActive = false),
            WeekDayStatus("Sa", isActive = false),
            WeekDayStatus("Su", isActive = false)
        )
        val initialBars = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa").map {
            WeeklyBarItem(it, 0.08f)
        }
        val firstTimeResponse = AnalyticsResponse(
            streak = StreakInfo(
                currentStreak = 0,
                longestStreak = 0,
                yearlyActiveDays = 0,
                streakFreezeCount = 0,
                weekDays = initialWeekDays
            ),
            hero = HeroMetrics(
                totalXp = 0,
                lessonsCount = 0,
                minutesStudied = 0,
                points = 0
            ),
            progress = ProgressTracker(
                status = "Not Started",
                weeklyBars = initialBars
            ),
            fluency = FluencyTracker(
                score = 0,
                level = "Beginner",
                status = "Not Started"
            )
        )

        assertEquals(0, firstTimeResponse.streak.currentStreak)
        assertEquals(0, firstTimeResponse.hero.lessonsCount)
        assertEquals(0, firstTimeResponse.hero.totalXp)
        assertEquals(0, firstTimeResponse.streak.yearlyActiveDays)
        assertTrue(firstTimeResponse.streak.weekDays.all { !it.isActive })
        assertEquals("Not Started", firstTimeResponse.progress.status)
        assertEquals(0, firstTimeResponse.fluency.score)
    }

    @Test
    fun testXpScalingFormula() {
        // Perfect completion: 0 mistakes, 100% accuracy = 90 XP
        val mistakes0 = 0
        val acc0 = if (mistakes0 == 0) 100.0 else (100.0 - mistakes0 * 10.0).coerceIn(50.0, 85.0)
        val xp0 = if (mistakes0 == 0) 90 else (90 - mistakes0 * 10).coerceIn(30, 80)
        assertEquals(100.0, acc0, 0.01)
        assertEquals(90, xp0)

        // 1 mistake: less than 90 XP
        val mistakes1 = 1
        val acc1 = if (mistakes1 == 0) 100.0 else (100.0 - mistakes1 * 10.0).coerceIn(50.0, 85.0)
        val xp1 = if (mistakes1 == 0) 90 else (90 - mistakes1 * 10).coerceIn(30, 80)
        assertTrue(xp1 < 90)
        assertEquals(80, xp1)

        // 2 mistakes: less than 90 XP
        val mistakes2 = 2
        val xp2 = if (mistakes2 == 0) 90 else (90 - mistakes2 * 10).coerceIn(30, 80)
        assertTrue(xp2 < 90)
        assertEquals(70, xp2)
    }

    @Test
    fun testAnalyticsResponsePopulated() {
        val response = AnalyticsResponse(
            dateStrip = DateStripInfo(
                todayLabel = "Today, 8 Jul",
                todayNumber = 8,
                dates = listOf(
                    DateItem(dayNumber = 6, dateStr = "2026-07-06", isToday = false, label = "6"),
                    DateItem(dayNumber = 7, dateStr = "2026-07-07", isToday = false, label = "7"),
                    DateItem(dayNumber = 8, dateStr = "2026-07-08", isToday = true, label = "Today, 8 Jul"),
                    DateItem(dayNumber = 9, dateStr = "2026-07-09", isToday = false, label = "9")
                )
            ),
            streak = StreakInfo(
                currentStreak = 12,
                longestStreak = 18,
                yearlyActiveDays = 31,
                yearTotalDays = 365,
                streakFreezeCount = 2,
                weekDays = listOf(
                    WeekDayStatus("Mo", "2026-07-06", 6, isActive = true, isToday = false),
                    WeekDayStatus("Tu", "2026-07-07", 7, isActive = true, isToday = false),
                    WeekDayStatus("We", "2026-07-08", 8, isActive = true, isToday = true),
                    WeekDayStatus("Th", "2026-07-09", 9, isActive = false, isToday = false)
                ),
                heatmap = listOf(
                    listOf(0, 1, 2, 2, 1, 0, 0),
                    listOf(1, 2, 3, 2, 1, 1, 0)
                )
            ),
            hero = HeroMetrics(
                totalXp = 1883,
                lessonsCount = 12,
                minutesStudied = 32,
                points = 1248
            ),
            progress = ProgressTracker(
                status = "Improving",
                weeklyBars = listOf(
                    WeeklyBarItem("Mo", 0.45f),
                    WeeklyBarItem("Tu", 0.90f),
                    WeeklyBarItem("We", 0.35f),
                    WeeklyBarItem("Th", 0.88f),
                    WeeklyBarItem("Fr", 0.50f),
                    WeeklyBarItem("Sa", 0.70f)
                )
            ),
            fluency = FluencyTracker(
                score = 82,
                level = "Intermediate",
                status = "Improving",
                breakdown = FluencyBreakdown(
                    accuracy = 85,
                    speaking = 80,
                    vocabulary = 78,
                    consistency = 90
                )
            )
        )

        assertEquals("Today, 8 Jul", response.dateStrip.todayLabel)
        assertEquals(12, response.streak.currentStreak)
        assertEquals(31, response.streak.yearlyActiveDays)
        assertEquals(4, response.streak.weekDays.size)
        assertTrue(response.streak.weekDays[0].isActive)
        assertFalse(response.streak.weekDays[3].isActive)
        assertEquals(1883, response.hero.totalXp)
        assertEquals(12, response.hero.lessonsCount)
        assertEquals(32, response.hero.minutesStudied)
        assertEquals(1248, response.hero.points)
        assertEquals("Improving", response.progress.status)
        assertEquals(6, response.progress.weeklyBars.size)
        assertEquals(82, response.fluency.score)
        assertEquals("Intermediate", response.fluency.level)
        assertEquals(85, response.fluency.breakdown.accuracy)
    }

    @Test
    fun testSanitizer_FutureDaysAreAlwaysInactive() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        // Set fixed date: Monday 2026-11-02
        val mondayDate = sdf.parse("2026-11-02")!!

        // Server returned all 7 days with isActive = true (the bug reported by user)
        val rawWeekDays = listOf(
            WeekDayStatus("Mo", "2026-11-02", 2, isActive = true, xp = 90),
            WeekDayStatus("Tu", "2026-11-03", 3, isActive = true, xp = 0),
            WeekDayStatus("We", "2026-11-04", 4, isActive = true, xp = 0),
            WeekDayStatus("Th", "2026-11-05", 5, isActive = true, xp = 0),
            WeekDayStatus("Fr", "2026-11-06", 6, isActive = true, xp = 0),
            WeekDayStatus("Sa", "2026-11-07", 7, isActive = true, xp = 0),
            WeekDayStatus("Su", "2026-11-08", 8, isActive = true, xp = 0)
        )

        val raw = AnalyticsResponse(
            streak = StreakInfo(
                currentStreak = 12, // Legacy server fallback
                yearlyActiveDays = 12,
                weekDays = rawWeekDays,
                heatmap = listOf(
                    listOf(0, 0, 0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 0, 0, 0),
                    listOf(0, 0, 0, 0, 1, 0, 0), // 1 active day in past
                    listOf(3, 0, 0, 0, 0, 0, 0)  // 1 active day on Monday
                )
            ),
            hero = HeroMetrics(totalXp = 120, lessonsCount = 2)
        )

        val sanitized = AnalyticsSanitizer.sanitize(raw, mondayDate)

        // Monday (today, practiced): ACTIVE with fire icon
        assertTrue("Monday should be active", sanitized.streak.weekDays[0].isActive)
        assertEquals("Mo", sanitized.streak.weekDays[0].dayLabel)
        assertEquals(90, sanitized.streak.weekDays[0].xp)

        // Tuesday to Sunday (future days): INACTIVE empty circles
        for (i in 1..6) {
            val day = sanitized.streak.weekDays[i]
            assertFalse("${day.dayLabel} (future) must be inactive", day.isActive)
            assertEquals(0, day.xp)
        }

        // Streak sanitized: was 12 from fake fallback, now 1 day
        assertEquals(1, sanitized.streak.currentStreak)
        // Yearly active days: 2 days (matches heatmap count of 2 active dots)
        assertEquals(2, sanitized.streak.yearlyActiveDays)
    }

    @Test
    fun testSanitizer_MissedDaysShowEmptyCircle() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        // Set fixed date: Wednesday 2026-11-04
        val wednesdayDate = sdf.parse("2026-11-04")!!

        // Practiced Monday, missed Tuesday, practiced Wednesday
        val rawWeekDays = listOf(
            WeekDayStatus("Mo", "2026-11-02", 2, isActive = true, xp = 90),
            WeekDayStatus("Tu", "2026-11-03", 3, isActive = false, xp = 0),
            WeekDayStatus("We", "2026-11-04", 4, isActive = true, xp = 90),
            WeekDayStatus("Th", "2026-11-05", 5, isActive = false, xp = 0),
            WeekDayStatus("Fr", "2026-11-06", 6, isActive = false, xp = 0),
            WeekDayStatus("Sa", "2026-11-07", 7, isActive = false, xp = 0),
            WeekDayStatus("Su", "2026-11-08", 8, isActive = false, xp = 0)
        )

        val raw = AnalyticsResponse(
            streak = StreakInfo(
                currentStreak = 1,
                yearlyActiveDays = 2,
                weekDays = rawWeekDays,
                heatmap = listOf(
                    List(7) { 0 },
                    List(7) { 0 },
                    List(7) { 0 },
                    List(7) { 0 },
                    listOf(2, 0, 2, 0, 0, 0, 0)
                )
            ),
            hero = HeroMetrics(totalXp = 180, lessonsCount = 2)
        )

        val sanitized = AnalyticsSanitizer.sanitize(raw, wednesdayDate)

        assertTrue("Monday was practiced", sanitized.streak.weekDays[0].isActive)
        assertFalse("Tuesday was missed - must be empty circle", sanitized.streak.weekDays[1].isActive)
        assertTrue("Wednesday was practiced", sanitized.streak.weekDays[2].isActive)
        assertFalse("Thursday is future - must be empty circle", sanitized.streak.weekDays[3].isActive)
        assertFalse("Friday is future - must be empty circle", sanitized.streak.weekDays[4].isActive)
        assertFalse("Saturday is future - must be empty circle", sanitized.streak.weekDays[5].isActive)
        assertFalse("Sunday is future - must be empty circle", sanitized.streak.weekDays[6].isActive)
    }

    @Test
    fun testSanitizer_FirstTimeUserZeroState() {
        val raw = AnalyticsResponse(
            streak = StreakInfo(
                currentStreak = 12, // legacy fallback
                yearlyActiveDays = 12,
                weekDays = List(7) { WeekDayStatus(isActive = true) }
            ),
            hero = HeroMetrics(totalXp = 0, lessonsCount = 0)
        )

        val sanitized = AnalyticsSanitizer.sanitize(raw)
        assertEquals(0, sanitized.streak.currentStreak)
        assertEquals(0, sanitized.streak.yearlyActiveDays)
        assertTrue(sanitized.streak.weekDays.all { !it.isActive })
    }

    @Test
    fun testSanitizer_UtcServerBoundary_MondayShowsFireWhenPracticedToday() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        // Device is in India (+05:30): Monday 2026-11-02
        val mondayDate = sdf.parse("2026-11-02")!!

        // Server in UTC was at Sunday 2026-11-01, returned Sunday as "isToday" with 80 XP
        val rawWeekDays = listOf(
            WeekDayStatus("Mo", "2026-10-26", 26, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("Tu", "2026-10-27", 27, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("We", "2026-10-28", 28, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("Th", "2026-10-29", 29, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("Fr", "2026-10-30", 30, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("Sa", "2026-10-31", 31, isActive = true, isToday = false, xp = 0),
            WeekDayStatus("Su", "2026-11-01", 1,  isActive = true, isToday = true,  xp = 80)
        )

        val raw = AnalyticsResponse(
            streak = StreakInfo(
                currentStreak = 12,
                yearlyActiveDays = 12,
                weekDays = rawWeekDays,
                heatmap = listOf(
                    List(7) { 0 },
                    List(7) { 0 },
                    List(7) { 0 },
                    List(7) { 0 },
                    listOf(0, 0, 0, 0, 0, 0, 2)
                )
            ),
            hero = HeroMetrics(totalXp = 80, lessonsCount = 2, minutesStudied = 3, points = 53)
        )

        val sanitized = AnalyticsSanitizer.sanitize(raw, mondayDate)

        // Monday (today on user device) MUST be active with fire icon and 80 XP
        assertTrue("Monday must have fire icon active", sanitized.streak.weekDays[0].isActive)
        assertTrue("Monday is today", sanitized.streak.weekDays[0].isToday)
        assertEquals(80, sanitized.streak.weekDays[0].xp)
        assertEquals("Mo", sanitized.streak.weekDays[0].dayLabel)

        // Tuesday through Sunday must be hollow empty circles
        for (i in 1..6) {
            val day = sanitized.streak.weekDays[i]
            assertFalse("${day.dayLabel} must be inactive empty circle", day.isActive)
            assertFalse("${day.dayLabel} must not be today", day.isToday)
            assertEquals(0, day.xp)
        }

        // Streak must be 1 day (not 12, not 0)
        assertEquals(1, sanitized.streak.currentStreak)
        // Yearly active days must be 1 (not 12, not 0)
        assertEquals(1, sanitized.streak.yearlyActiveDays)
    }
}
