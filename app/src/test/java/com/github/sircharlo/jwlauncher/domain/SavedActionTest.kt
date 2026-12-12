package com.github.sircharlo.jwlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SavedActionTest {
    @Test
    fun zoomActionStoresDomainValuesAndUsesValueEquality() {
        val action = SavedAction(
            id = SavedActionId("zoom-1"),
            label = "Sunday Meeting",
            type = SavedActionType.ZOOM,
            destination = "https://example.com/zoom",
            displayOrder = 2,
            enabled = true
        )

        assertEquals(
            SavedAction(
                id = SavedActionId("zoom-1"),
                label = "Sunday Meeting",
                type = SavedActionType.ZOOM,
                destination = "https://example.com/zoom",
                displayOrder = 2,
                enabled = true
            ),
            action
        )
        assertEquals(SavedActionId("zoom-1"), action.id)
        assertEquals("https://example.com/zoom", action.destination)
    }

    @Test
    fun broadcastingAndStreamActionsCanBeRepresented() {
        val broadcasting = SavedAction(
            id = SavedActionId("broadcast-1"),
            label = "JW Broadcasting",
            type = SavedActionType.JW_BROADCASTING,
            destination = "https://example.com/broadcast",
            displayOrder = 0,
            enabled = true
        )
        val stream = SavedAction(
            id = SavedActionId("stream-1"),
            label = "Stream",
            type = SavedActionType.JW_STREAM,
            destination = "https://example.com/stream",
            displayOrder = 1,
            enabled = true
        )

        assertEquals(SavedActionType.JW_BROADCASTING, broadcasting.type)
        assertEquals("https://example.com/broadcast", broadcasting.destination)
        assertEquals(SavedActionType.JW_STREAM, stream.type)
        assertEquals("https://example.com/stream", stream.destination)
    }

    @Test
    fun disabledStateAndDisplayOrderArePreserved() {
        val action = SavedAction(
            id = SavedActionId("zoom-2"),
            label = "Second Meeting",
            type = SavedActionType.ZOOM,
            destination = "https://example.com/zoom",
            displayOrder = 5,
            enabled = false
        )

        assertFalse(action.enabled)
        assertEquals(5, action.displayOrder)
    }
}
