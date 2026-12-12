package com.github.sircharlo.jwlauncher.domain

import java.net.URI
import java.net.URISyntaxException

enum class DestinationValidationResult {
    VALID,
    INVALID,
    UNSUPPORTED_ACTION_DESTINATION
}

object DestinationValidator {
    private val zoomJoinPath = Regex("^/j/[0-9]{9,11}/?$")

    fun validate(action: SavedAction): DestinationValidationResult =
        validate(action.type, action.destination)

    fun validate(
        type: SavedActionType,
        destination: String
    ): DestinationValidationResult {
        val uri = try {
            URI(destination)
        } catch (_: URISyntaxException) {
            return DestinationValidationResult.INVALID
        } catch (_: IllegalArgumentException) {
            return DestinationValidationResult.INVALID
        }

        if (!uri.isAbsolute ||
            uri.isOpaque ||
            !uri.scheme.equals("https", ignoreCase = true) ||
            uri.rawUserInfo != null ||
            uri.port != -1
        ) {
            return DestinationValidationResult.INVALID
        }

        val host = uri.host?.lowercase() ?: return DestinationValidationResult.INVALID

        if (!hostMatchesAction(type, host)) {
            return if (hostBelongsToSupportedAction(host)) {
                DestinationValidationResult.UNSUPPORTED_ACTION_DESTINATION
            } else {
                DestinationValidationResult.INVALID
            }
        }

        return when (type) {
            SavedActionType.ZOOM -> {
                if (isZoomHost(host) && zoomJoinPath.matches(uri.rawPath.orEmpty())) {
                    DestinationValidationResult.VALID
                } else {
                    DestinationValidationResult.INVALID
                }
            }

            SavedActionType.JW_BROADCASTING ->
                DestinationValidationResult.VALID

            SavedActionType.JW_STREAM ->
                DestinationValidationResult.VALID
        }
    }

    private fun hostMatchesAction(type: SavedActionType, host: String): Boolean =
        when (type) {
            SavedActionType.ZOOM -> isZoomHost(host)
            SavedActionType.JW_BROADCASTING -> host == "jw.org" || host == "www.jw.org"
            SavedActionType.JW_STREAM -> host == "stream.jw.org"
        }

    private fun hostBelongsToSupportedAction(host: String): Boolean =
        isZoomHost(host) ||
            host == "jw.org" ||
            host == "www.jw.org" ||
            host == "stream.jw.org"

    private fun isZoomHost(host: String): Boolean =
        host == "zoom.us" || host.endsWith(".zoom.us")
}
