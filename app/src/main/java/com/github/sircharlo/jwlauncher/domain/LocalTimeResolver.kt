package com.github.sircharlo.jwlauncher.domain

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.zone.ZoneOffsetTransition

enum class LocalTimeResolutionKind {
    NORMAL,
    GAP_SHIFTED,
    OVERLAP_EARLIER
}

data class LocalTimeResolution(
    val instant: Instant,
    val kind: LocalTimeResolutionKind,
    val resolvedLocalDateTime: LocalDateTime
)

object LocalTimeResolver {
    fun resolve(localDateTime: LocalDateTime, zoneId: ZoneId): LocalTimeResolution {
        val rules = zoneId.rules
        val offsets = rules.getValidOffsets(localDateTime)

        return when (offsets.size) {
            1 -> {
                val instant = localDateTime.atOffset(offsets.single()).toInstant()
                LocalTimeResolution(
                    instant = instant,
                    kind = LocalTimeResolutionKind.NORMAL,
                    resolvedLocalDateTime = localDateTime
                )
            }

            0 -> resolveGap(localDateTime, zoneId)

            2 -> {
                val earlierInstant = offsets
                    .map { offset -> localDateTime.atOffset(offset).toInstant() }
                    .minBy { instant -> instant }

                LocalTimeResolution(
                    instant = earlierInstant,
                    kind = LocalTimeResolutionKind.OVERLAP_EARLIER,
                    resolvedLocalDateTime = localDateTime
                )
            }

            else -> throw IllegalArgumentException(
                "Unexpected valid-offset count ${offsets.size} for $localDateTime in $zoneId"
            )
        }
    }

    private fun resolveGap(localDateTime: LocalDateTime, zoneId: ZoneId): LocalTimeResolution {
        val rules = zoneId.rules
        var transitionInstant = localDateTime.minusDays(7).toInstant(ZoneOffset.UTC)
        var transition: ZoneOffsetTransition? = null

        repeat(8) {
            val candidate = rules.nextTransition(transitionInstant) ?: return@repeat
            if (candidate.isGap &&
                !localDateTime.isBefore(candidate.dateTimeBefore) &&
                localDateTime.isBefore(candidate.dateTimeAfter)
            ) {
                transition = candidate
                return@repeat
            }
            transitionInstant = candidate.instant
        }

        val gapTransition = transition
            ?: throw IllegalStateException("No applicable gap transition found for $localDateTime in $zoneId")
        val shifted = localDateTime.plus(gapTransition.duration)
        val shiftedOffsets = rules.getValidOffsets(shifted)

        if (shiftedOffsets.size != 1) {
            throw IllegalStateException(
                "Gap shift did not produce exactly one valid offset: $shifted in $zoneId"
            )
        }

        val instant = shifted.atOffset(shiftedOffsets.single()).toInstant()
        return LocalTimeResolution(
            instant = instant,
            kind = LocalTimeResolutionKind.GAP_SHIFTED,
            resolvedLocalDateTime = shifted
        )
    }
}
