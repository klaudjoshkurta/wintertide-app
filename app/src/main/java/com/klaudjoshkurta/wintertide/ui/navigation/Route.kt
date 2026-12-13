package com.klaudjoshkurta.wintertide.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Every destination in the app. Routes are serializable so the back stack survives process death. */
@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Calendar : Route

    @Serializable
    data object Keepsakes : Route

    @Serializable
    data object Settings : Route

    /** Full-screen detail for an opened door. */
    @Serializable
    data class SurpriseDetail(val day: Int) : Route

    /** Dialog shown when a door is tapped before its date. */
    @Serializable
    data class LockedDoor(val day: Int) : Route
}
