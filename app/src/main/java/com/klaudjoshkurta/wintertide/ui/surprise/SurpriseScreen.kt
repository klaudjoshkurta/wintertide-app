package com.klaudjoshkurta.wintertide.ui.surprise

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.data.content.AdventContentDataSource
import com.klaudjoshkurta.wintertide.domain.model.SurpriseDetail
import com.klaudjoshkurta.wintertide.ui.components.badgeColor
import com.klaudjoshkurta.wintertide.ui.components.icon
import com.klaudjoshkurta.wintertide.ui.components.labelRes
import com.klaudjoshkurta.wintertide.ui.theme.GoogleSansFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalBox
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalButton
import com.klaudjoshkurta.wintertide.ui.theme.PeppermintBlush
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.WintertideTheme
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay

/** Full-screen detail for an opened door: artwork, story, quote, checklist and actions. */
@Composable
fun SurpriseRoute(
    day: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SurpriseViewModel = hiltViewModel<SurpriseViewModel, SurpriseViewModel.Factory>(
        key = "surprise_$day",
        creationCallback = { factory -> factory.create(day) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)

    when (val state = uiState) {
        SurpriseUiState.Loading -> Box(modifier = modifier.fillMaxSize())
        SurpriseUiState.NotFound -> LaunchedEffect(Unit) { currentOnBack() }
        is SurpriseUiState.Success -> SurpriseScreen(
            detail = state.detail,
            onToggleFavorite = viewModel::onToggleFavorite,
            onToggleChecklistItem = viewModel::onToggleChecklistItem,
            onBack = onBack,
            modifier = modifier,
        )
    }
}

@Composable
fun SurpriseScreen(
    detail: SurpriseDetail,
    onToggleFavorite: () -> Unit,
    onToggleChecklistItem: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val brutal = LocalNeoBrutalColors.current
    val surprise = detail.surprise
    val isFavorite = detail.isFavorite
    val title = stringResource(surprise.titleRes)
    val story = stringResource(surprise.storyRes)
    val quote = stringResource(surprise.quoteRes)
    val durationLabel = surprise.durationMinutes
        ?.let { stringResource(R.string.duration_minutes, it) }
        ?: stringResource(R.string.duration_all_day)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Edge-to-edge artwork, drawn under the status bar, with the back button on top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
        ) {
            Image(
                painter = painterResource(id = surprise.artworkRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )

            // Soft scrim so the status bar icons and back button stay readable on any artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                        ),
                    ),
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 14.dp, top = 12.dp)
                    .size(48.dp)
                    .padding(end = 3.dp, bottom = 3.dp)
                    .neoBrutal(
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        cornerRadius = 10.dp,
                        borderWidth = 2.dp,
                        shadowOffset = 3.dp,
                    )
                    .clickable(role = Role.Button, onClick = onBack)
                    .testTag("surprise_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.navigate_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(TinselYellow)
                    .border(2.dp, PitchInk, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = PitchInk,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = durationLabel.uppercaseForDisplay(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PitchInk,
                )
            }
        }

        // Hard ink rule where the artwork meets the content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(brutal.ink),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 16.dp, bottom = 26.dp),
        ) {
            // Day and category stickers
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .rotate(-2f)
                        .neoBrutal(
                            backgroundColor = HollyRed,
                            cornerRadius = 6.dp,
                            borderWidth = 2.dp,
                            shadowOffset = 3.dp,
                            borderColor = PitchInk,
                            shadowColor = PitchInk,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = TinselYellow,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.december_day, surprise.day).uppercaseForDisplay(),
                        fontFamily = GoogleSansFamily,
                        fontSize = 11.sp,
                        color = PureSnow,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(surprise.category.badgeColor)
                        .border(2.dp, PitchInk, RoundedCornerShape(6.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = surprise.category.icon,
                        contentDescription = null,
                        tint = PitchInk,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(surprise.category.labelRes).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PitchInk,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title.uppercaseForDisplay(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(surprise.subtitleRes),
                style = MaterialTheme.typography.titleSmall,
                color = HollyRed,
            )

            Spacer(modifier = Modifier.height(16.dp))
    
            Text(
                text = story,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
    
            Spacer(modifier = Modifier.height(16.dp))
    
            // High-impact yellow quote sticker card
            NeoBrutalBox(
                backgroundColor = TinselYellow,
                cornerRadius = 10.dp,
                borderWidth = 2.5.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = quote,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PitchInk,
                    modifier = Modifier.padding(14.dp),
                )
            }
    
            Spacer(modifier = Modifier.height(20.dp))
    
            // Interactive Checklist
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(PinePop)
                    .border(2.dp, brutal.ink, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.checklist_heading).uppercaseForDisplay(),
                    style = MaterialTheme.typography.labelMedium,
                    color = PureSnow,
                )
            }
    
            Spacer(modifier = Modifier.height(10.dp))
    
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                surprise.checklistRes.forEachIndexed { index, stepRes ->
                    val isChecked = index in detail.checkedIndices
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 3.dp, bottom = 3.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neoBrutal(
                                    backgroundColor = if (isChecked) MintFrost else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    cornerRadius = 10.dp,
                                    borderWidth = 2.dp,
                                    shadowOffset = 3.dp,
                                )
                                .testTag("checklist_item_${surprise.day}_$index")
                                .clickable { onToggleChecklistItem(index) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isChecked) PitchInk else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(stepRes),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = if (isChecked) PitchInk else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
    
            Spacer(modifier = Modifier.height(20.dp))
    
            // Tactile Save & Share buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NeoBrutalButton(
                    onClick = onToggleFavorite,
                    backgroundColor = if (isFavorite) PeppermintBlush else MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("favorite_surprise_button"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) HollyRed else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (isFavorite) R.string.favorite_remove else R.string.favorite_add).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFavorite) PitchInk else MaterialTheme.colorScheme.onSurface,
                    )
                }
    
                NeoBrutalButton(
                    onClick = {
                        val shareText = buildString {
                            append(resources.getString(R.string.share_header, surprise.day)).append('\n')
                            append(title).append("\n\n")
                            append(story).append("\n\n")
                            append(quote)
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, resources.getString(R.string.share_subject, surprise.day, title))
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, resources.getString(R.string.share_surprise)))
                    },
                    backgroundColor = MintFrost,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_surprise_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = PitchInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.share_surprise).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PitchInk,
                    )
                }
            }
    
            Spacer(modifier = Modifier.height(10.dp))
    
            NeoBrutalButton(
                onClick = onBack,
                backgroundColor = HollyRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("close_surprise_button"),
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.done_reading).uppercaseForDisplay(),
                        fontFamily = GoogleSansFamily,
                        fontSize = 14.sp,
                        color = PureSnow,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Preview(name = "Surprise Detail", widthDp = 393, heightDp = 852)
@Composable
private fun SurpriseScreenPreview() {
    WintertideTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SurpriseScreen(
                detail = SurpriseDetail(
                    surprise = AdventContentDataSource().surprises.first(),
                    isFavorite = true,
                    checkedIndices = setOf(0),
                ),
                onToggleFavorite = {},
                onToggleChecklistItem = {},
                onBack = {},
            )
        }
    }
}
