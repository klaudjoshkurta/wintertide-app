package com.klaudjoshkurta.wintertide.ui.keepsakes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.Keepsake
import com.klaudjoshkurta.wintertide.ui.components.badgeColor
import com.klaudjoshkurta.wintertide.ui.components.labelRes
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalBox
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalButton
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay

@Composable
fun KeepsakesRoute(
    onOpenSurprise: (Int) -> Unit,
    onBrowseCalendar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeepsakesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    KeepsakesScreen(
        uiState = uiState,
        onTabSelected = viewModel::onTabSelected,
        onOpenSurprise = onOpenSurprise,
        onToggleFavorite = viewModel::onToggleFavorite,
        onBrowseCalendar = onBrowseCalendar,
        modifier = modifier,
    )
}

@Composable
fun KeepsakesScreen(
    uiState: KeepsakesUiState,
    onTabSelected: (KeepsakesTab) -> Unit,
    onOpenSurprise: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onBrowseCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedTab = uiState.selectedTab

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = stringResource(R.string.keepsakes_title).uppercaseForDisplay(),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.keepsakes_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KeepsakesTabButton(
                        label = stringResource(R.string.keepsakes_tab_saved, uiState.saved.size),
                        selected = selectedTab == KeepsakesTab.SAVED,
                        selectedColor = TinselYellow,
                        onClick = { onTabSelected(KeepsakesTab.SAVED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("keepsakes_tab_saved"),
                    )
                    KeepsakesTabButton(
                        label = stringResource(R.string.keepsakes_tab_opened, uiState.opened.size),
                        selected = selectedTab == KeepsakesTab.OPENED,
                        selectedColor = MintFrost,
                        onClick = { onTabSelected(KeepsakesTab.OPENED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("keepsakes_tab_opened"),
                    )
                }
            }

            val displayed = uiState.displayed
            if (displayed.isEmpty()) {
                item {
                    EmptyKeepsakesCard(
                        isSavedTab = selectedTab == KeepsakesTab.SAVED,
                        onBrowseCalendar = onBrowseCalendar,
                    )
                }
            } else {
                items(items = displayed, key = { it.surprise.day }) { keepsake ->
                    KeepsakeRowCard(
                        keepsake = keepsake,
                        onClick = { onOpenSurprise(keepsake.surprise.day) },
                        onToggleFavorite = { onToggleFavorite(keepsake.surprise.day) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun KeepsakesTabButton(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NeoBrutalButton(
        onClick = onClick,
        backgroundColor = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = label.uppercaseForDisplay(),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PitchInk else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun KeepsakeRowCard(
    keepsake: Keepsake,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val brutal = LocalNeoBrutalColors.current
    val surprise = keepsake.surprise
    val title = stringResource(surprise.titleRes)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 4.dp, bottom = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoBrutal(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    cornerRadius = 12.dp,
                    borderWidth = 2.5.dp,
                    shadowOffset = 4.dp,
                )
                .testTag("keepsake_card_${surprise.day}")
                .clickable(onClick = onClick)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(2.dp, brutal.ink, RoundedCornerShape(8.dp)),
            ) {
                Image(
                    painter = painterResource(id = surprise.artworkRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .scale(1.08f),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(surprise.category.badgeColor)
                            .border(1.5.dp, PitchInk, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.door_day_short, surprise.day),
                            fontFamily = ArchivoBlackFamily,
                            fontSize = 9.sp,
                            color = PitchInk,
                        )
                    }
                    Text(
                        text = stringResource(surprise.category.labelRes).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(surprise.quoteRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (keepsake.completedSteps == keepsake.totalSteps) PinePop else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            R.string.keepsake_steps_done,
                            keepsake.completedSteps,
                            keepsake.totalSteps,
                        ).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("keepsake_fav_${surprise.day}"),
            ) {
                Icon(
                    imageVector = if (keepsake.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(if (keepsake.isFavorite) R.string.favorite_remove else R.string.favorite_add),
                    tint = if (keepsake.isFavorite) HollyRed else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun EmptyKeepsakesCard(
    isSavedTab: Boolean,
    onBrowseCalendar: () -> Unit,
) {
    NeoBrutalBox(
        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        cornerRadius = 14.dp,
        borderWidth = 3.dp,
        shadowOffset = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .neoBrutal(
                        backgroundColor = if (isSavedTab) TinselYellow else MintFrost,
                        cornerRadius = 12.dp,
                        borderWidth = 2.5.dp,
                        shadowOffset = 3.dp,
                        borderColor = PitchInk,
                        shadowColor = PitchInk,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSavedTab) Icons.Rounded.AutoStories else Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = PitchInk,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    if (isSavedTab) R.string.keepsakes_empty_saved_title else R.string.keepsakes_empty_opened_title,
                ).uppercaseForDisplay(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (isSavedTab) R.string.keepsakes_empty_saved_body else R.string.keepsakes_empty_opened_body,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            NeoBrutalButton(
                onClick = onBrowseCalendar,
                backgroundColor = HollyRed,
                modifier = Modifier.testTag("empty_browse_calendar_button"),
            ) {
                Text(
                    text = stringResource(R.string.keepsakes_browse_calendar).uppercaseForDisplay(),
                    fontFamily = ArchivoBlackFamily,
                    fontSize = 12.sp,
                    color = PureSnow,
                )
            }
        }
    }
}
