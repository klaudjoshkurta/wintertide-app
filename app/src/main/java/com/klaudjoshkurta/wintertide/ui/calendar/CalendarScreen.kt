package com.klaudjoshkurta.wintertide.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.CalendarFilter
import com.klaudjoshkurta.wintertide.ui.components.AdventDoorTile
import com.klaudjoshkurta.wintertide.ui.components.CountdownHeroCard
import com.klaudjoshkurta.wintertide.ui.components.FestiveBurstOverlay
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalBox
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay
import java.util.Calendar

@Composable
fun CalendarRoute(
    onOpenSurprise: (Int) -> Unit,
    onDoorLocked: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnOpenSurprise by rememberUpdatedState(onOpenSurprise)
    val currentOnDoorLocked by rememberUpdatedState(onDoorLocked)

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            is CalendarNavigationEvent.OpenSurprise -> currentOnOpenSurprise(event.day)
            is CalendarNavigationEvent.DoorLocked -> currentOnDoorLocked(event.day)
            null -> return@LaunchedEffect
        }
        viewModel.onNavigationHandled()
    }

    CalendarScreen(
        uiState = uiState,
        onDoorClick = viewModel::onDoorClick,
        onFilterSelected = viewModel::onFilterSelected,
        modifier = modifier,
    )
}

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    onDoorClick: (Int) -> Unit,
    onFilterSelected: (CalendarFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val brutal = LocalNeoBrutalColors.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 840.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 3
        }
        val horizontalPadding = if (maxWidth >= 600.dp) 22.dp else 14.dp

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 12.dp,
                bottom = 28.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("calendar_door_grid"),
        ) {
            // Bold Neo-Brutalist Title Header
            item(span = { GridItemSpan(columnCount) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = stringResource(R.string.app_name).uppercaseForDisplay(),
                            fontFamily = ArchivoBlackFamily,
                            fontSize = 32.sp,
                            lineHeight = 34.sp,
                            letterSpacing = (-0.5).sp,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.calendar_subtitle).uppercaseForDisplay(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .rotate(4f)
                            .neoBrutal(
                                backgroundColor = PinePop,
                                cornerRadius = 8.dp,
                                borderWidth = 2.5.dp,
                                shadowOffset = 3.dp,
                                borderColor = PitchInk,
                                shadowColor = brutal.shadow,
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.calendar_year_badge,
                                Calendar.getInstance().get(Calendar.YEAR) % 100,
                            ),
                            fontFamily = ArchivoBlackFamily,
                            fontSize = 11.sp,
                            color = TinselYellow,
                        )
                    }
                }
            }

            // Hero Countdown Poster Card
            item(span = { GridItemSpan(columnCount) }) {
                CountdownHeroCard(
                    countdown = uiState.countdown,
                    openedCount = uiState.openedCount,
                    todayDay = uiState.todayDay,
                    todayAlreadyOpened = uiState.todayAlreadyOpened,
                    previewModeEnabled = uiState.previewModeEnabled,
                    onOpenTodayClick = onDoorClick,
                )
            }

            // Optional preview mode banner
            if (uiState.previewModeEnabled) {
                item(span = { GridItemSpan(columnCount) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MintFrost, RoundedCornerShape(8.dp))
                            .border(2.5.dp, PitchInk, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = PitchInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.preview_banner).uppercaseForDisplay(),
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchInk,
                        )
                    }
                }
            }

            // Bold Neo-Brutalist Filter Stickers
            item(span = { GridItemSpan(columnCount) }) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(CalendarFilter.entries) { filter ->
                        val selected = uiState.activeFilter == filter
                        val bg = if (selected) HollyRed else MaterialTheme.colorScheme.surfaceContainerLowest
                        val fg = if (selected) PureSnow else MaterialTheme.colorScheme.onSurface
                        Box(modifier = Modifier.padding(end = 3.dp, bottom = 3.dp)) {
                            Box(
                                modifier = Modifier
                                    .neoBrutal(
                                        backgroundColor = bg,
                                        cornerRadius = 8.dp,
                                        borderWidth = 2.dp,
                                        shadowOffset = 3.dp,
                                    )
                                    .testTag("filter_chip_${filter.name.lowercase()}")
                                    .clickable { onFilterSelected(filter) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(filter.labelRes).uppercaseForDisplay(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                            }
                        }
                    }
                }
            }

            if (!uiState.isLoading && uiState.doors.isEmpty()) {
                item(span = { GridItemSpan(columnCount) }) {
                    EmptyFilterCard()
                }
            } else {
                items(
                    items = uiState.doors,
                    key = { it.surprise.day },
                ) { door ->
                    AdventDoorTile(
                        surprise = door.surprise,
                        isUnlocked = door.isUnlocked,
                        isOpened = door.isOpened,
                        isFavorite = door.isFavorite,
                        isToday = door.isToday,
                        isUnlockingNow = uiState.unlockingDay == door.surprise.day,
                        onClick = { onDoorClick(door.surprise.day) },
                    )
                }
            }
        }

        // Festive golden sparkle & confetti burst on door unlock
        FestiveBurstOverlay(burstToken = uiState.celebrationToken)
    }
}

@Composable
private fun EmptyFilterCard() {
    NeoBrutalBox(
        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        cornerRadius = 12.dp,
        borderWidth = 2.5.dp,
        shadowOffset = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.FilterList,
                contentDescription = null,
                tint = HollyRed,
                modifier = Modifier.size(38.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.calendar_empty_title).uppercaseForDisplay(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.calendar_empty_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
