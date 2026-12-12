package com.github.sircharlo.jwlauncher.domain

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRegistrationPolicyTest {
    private val meeting = LocalDateTime.of(2025, 1, 7, 19, 0)
    private val reminder = meeting.minusMinutes(10)

    @Test
    fun futureReminderSchedulesFuture() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            reminder.minusMinutes(1)
        )

        assertEquals(ReminderRegistrationAction.SCHEDULE_FUTURE, result.action)
        assertNull(result.dueNowReason)
    }

    @Test
    fun reminderExactlyNowIsDueNow() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            reminder
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.REMINDER_DUE_NOW, result.dueNowReason)
    }

    @Test
    fun lateReminderForUpcomingMeetingIsLateRecovery() {
        val now = reminder.plusMinutes(1)
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            now
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.LATE_RECOVERY, result.dueNowReason)
    }

    @Test
    fun meetingExactlyNowWithPriorReminderStartsMeetingNow() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            meeting
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.MEETING_STARTS_NOW, result.dueNowReason)
    }

    @Test
    fun meetingExactlyNowWithAtMeetingReminderStartsMeetingNow() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, meeting),
            meeting
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.MEETING_STARTS_NOW, result.dueNowReason)
    }

    @Test
    fun staleMeetingAdvancesToNextOccurrence() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            meeting.plusNanos(1)
        )

        assertEquals(ReminderRegistrationAction.ADVANCE_TO_NEXT_OCCURRENCE, result.action)
        assertNull(result.dueNowReason)
    }

    @Test
    fun staleMeetingTakesPrecedenceOverLateReminder() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            meeting.plusMinutes(1)
        )

        assertEquals(ReminderRegistrationAction.ADVANCE_TO_NEXT_OCCURRENCE, result.action)
        assertNull(result.dueNowReason)
    }

    @Test
    fun boundaryImmediatelyBeforeReminderSchedulesFuture() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            reminder.minusNanos(1)
        )

        assertEquals(ReminderRegistrationAction.SCHEDULE_FUTURE, result.action)
    }

    @Test
    fun boundaryImmediatelyAfterReminderIsLateRecovery() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            reminder.plusNanos(1)
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.LATE_RECOVERY, result.dueNowReason)
    }

    @Test
    fun boundaryImmediatelyBeforeMeetingIsLateRecovery() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            meeting.minusNanos(1)
        )

        assertEquals(ReminderRegistrationAction.DUE_NOW, result.action)
        assertEquals(DueNowReason.LATE_RECOVERY, result.dueNowReason)
    }

    @Test
    fun boundaryImmediatelyAfterMeetingAdvances() {
        val result = ReminderRegistrationPolicy.evaluate(
            ScheduleOccurrence(meeting, reminder),
            meeting.plusNanos(1)
        )

        assertEquals(ReminderRegistrationAction.ADVANCE_TO_NEXT_OCCURRENCE, result.action)
    }

    @Test
    fun evaluationDoesNotMutateInputOccurrence() {
        val occurrence = ScheduleOccurrence(meeting, reminder)
        val original = occurrence.copy()

        ReminderRegistrationPolicy.evaluate(occurrence, reminder)

        assertEquals(original, occurrence)
    }

    @Test
    fun reminderLaterThanMeetingIsRejected() {
        val inconsistent = ScheduleOccurrence(meeting, meeting.plusMinutes(1))

        try {
            ReminderRegistrationPolicy.evaluate(inconsistent, reminder)
            throw AssertionError("Expected inconsistent occurrence to be rejected")
        } catch (exception: IllegalArgumentException) {
            assertEquals("Reminder cannot be later than meeting", exception.message)
        }
    }
}
