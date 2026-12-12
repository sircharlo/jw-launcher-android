package com.github.sircharlo.jwlauncher.persistence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigurationProtoTest {
    @Test
    fun generatedRootSupportsVersionAndEmptyCollections() {
        val configuration = AppConfiguration.newBuilder()
            .setSchemaVersion(1)
            .build()

        assertEquals(1, configuration.schemaVersion)
        assertTrue(configuration.savedActionsList.isEmpty())
        assertTrue(configuration.weeklySchedulesList.isEmpty())
        assertTrue(configuration.submittedReminderOccurrencesList.isEmpty())
        assertEquals(0, AppConfiguration.getDefaultInstance().savedActionsCount)
    }

    @Test
    fun allSavedActionTypesAndUnspecifiedAreDistinct() {
        val values = listOf(
            ActionType.ACTION_TYPE_UNSPECIFIED,
            ActionType.ZOOM,
            ActionType.JW_BROADCASTING,
            ActionType.JW_STREAM
        )

        assertEquals(setOf(0, 1, 2, 3), values.map { it.number }.toSet())
        assertNotEquals(ActionType.ACTION_TYPE_UNSPECIFIED, ActionType.ZOOM)
    }

    @Test
    fun savedActionPreservesStableIdentityAndInvalidStateCanBeRepresented() {
        val valid = SavedAction.newBuilder()
            .setStableId("action-a")
            .setLabel("Sunday Meeting")
            .setActionType(ActionType.ZOOM)
            .setDestination("https://example.com/zoom")
            .setDisplayOrder(2)
            .setEnabled(true)
            .build()
        val unspecified = SavedAction.newBuilder()
            .setActionType(ActionType.ACTION_TYPE_UNSPECIFIED)
            .build()

        assertEquals("action-a", valid.stableId)
        assertEquals(ActionType.ZOOM, valid.actionType)
        assertEquals("", unspecified.stableId)
        assertEquals(ActionType.ACTION_TYPE_UNSPECIFIED, unspecified.actionType)
    }

    @Test
    fun everyWeekdayAndUnspecifiedAreDistinct() {
        val values = listOf(
            DayOfWeek.DAY_OF_WEEK_UNSPECIFIED,
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY
        )

        assertEquals(setOf(0, 1, 2, 3, 4, 5, 6, 7), values.map { it.number }.toSet())
        assertNotEquals(DayOfWeek.DAY_OF_WEEK_UNSPECIFIED, DayOfWeek.MONDAY)
    }

    @Test
    fun everyAdvanceReminderAndUnspecifiedAreDistinct() {
        val values = listOf(
            AdvanceReminder.ADVANCE_REMINDER_UNSPECIFIED,
            AdvanceReminder.AT_MEETING_TIME,
            AdvanceReminder.FIVE_MINUTES_BEFORE,
            AdvanceReminder.TEN_MINUTES_BEFORE,
            AdvanceReminder.FIFTEEN_MINUTES_BEFORE,
            AdvanceReminder.THIRTY_MINUTES_BEFORE
        )

        assertEquals(setOf(0, 1, 2, 3, 4, 5), values.map { it.number }.toSet())
        assertNotEquals(
            AdvanceReminder.ADVANCE_REMINDER_UNSPECIFIED,
            AdvanceReminder.AT_MEETING_TIME
        )
    }

    @Test
    fun weeklySchedulePreservesReferencesAndLosslessLocalTime() {
        val meetingTime = LocalTimeValue.newBuilder()
            .setHour(10)
            .setMinute(45)
            .setSecond(23)
            .setNanosecond(987654321)
            .build()
        val schedule = WeeklySchedule.newBuilder()
            .setStableId("schedule-a")
            .setReferencedSavedActionId("action-a")
            .setWeekday(DayOfWeek.SUNDAY)
            .setLocalMeetingStartTime(meetingTime)
            .setAdvanceReminder(AdvanceReminder.TEN_MINUTES_BEFORE)
            .setEnabled(true)
            .build()

        assertEquals("schedule-a", schedule.stableId)
        assertEquals("action-a", schedule.referencedSavedActionId)
        assertEquals(DayOfWeek.SUNDAY, schedule.weekday)
        assertEquals(10, schedule.localMeetingStartTime.hour)
        assertEquals(45, schedule.localMeetingStartTime.minute)
        assertEquals(23, schedule.localMeetingStartTime.second)
        assertEquals(987654321, schedule.localMeetingStartTime.nanosecond)
    }

    @Test
    fun submittedOccurrencePreservesScheduleAndLocalDateTimeOnly() {
        val meetingAt = LocalDateTimeValue.newBuilder()
            .setYear(2026)
            .setMonth(12)
            .setDay(11)
            .setHour(10)
            .setMinute(45)
            .setSecond(23)
            .setNanosecond(987654321)
            .build()
        val occurrence = SubmittedReminderOccurrence.newBuilder()
            .setWeeklyScheduleId("schedule-a")
            .setLocalMeetingAt(meetingAt)
            .build()

        assertEquals("schedule-a", occurrence.weeklyScheduleId)
        assertEquals(2026, occurrence.localMeetingAt.year)
        assertEquals(12, occurrence.localMeetingAt.month)
        assertEquals(11, occurrence.localMeetingAt.day)
        assertEquals(10, occurrence.localMeetingAt.hour)
        assertEquals(45, occurrence.localMeetingAt.minute)
        assertEquals(23, occurrence.localMeetingAt.second)
        assertEquals(987654321, occurrence.localMeetingAt.nanosecond)
    }

    @Test
    fun schemaCanRepresentInvalidEnumsEmptyIdsAndBrokenReferences() {
        val invalidAction = SavedAction.newBuilder()
            .setActionType(ActionType.ACTION_TYPE_UNSPECIFIED)
            .build()
        val invalidSchedule = WeeklySchedule.newBuilder()
            .setStableId("")
            .setReferencedSavedActionId("missing-action")
            .setWeekday(DayOfWeek.DAY_OF_WEEK_UNSPECIFIED)
            .setAdvanceReminder(AdvanceReminder.ADVANCE_REMINDER_UNSPECIFIED)
            .build()

        assertEquals("", invalidAction.stableId)
        assertEquals(ActionType.ACTION_TYPE_UNSPECIFIED, invalidAction.actionType)
        assertEquals("", invalidSchedule.stableId)
        assertEquals("missing-action", invalidSchedule.referencedSavedActionId)
        assertEquals(DayOfWeek.DAY_OF_WEEK_UNSPECIFIED, invalidSchedule.weekday)
        assertEquals(
            AdvanceReminder.ADVANCE_REMINDER_UNSPECIFIED,
            invalidSchedule.advanceReminder
        )
    }

    @Test
    fun ordinaryProtoRoundTripPreservesConfiguration() {
        val original = AppConfiguration.newBuilder()
            .setSchemaVersion(1)
            .addSavedActions(
                SavedAction.newBuilder()
                    .setStableId("action-a")
                    .setLabel("Meeting")
                    .setActionType(ActionType.ZOOM)
                    .setDestination("https://example.com")
                    .setDisplayOrder(1)
                    .setEnabled(true)
            )
            .addWeeklySchedules(
                WeeklySchedule.newBuilder()
                    .setStableId("schedule-a")
                    .setReferencedSavedActionId("action-a")
                    .setWeekday(DayOfWeek.MONDAY)
                    .setLocalMeetingStartTime(
                        LocalTimeValue.newBuilder()
                            .setHour(9)
                            .setMinute(30)
                            .setSecond(15)
                            .setNanosecond(123)
                    )
                    .setAdvanceReminder(AdvanceReminder.FIVE_MINUTES_BEFORE)
                    .setEnabled(true)
            )
            .build()

        val restored = AppConfiguration.parseFrom(original.toByteArray())

        assertEquals(original, restored)
        assertEquals(1, restored.savedActionsCount)
        assertEquals(1, restored.weeklySchedulesCount)
        assertEquals(123, restored.getWeeklySchedules(0).localMeetingStartTime.nanosecond)
    }
}
