package com.github.sircharlo.jwlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DestinationValidatorTest {
    @Test
    fun malformedUriAndUnsupportedSchemeAreInvalid() {
        assertInvalid(SavedActionType.ZOOM, "https://[invalid")
        assertInvalid(SavedActionType.ZOOM, "zoommtg://zoom.us/j/123456789")
        assertInvalid(SavedActionType.ZOOM, "ftp://zoom.us/j/123456789")
    }

    @Test
    fun supportedZoomJoinDestinationsAreValid() {
        assertValid(SavedActionType.ZOOM, "https://zoom.us/j/123456789")
        assertValid(
            SavedActionType.ZOOM,
            "https://organization.zoom.us/j/123456789?pwd=synthetic&uname=Guest"
        )
    }

    @Test
    fun zoomRejectsHttpOtherPathsAndLookalikeHosts() {
        assertInvalid(SavedActionType.ZOOM, "http://zoom.us/j/123456789")
        assertInvalid(SavedActionType.ZOOM, "https://zoom.us/account")
        assertInvalid(SavedActionType.ZOOM, "https://zoom.us.example.com/j/123456789")
        assertInvalid(SavedActionType.ZOOM, "https://fakezoom.us/j/123456789")
        assertInvalid(SavedActionType.ZOOM, "zoommtg://zoom.us/j/123456789")
    }

    @Test
    fun broadcastingOfficialHostsAreValid() {
        assertValid(SavedActionType.JW_BROADCASTING, "https://jw.org/en/library/videos/")
        assertValid(SavedActionType.JW_BROADCASTING, "https://www.jw.org/en/broadcasting/")
    }

    @Test
    fun broadcastingRejectsHttpAndLookalikeHosts() {
        assertInvalid(SavedActionType.JW_BROADCASTING, "http://jw.org/en/")
        assertInvalid(SavedActionType.JW_BROADCASTING, "https://jw.org.example.com/en/")
        assertInvalid(SavedActionType.JW_BROADCASTING, "https://fakejw.org/en/")
    }

    @Test
    fun streamCandidateHostIsValidOnHttps() {
        assertValid(SavedActionType.JW_STREAM, "https://stream.jw.org/")
        assertValid(SavedActionType.JW_STREAM, "https://stream.jw.org/home?playerOpen=true")
    }

    @Test
    fun streamRejectsHttpAndUnsupportedOrLookalikeHosts() {
        assertInvalid(SavedActionType.JW_STREAM, "http://stream.jw.org/")
        assertInvalid(SavedActionType.JW_STREAM, "https://stream.jw.org.example.com/")
        assertInvalid(SavedActionType.JW_STREAM, "https://fakestream.jw.org/")
        assertInvalid(SavedActionType.JW_STREAM, "https://jwstream.org/")
    }

    @Test
    fun wrongActionDestinationCombinationIsUnsupported() {
        assertEquals(
            DestinationValidationResult.UNSUPPORTED_ACTION_DESTINATION,
            DestinationValidator.validate(
                SavedActionType.JW_BROADCASTING,
                "https://zoom.us/j/123456789"
            )
        )
        assertEquals(
            DestinationValidationResult.UNSUPPORTED_ACTION_DESTINATION,
            DestinationValidator.validate(
                SavedActionType.ZOOM,
                "https://stream.jw.org/"
            )
        )
    }

    @Test
    fun savedActionOverloadUsesSavedActionPolicy() {
        val action = SavedAction(
            id = SavedActionId("stream-1"),
            label = "Stream",
            type = SavedActionType.JW_STREAM,
            destination = "https://stream.jw.org/home",
            displayOrder = 1,
            enabled = true
        )

        assertEquals(
            DestinationValidationResult.VALID,
            DestinationValidator.validate(action)
        )
    }

    private fun assertValid(type: SavedActionType, destination: String) {
        assertEquals(
            DestinationValidationResult.VALID,
            DestinationValidator.validate(type, destination)
        )
    }

    private fun assertInvalid(type: SavedActionType, destination: String) {
        assertEquals(
            DestinationValidationResult.INVALID,
            DestinationValidator.validate(type, destination)
        )
    }
}
