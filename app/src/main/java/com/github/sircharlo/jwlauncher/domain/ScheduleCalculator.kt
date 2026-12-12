package com.github.sircharlo.jwlauncher.domain

import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/** Local calendar values, not absolute moments in a timezone. */
data class ScheduleOccurrence(
    val meetingAt: LocalDateTime,
    val reminderAt: LocalDateTime
)

object ScheduleCalculator {
    /**
     * Finds the next meeting, including one starting exactly at [now].
     * The desired reminder may already have passed.
     */
    fun calculateNext(schedule: WeeklySchedule, now: LocalDateTime): ScheduleOccurrence {
        val date = now.toLocalDate().with(TemporalAdjusters.nextOrSame(schedule.weekday))
        val candidate = date.atTime(schedule.meetingStartTime)
        val meetingAt = if (candidate < now) candidate.plusWeeks(1) else candidate
        val reminderAt = meetingAt.minusMinutes(schedule.advanceReminder.offsetMinutes.toLong())

        return ScheduleOccurrence(meetingAt = meetingAt, reminderAt = reminderAt)
    }
}
