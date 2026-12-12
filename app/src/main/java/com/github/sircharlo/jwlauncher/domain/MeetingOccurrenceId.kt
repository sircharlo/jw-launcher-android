package com.github.sircharlo.jwlauncher.domain

import java.time.LocalDateTime

/** Identifies a meeting by schedule and local meeting time, independent of its reminder. */
data class MeetingOccurrenceId(
    val scheduleId: WeeklyScheduleId,
    val meetingAt: LocalDateTime
)

enum class ReminderSubmissionDecision {
    PROCEED,
    SUPPRESS_DUPLICATE
}

object ReminderSubmissionDeduplication {
    /**
     * Checks previously submitted reminders without recording a submission.
     * Durable state and successful notification submission are handled elsewhere.
     */
    fun evaluate(
        occurrenceId: MeetingOccurrenceId,
        reminderSubmitted: Set<MeetingOccurrenceId>
    ): ReminderSubmissionDecision =
        if (occurrenceId in reminderSubmitted) {
            ReminderSubmissionDecision.SUPPRESS_DUPLICATE
        } else {
            ReminderSubmissionDecision.PROCEED
        }
}
