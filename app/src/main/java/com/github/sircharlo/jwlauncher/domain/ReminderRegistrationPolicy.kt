package com.github.sircharlo.jwlauncher.domain

import java.time.LocalDateTime

enum class ReminderRegistrationAction {
    SCHEDULE_FUTURE,
    DUE_NOW,
    ADVANCE_TO_NEXT_OCCURRENCE
}

enum class DueNowReason {
    REMINDER_DUE_NOW,
    LATE_RECOVERY,
    MEETING_STARTS_NOW
}

data class ReminderRegistrationResult(
    val action: ReminderRegistrationAction,
    val dueNowReason: DueNowReason? = null
)

object ReminderRegistrationPolicy {
    fun evaluate(
        occurrence: ScheduleOccurrence,
        now: LocalDateTime
    ): ReminderRegistrationResult {
        require(occurrence.reminderAt <= occurrence.meetingAt) {
            "Reminder cannot be later than meeting"
        }

        if (occurrence.meetingAt < now) {
            return ReminderRegistrationResult(ReminderRegistrationAction.ADVANCE_TO_NEXT_OCCURRENCE)
        }
        if (occurrence.meetingAt == now) {
            return ReminderRegistrationResult(
                ReminderRegistrationAction.DUE_NOW,
                DueNowReason.MEETING_STARTS_NOW
            )
        }
        if (occurrence.reminderAt < now) {
            return ReminderRegistrationResult(
                ReminderRegistrationAction.DUE_NOW,
                DueNowReason.LATE_RECOVERY
            )
        }
        if (occurrence.reminderAt == now) {
            return ReminderRegistrationResult(
                ReminderRegistrationAction.DUE_NOW,
                DueNowReason.REMINDER_DUE_NOW
            )
        }
        return ReminderRegistrationResult(ReminderRegistrationAction.SCHEDULE_FUTURE)
    }
}
