package com.klaudjoshkurta.wintertide.ui.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * Switches tabs. Calendar is the start destination and always stays at the bottom of the stack,
 * so pressing Back from another tab returns to it.
 */
fun NavBackStack<NavKey>.navigateToTopLevel(route: Route) {
    while (size > 1) removeAt(lastIndex)
    if (firstOrNull() != Route.Calendar) {
        clear()
        add(Route.Calendar)
    }
    if (route != Route.Calendar) add(route)
}

/** Pops [route] only if it is on top, so a duplicate dismiss cannot pop the screen beneath it. */
fun NavBackStack<NavKey>.pop(route: Route) {
    if (lastOrNull() == route) removeAt(lastIndex)
}

/** The tab whose content is currently showing beneath any sheet or dialog. */
val NavBackStack<NavKey>.currentTopLevelDestination: TopLevelDestination
    get() {
        val topLevelRoute = lastOrNull { key -> TopLevelDestination.entries.any { it.route == key } }
        return TopLevelDestination.entries.firstOrNull { it.route == topLevelRoute } ?: TopLevelDestination.CALENDAR
    }
