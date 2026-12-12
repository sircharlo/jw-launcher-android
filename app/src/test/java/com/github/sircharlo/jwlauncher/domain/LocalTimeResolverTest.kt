package com.github.sircharlo.jwlauncher.domain

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LocalTimeResolverTest {
    private val newYork = ZoneId.of("America/New_York")

    @Test
    fun normalLocalTimeHasOneOffsetAndNormalKind() {
        val local = LocalDateTime.of(2025, 1, 15, 12, 30)
        val result = LocalTimeResolver.resolve(local, newYork)

        assertEquals(local.atOffset(ZoneOffset.of("-05:00")).toInstant(), result.instant)
        assertEquals(LocalTimeResolutionKind.NORMAL, result.kind)
        assertEquals(local, result.resolvedLocalDateTime)
    }

    @Test
    fun springForwardGapShiftsByExactGapDuration() {
        val local = LocalDateTime.of(2025, 3, 9, 2, 30)
        val result = LocalTimeResolver.resolve(local, newYork)

        assertEquals(LocalDateTime.of(2025, 3, 9, 3, 30), result.resolvedLocalDateTime)
        assertEquals(local.plusHours(1).atOffset(ZoneOffset.of("-04:00")).toInstant(), result.instant)
        assertEquals(LocalTimeResolutionKind.GAP_SHIFTED, result.kind)
    }

    @Test
    fun gapStartBoundaryAndBeforeItClassifyNormallyAndGap() {
        val before = LocalDateTime.of(2025, 3, 9, 1, 59, 59)
        val start = LocalDateTime.of(2025, 3, 9, 2, 0)

        assertEquals(LocalTimeResolutionKind.NORMAL, LocalTimeResolver.resolve(before, newYork).kind)
        assertEquals(LocalTimeResolutionKind.GAP_SHIFTED, LocalTimeResolver.resolve(start, newYork).kind)
        assertEquals(
            LocalDateTime.of(2025, 3, 9, 3, 0),
            LocalTimeResolver.resolve(start, newYork).resolvedLocalDateTime
        )
    }

    @Test
    fun gapEndBoundaryIsFirstNormalTimeAfterGap() {
        val end = LocalDateTime.of(2025, 3, 9, 3, 0)
        val result = LocalTimeResolver.resolve(end, newYork)

        assertEquals(LocalTimeResolutionKind.NORMAL, result.kind)
        assertEquals(end.atOffset(ZoneOffset.of("-04:00")).toInstant(), result.instant)
    }

    @Test
    fun fallBackOverlapChoosesEarlierOccurrenceExactlyOnce() {
        val local = LocalDateTime.of(2025, 11, 2, 1, 30)
        val result = LocalTimeResolver.resolve(local, newYork)

        assertEquals(local.atOffset(ZoneOffset.of("-04:00")).toInstant(), result.instant)
        assertEquals(LocalTimeResolutionKind.OVERLAP_EARLIER, result.kind)
        assertEquals(local, result.resolvedLocalDateTime)
        assertNotEquals(
            local.atOffset(ZoneOffset.of("-05:00")).toInstant(),
            result.instant
        )
    }

    @Test
    fun overlapBoundariesClassifyAsNormalThenOverlapThenNormal() {
        val before = LocalDateTime.of(2025, 11, 2, 0, 59, 59)
        val first = LocalDateTime.of(2025, 11, 2, 1, 0)
        val end = LocalDateTime.of(2025, 11, 2, 2, 0)

        assertEquals(LocalTimeResolutionKind.NORMAL, LocalTimeResolver.resolve(before, newYork).kind)
        assertEquals(LocalTimeResolutionKind.OVERLAP_EARLIER, LocalTimeResolver.resolve(first, newYork).kind)
        assertEquals(LocalTimeResolutionKind.NORMAL, LocalTimeResolver.resolve(end, newYork).kind)
    }

    @Test
    fun sameLocalTimeInDifferentZonesMayResolveToDifferentInstants() {
        val local = LocalDateTime.of(2025, 1, 15, 12, 30)
        val newYorkResult = LocalTimeResolver.resolve(local, newYork)
        val londonResult = LocalTimeResolver.resolve(local, ZoneId.of("Europe/London"))

        assertNotEquals(newYorkResult.instant, londonResult.instant)
        assertEquals(local, newYorkResult.resolvedLocalDateTime)
        assertEquals(local, londonResult.resolvedLocalDateTime)
    }

    @Test
    fun resolvedZoneChangeDoesNotAlterMeetingOccurrenceIdentity() {
        val local = LocalDateTime.of(2025, 1, 12, 10, 0)
        val oldResult = LocalTimeResolver.resolve(local, newYork)
        val newResult = LocalTimeResolver.resolve(local, ZoneId.of("Europe/London"))
        val original = MeetingOccurrenceId(
            WeeklyScheduleId("schedule-a"),
            local
        )

        assertNotEquals(oldResult.instant, newResult.instant)
        assertEquals(original, MeetingOccurrenceId(WeeklyScheduleId("schedule-a"), local))
        assertEquals(1, setOf(original, MeetingOccurrenceId(WeeklyScheduleId("schedule-a"), local)).size)
    }

    @Test
    fun overlapProducesOneResolvedInstant() {
        val local = LocalDateTime.of(2025, 11, 2, 1, 30)
        val result = LocalTimeResolver.resolve(local, newYork)

        assertEquals(setOf(result.instant).size, 1)
        assertEquals(LocalTimeResolutionKind.OVERLAP_EARLIER, result.kind)
    }

    @Test
    fun resolverDoesNotMutateInputOrDerivedLocalValues() {
        val local = LocalDateTime.of(2025, 11, 2, 1, 30)
        val original = local

        LocalTimeResolver.resolve(local, newYork)

        assertEquals(original, local)
    }
}
