package com.github.sircharlo.jwlauncher.domain

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleCalculatorTest {
    private val schedule = WeeklySchedule(
        id = WeeklyScheduleId("schedule-test"),
        actionId = SavedActionId("action-test"),
        weekday = DayOfWeek.TUESDAY,
        meetingStartTime = LocalTime.of(19, 0),
        advanceReminder = AdvanceReminder.TEN_MINUTES_BEFORE,
        enabled = true
    )
    private val meeting = LocalDateTime.of(2025, 1, 7, 19, 0)

    @Test
    fun sameWeekdayLaterTodayReturnsToday() {
        val occurrence = ScheduleCalculator.calculateNext(schedule, meeting.withHour(14))

        assertEquals(meeting, occurrence.meetingAt)
        assertEquals(meeting.minusMinutes(10), occurrence.reminderAt)
    }

    @Test
    fun meetingComparisonIncludesExactlyNowButNotImmediatelyAfter() {
        assertEquals(meeting, ScheduleCalculator.calculateNext(schedule, meeting.minusNanos(1)).meetingAt)
        assertEquals(meeting, ScheduleCalculator.calculateNext(schedule, meeting).meetingAt)
        assertEquals(meeting.plusWeeks(1), ScheduleCalculator.calculateNext(schedule, meeting.plusNanos(1)).meetingAt)
    }

    @Test
    fun sameWeekdayAfterMeetingReturnsNextWeek() {
        val occurrence = ScheduleCalculator.calculateNext(schedule, meeting.plusHours(1))

        assertEquals(LocalDateTime.of(2025, 1, 14, 19, 0), occurrence.meetingAt)
    }

    @Test
    fun differentWeekdayReturnsNextMatchingDateIncludingWeekAndYearBoundary() {
        val monday = LocalDateTime.of(2025, 1, 6, 12, 0)
        val sunday = LocalDateTime.of(2025, 1, 12, 12, 0)
        val yearEnd = LocalDateTime.of(2025, 12, 31, 12, 0)

        assertEquals(meeting, ScheduleCalculator.calculateNext(schedule, monday).meetingAt)
        assertEquals(LocalDateTime.of(2025, 1, 14, 19, 0), ScheduleCalculator.calculateNext(schedule, sunday).meetingAt)
        assertEquals(LocalDateTime.of(2026, 1, 6, 19, 0), ScheduleCalculator.calculateNext(schedule, yearEnd).meetingAt)
    }

    @Test
    fun calculatesEveryWeekday() {
        val now = LocalDateTime.of(2025, 1, 6, 12, 0)
        val expectedDates = listOf(
            LocalDateTime.of(2025, 1, 6, 19, 0),
            LocalDateTime.of(2025, 1, 7, 19, 0),
            LocalDateTime.of(2025, 1, 8, 19, 0),
            LocalDateTime.of(2025, 1, 9, 19, 0),
            LocalDateTime.of(2025, 1, 10, 19, 0),
            LocalDateTime.of(2025, 1, 11, 19, 0),
            LocalDateTime.of(2025, 1, 12, 19, 0)
        )

        DayOfWeek.entries.zip(expectedDates).forEach { (weekday, expected) ->
            assertEquals(weekday.name, expected, ScheduleCalculator.calculateNext(schedule.copy(weekday = weekday), now).meetingAt)
        }
    }

    @Test
    fun calculatesEveryApprovedReminderOffsetWithoutMovingMeeting() {
        val expected = mapOf(
            AdvanceReminder.AT_MEETING_TIME to LocalDateTime.of(2025, 1, 7, 19, 0),
            AdvanceReminder.FIVE_MINUTES_BEFORE to LocalDateTime.of(2025, 1, 7, 18, 55),
            AdvanceReminder.TEN_MINUTES_BEFORE to LocalDateTime.of(2025, 1, 7, 18, 50),
            AdvanceReminder.FIFTEEN_MINUTES_BEFORE to LocalDateTime.of(2025, 1, 7, 18, 45),
            AdvanceReminder.THIRTY_MINUTES_BEFORE to LocalDateTime.of(2025, 1, 7, 18, 30)
        )

        expected.forEach { (advance, reminder) ->
            val occurrence = ScheduleCalculator.calculateNext(schedule.copy(advanceReminder = advance), meeting.withHour(14))
            assertEquals(advance.name, meeting, occurrence.meetingAt)
            assertEquals(advance.name, reminder, occurrence.reminderAt)
            assertTrue(occurrence.reminderAt <= occurrence.meetingAt)
        }
    }

    @Test
    fun reminderCanCrossIntoPreviousDate() {
        val sunday = schedule.copy(
            weekday = DayOfWeek.SUNDAY,
            meetingStartTime = LocalTime.of(0, 5)
        )
        val occurrence = ScheduleCalculator.calculateNext(sunday, LocalDateTime.of(2025, 1, 11, 12, 0))

        assertEquals(LocalDateTime.of(2025, 1, 12, 0, 5), occurrence.meetingAt)
        assertEquals(LocalDateTime.of(2025, 1, 11, 23, 55), occurrence.reminderAt)
    }

    @Test
    fun reminderComparisonDoesNotChangeUpcomingMeeting() {
        val reminder = meeting.minusMinutes(10)

        listOf(reminder.minusNanos(1), reminder, reminder.plusNanos(1)).forEach { now ->
            val occurrence = ScheduleCalculator.calculateNext(schedule, now)
            assertEquals(meeting, occurrence.meetingAt)
            assertEquals(reminder, occurrence.reminderAt)
        }
    }

    @Test
    fun passedReminderDoesNotSkipUpcomingMeeting() {
        val occurrence = ScheduleCalculator.calculateNext(schedule, meeting.minusMinutes(5))

        assertEquals(meeting, occurrence.meetingAt)
        assertEquals(meeting.minusMinutes(10), occurrence.reminderAt)
    }

    @Test
    fun enabledStateDoesNotAffectCalculationOrMutateInput() {
        val original = schedule.copy()
        val enabled = ScheduleCalculator.calculateNext(schedule, meeting.minusHours(1))
        val disabledSchedule = schedule.copy(enabled = false)
        val disabledOriginal = disabledSchedule.copy()
        val disabled = ScheduleCalculator.calculateNext(disabledSchedule, meeting.minusHours(1))

        assertEquals(enabled, disabled)
        assertEquals(original, schedule)
        assertEquals(disabledOriginal, disabledSchedule)
    }
}
