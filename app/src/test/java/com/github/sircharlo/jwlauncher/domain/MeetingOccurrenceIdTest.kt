package com.github.sircharlo.jwlauncher.domain

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MeetingOccurrenceIdTest {
    private val schedule = WeeklySchedule(
        id = WeeklyScheduleId("schedule-a"),
        actionId = SavedActionId("action-a"),
        weekday = DayOfWeek.SUNDAY,
        meetingStartTime = LocalTime.of(10, 0),
        advanceReminder = AdvanceReminder.TEN_MINUTES_BEFORE,
        enabled = true
    )
    private val meeting = LocalDateTime.of(2025, 1, 12, 10, 0)
    private val now = meeting.minusHours(1)

    private fun occurrenceId(schedule: WeeklySchedule, now: LocalDateTime = this.now): MeetingOccurrenceId {
        val occurrence = ScheduleCalculator.calculateNext(schedule, now)
        return MeetingOccurrenceId(schedule.id, occurrence.meetingAt)
    }

    @Test
    fun sameScheduleAndLocalMeetingTimeHaveEqualIdentityAndSetBehavior() {
        val original = occurrenceId(schedule)
        val recalculated = MeetingOccurrenceId(
            WeeklyScheduleId("schedule-a"),
            LocalDateTime.of(2025, 1, 12, 10, 0)
        )

        assertEquals(original, recalculated)
        assertEquals(original.hashCode(), recalculated.hashCode())
        assertTrue(recalculated in setOf(original))
        assertEquals(1, setOf(original, recalculated).size)
    }

    @Test
    fun differentScheduleOrFollowingWeekHasDifferentIdentity() {
        val original = occurrenceId(schedule)
        val otherSchedule = occurrenceId(schedule.copy(id = WeeklyScheduleId("schedule-b")))
        val followingWeek = occurrenceId(schedule, meeting.plusNanos(1))

        assertNotEquals(original, otherSchedule)
        assertNotEquals(original, followingWeek)
        assertEquals(meeting.plusWeeks(1), followingWeek.meetingAt)
        assertEquals(3, setOf(original, otherSchedule, followingWeek).size)
    }

    @Test
    fun weekdayOrMeetingTimeEditChangesIdentity() {
        val original = occurrenceId(schedule)
        val differentDay = occurrenceId(schedule.copy(weekday = DayOfWeek.MONDAY))
        val differentTime = occurrenceId(schedule.copy(meetingStartTime = LocalTime.of(11, 0)))

        assertNotEquals(original, differentDay)
        assertNotEquals(original, differentTime)
    }

    @Test
    fun reminderEditLeavesIdentityUnchangedAndStillSuppressesSubmittedOccurrence() {
        val edited = schedule.copy(advanceReminder = AdvanceReminder.THIRTY_MINUTES_BEFORE)
        val originalOccurrence = ScheduleCalculator.calculateNext(schedule, now)
        val editedOccurrence = ScheduleCalculator.calculateNext(edited, now)
        val originalId = MeetingOccurrenceId(schedule.id, originalOccurrence.meetingAt)
        val editedId = MeetingOccurrenceId(edited.id, editedOccurrence.meetingAt)

        assertNotEquals(originalOccurrence.reminderAt, editedOccurrence.reminderAt)
        assertEquals(originalId, editedId)
        assertEquals(
            ReminderSubmissionDecision.SUPPRESS_DUPLICATE,
            ReminderSubmissionDeduplication.evaluate(editedId, setOf(originalId))
        )
    }

    @Test
    fun unsubmittedOccurrenceProceedsWithoutRecordingSubmission() {
        val occurrence = occurrenceId(schedule)
        val submitted = mutableSetOf<MeetingOccurrenceId>()

        assertEquals(
            ReminderSubmissionDecision.PROCEED,
            ReminderSubmissionDeduplication.evaluate(occurrence, submitted)
        )
        assertTrue(submitted.isEmpty())
        assertEquals(
            ReminderSubmissionDecision.PROCEED,
            ReminderSubmissionDeduplication.evaluate(occurrence, submitted)
        )
    }

    @Test
    fun submittedOccurrenceIsSuppressedButFollowingWeekCanProceed() {
        val occurrence = occurrenceId(schedule)
        val submitted = setOf(occurrence)
        val followingWeek = occurrenceId(schedule, meeting.plusNanos(1))

        assertEquals(
            ReminderSubmissionDecision.SUPPRESS_DUPLICATE,
            ReminderSubmissionDeduplication.evaluate(occurrenceId(schedule), submitted)
        )
        assertEquals(
            ReminderSubmissionDecision.PROCEED,
            ReminderSubmissionDeduplication.evaluate(followingWeek, submitted)
        )
    }
}
