package com.github.sircharlo.jwlauncher.domain

import java.time.DayOfWeek
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyScheduleTest {
    @Test
    fun scheduleStoresStableIdsMeetingDataAndEnabledState() {
        val schedule = WeeklySchedule(
            id = WeeklyScheduleId("schedule-1"),
            actionId = SavedActionId("action-1"),
            weekday = DayOfWeek.WEDNESDAY,
            meetingStartTime = LocalTime.of(19, 30),
            advanceReminder = AdvanceReminder.TEN_MINUTES_BEFORE,
            enabled = true
        )

        assertEquals(WeeklyScheduleId("schedule-1"), schedule.id)
        assertEquals(SavedActionId("action-1"), schedule.actionId)
        assertEquals(DayOfWeek.WEDNESDAY, schedule.weekday)
        assertEquals(LocalTime.of(19, 30), schedule.meetingStartTime)
        assertEquals(AdvanceReminder.TEN_MINUTES_BEFORE, schedule.advanceReminder)
        assertTrue(schedule.enabled)
    }

    @Test
    fun everyDayOfWeekCanBeRepresented() {
        DayOfWeek.entries.forEach { weekday ->
            val schedule = WeeklySchedule(
                id = WeeklyScheduleId("schedule-${weekday.name}"),
                actionId = SavedActionId("action-1"),
                weekday = weekday,
                meetingStartTime = LocalTime.NOON,
                advanceReminder = DEFAULT_ADVANCE_REMINDER,
                enabled = true
            )

            assertEquals(weekday, schedule.weekday)
        }
    }

    @Test
    fun meetingStartTimeIsPreservedExactly() {
        val meetingTime = LocalTime.of(6, 7, 8, 9)
        val schedule = WeeklySchedule(
            id = WeeklyScheduleId("schedule-1"),
            actionId = SavedActionId("action-1"),
            weekday = DayOfWeek.MONDAY,
            meetingStartTime = meetingTime,
            advanceReminder = AdvanceReminder.AT_MEETING_TIME,
            enabled = true
        )

        assertEquals(meetingTime, schedule.meetingStartTime)
    }

    @Test
    fun everyApprovedAdvanceReminderAndOffsetIsRepresented() {
        assertEquals(0, AdvanceReminder.AT_MEETING_TIME.offsetMinutes)
        assertEquals(5, AdvanceReminder.FIVE_MINUTES_BEFORE.offsetMinutes)
        assertEquals(10, AdvanceReminder.TEN_MINUTES_BEFORE.offsetMinutes)
        assertEquals(15, AdvanceReminder.FIFTEEN_MINUTES_BEFORE.offsetMinutes)
        assertEquals(30, AdvanceReminder.THIRTY_MINUTES_BEFORE.offsetMinutes)
        assertEquals(
            5,
            AdvanceReminder.entries.size
        )
    }

    @Test
    fun approvedDefaultIsTenMinutesBefore() {
        assertEquals(AdvanceReminder.TEN_MINUTES_BEFORE, DEFAULT_ADVANCE_REMINDER)
    }

    @Test
    fun enabledAndDisabledStatesArePreserved() {
        val enabled = WeeklySchedule(
            id = WeeklyScheduleId("schedule-enabled"),
            actionId = SavedActionId("action-1"),
            weekday = DayOfWeek.TUESDAY,
            meetingStartTime = LocalTime.of(18, 0),
            advanceReminder = DEFAULT_ADVANCE_REMINDER,
            enabled = true
        )
        val disabled = enabled.copy(
            id = WeeklyScheduleId("schedule-disabled"),
            enabled = false
        )

        assertTrue(enabled.enabled)
        assertFalse(disabled.enabled)
    }

    @Test
    fun scheduleUsesValueEquality() {
        val first = WeeklySchedule(
            id = WeeklyScheduleId("schedule-1"),
            actionId = SavedActionId("action-1"),
            weekday = DayOfWeek.FRIDAY,
            meetingStartTime = LocalTime.of(20, 15),
            advanceReminder = AdvanceReminder.FIFTEEN_MINUTES_BEFORE,
            enabled = true
        )
        val second = first.copy()

        assertEquals(first, second)
    }
}
