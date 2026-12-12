package com.github.sircharlo.jwlauncher.domain

import java.time.DayOfWeek
import java.time.LocalTime

@JvmInline
value class WeeklyScheduleId(val value: String)

enum class AdvanceReminder(val offsetMinutes: Int) {
    AT_MEETING_TIME(0),
    FIVE_MINUTES_BEFORE(5),
    TEN_MINUTES_BEFORE(10),
    FIFTEEN_MINUTES_BEFORE(15),
    THIRTY_MINUTES_BEFORE(30)
}

val DEFAULT_ADVANCE_REMINDER = AdvanceReminder.TEN_MINUTES_BEFORE

data class WeeklySchedule(
    val id: WeeklyScheduleId,
    val actionId: SavedActionId,
    val weekday: DayOfWeek,
    val meetingStartTime: LocalTime,
    val advanceReminder: AdvanceReminder,
    val enabled: Boolean
)
