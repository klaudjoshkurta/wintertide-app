package com.klaudjoshkurta.wintertide.ui.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.wintertide.ui.calendar.CalendarRoute
import com.klaudjoshkurta.wintertide.ui.components.SnowfallOverlay
import com.klaudjoshkurta.wintertide.ui.keepsakes.KeepsakesRoute
import com.klaudjoshkurta.wintertide.ui.lockeddoor.LockedDoorRoute
import com.klaudjoshkurta.wintertide.ui.settings.SettingsRoute
import com.klaudjoshkurta.wintertide.ui.surprise.SurpriseRoute
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PrintshopDotBackdrop
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay

/**
 * App shell: navigation bar (or rail on wide screens), snackbar host and the Navigation 3
 * [NavDisplay] hosting every destination in [Route].
 */
@Composable
fun AppNavigation(
    snowfallEnabled: Boolean,
    isDarkTheme: Boolean,
    pendingSurpriseDay: Int?,
    onPendingSurpriseHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(Route.Calendar)
    val snackbarHostState = remember { SnackbarHostState() }

    // Opening the app from the daily reminder jumps straight to that day's surprise.
    LaunchedEffect(pendingSurpriseDay) {
        val day = pendingSurpriseDay ?: return@LaunchedEffect
        backStack.navigateToTopLevel(Route.Calendar)
        backStack.add(Route.SurpriseDetail(day))
        onPendingSurpriseHandled()
    }

    val currentDestination = backStack.currentTopLevelDestination
    // Detail screens take the whole height on phones; the rail stays on wide screens.
    val showNavigationChrome = backStack.lastOrNull() !is Route.SurpriseDetail
    val onSelectDestination: (TopLevelDestination) -> Unit = { backStack.navigateToTopLevel(it.route) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { WintertideSnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail && showNavigationChrome) {
                    WintertideNavigationBar(currentDestination, onSelectDestination)
                }
            },
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            // The surprise detail draws its artwork under the status bar, so it skips the
            // top inset and pads its own controls instead.
            val contentPadding = if (showNavigationChrome) {
                innerPadding
            } else {
                PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                PrintshopDotBackdrop()

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        WintertideNavigationRail(currentDestination, onSelectDestination)
                    }
                    WintertideNavDisplay(
                        backStack = backStack,
                        onShowSnackbar = { message -> snackbarHostState.showSnackbar(message) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SnowfallOverlay(
            enabled = snowfallEnabled,
            isDarkTheme = isDarkTheme,
        )
    }
}

@Composable
private fun WintertideNavDisplay(
    backStack: NavBackStack<NavKey>,
    onShowSnackbar: suspend (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val openSurprise: (Int) -> Unit = { day -> backStack.add(Route.SurpriseDetail(day)) }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Scopes each destination's ViewModel to its back stack entry.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        sceneStrategies = listOf(
            DialogSceneStrategy(),
            SinglePaneSceneStrategy(),
        ),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        popTransitionSpec = { fadeIn() togetherWith fadeOut() },
        predictivePopTransitionSpec = { fadeIn() togetherWith fadeOut() },
        entryProvider = entryProvider {
            entry<Route.Calendar> {
                CalendarRoute(
                    onOpenSurprise = openSurprise,
                    onDoorLocked = { day -> backStack.add(Route.LockedDoor(day)) },
                )
            }
            entry<Route.Keepsakes> {
                KeepsakesRoute(
                    onOpenSurprise = openSurprise,
                    onBrowseCalendar = { backStack.navigateToTopLevel(Route.Calendar) },
                )
            }
            entry<Route.Settings> {
                SettingsRoute(onShowSnackbar = onShowSnackbar)
            }
            entry<Route.SurpriseDetail>(metadata = detailTransitions) { key ->
                SurpriseRoute(
                    day = key.day,
                    onBack = { backStack.pop(key) },
                )
            }
            entry<Route.LockedDoor>(metadata = DialogSceneStrategy.dialog()) { key ->
                LockedDoorRoute(
                    day = key.day,
                    onDismiss = { backStack.pop(key) },
                    onOpenSettings = { backStack.navigateToTopLevel(Route.Settings) },
                )
            }
        },
    )
}

@Composable
private fun WintertideNavigationBar(
    currentDestination: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
) {
    val brutal = LocalNeoBrutalColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(brutal.ink),
        )
        NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp,
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(destination) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PitchInk,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = TinselYellow,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    icon = { DestinationIcon(destination, selected) },
                    label = { DestinationLabel(destination) },
                    modifier = Modifier.testTag("nav_${destination.testTagSuffix}"),
                )
            }
        }
    }
}

@Composable
private fun WintertideNavigationRail(
    currentDestination: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
) {
    val brutal = LocalNeoBrutalColors.current
    Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxHeight(),
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val selected = destination == currentDestination
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelect(destination) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = PitchInk,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = TinselYellow,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    icon = { DestinationIcon(destination, selected) },
                    label = { DestinationLabel(destination) },
                    modifier = Modifier.testTag("rail_${destination.testTagSuffix}"),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .background(brutal.ink),
        )
    }
}

@Composable
private fun DestinationIcon(destination: TopLevelDestination, selected: Boolean) {
    Icon(
        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
        contentDescription = stringResource(destination.labelRes),
    )
}

@Composable
private fun DestinationLabel(destination: TopLevelDestination) {
    Text(
        text = stringResource(destination.labelRes).uppercaseForDisplay(),
        style = MaterialTheme.typography.labelSmall,
    )
}

@Composable
private fun WintertideSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = TinselYellow,
            contentColor = PitchInk,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .border(2.5.dp, PitchInk, RoundedCornerShape(10.dp)),
        )
    }
}

/** Detail screens slide in from the end edge over the tab beneath and slide back out on pop. */
private val detailTransitions = metadata {
    put(NavDisplay.TransitionKey) {
        slideInHorizontally { width -> width } togetherWith fadeOut(targetAlpha = 0.6f)
    }
    put(NavDisplay.PopTransitionKey) {
        popOutOfDetail()
    }
    put(NavDisplay.PredictivePopTransitionKey) { _: Int ->
        popOutOfDetail()
    }
}

// Keeps the outgoing detail screen drawn above the tab it reveals while it slides away.
private fun popOutOfDetail(): ContentTransform =
    (fadeIn(initialAlpha = 0.6f) togetherWith slideOutHorizontally { width -> width })
        .apply { targetContentZIndex = -1f }
