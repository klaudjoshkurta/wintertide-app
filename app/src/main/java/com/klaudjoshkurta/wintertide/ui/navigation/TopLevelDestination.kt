package com.klaudjoshkurta.wintertide.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.klaudjoshkurta.wintertide.R

/** Destinations reachable from the navigation bar or rail. */
enum class TopLevelDestination(
    val route: Route,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagSuffix: String,
) {
    CALENDAR(
        route = Route.Calendar,
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTagSuffix = "calendar",
    ),
    KEEPSAKES(
        route = Route.Keepsakes,
        labelRes = R.string.nav_keepsakes,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTagSuffix = "keepsakes",
    ),
    SETTINGS(
        route = Route.Settings,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTagSuffix = "settings",
    ),
}
