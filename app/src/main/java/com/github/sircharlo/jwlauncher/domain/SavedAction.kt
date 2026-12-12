package com.github.sircharlo.jwlauncher.domain

@JvmInline
value class SavedActionId(val value: String)

enum class SavedActionType {
    ZOOM,
    JW_BROADCASTING,
    JW_STREAM
}

data class SavedAction(
    val id: SavedActionId,
    val label: String,
    val type: SavedActionType,
    val destination: String,
    val displayOrder: Int,
    val enabled: Boolean
)
