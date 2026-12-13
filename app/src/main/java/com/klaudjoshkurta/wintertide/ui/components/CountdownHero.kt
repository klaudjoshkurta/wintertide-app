package com.klaudjoshkurta.wintertide.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.CountdownState
import com.klaudjoshkurta.wintertide.ui.util.uppercaseForDisplay
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.CandyStripeProgressBar
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.NeoBrutalButton
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal

@Composable
fun CountdownHeroCard(
    countdown: CountdownState,
    openedCount: Int,
    todayDay: Int?,
    todayAlreadyOpened: Boolean,
    previewModeEnabled: Boolean,
    onOpenTodayClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val brutal = LocalNeoBrutalColors.current
    val progress = (openedCount / 25f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 6.dp, bottom = 6.dp)
            .testTag("countdown_hero_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoBrutal(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    cornerRadius = 16.dp,
                    borderWidth = 3.dp,
                    shadowOffset = 6.dp,
                )
                .padding(14.dp),
        ) {
            // Top poster header band
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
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
                        text = stringResource(R.string.countdown_heading).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PureSnow,
                    )
                }

                if (countdown.nextDoorDay != null && !countdown.isChristmasDay && !previewModeEnabled) {
                    val nextDoorText = if (countdown.nextDoorHours >= 48) {
                        stringResource(R.string.time_days_short, countdown.nextDoorHours / 24)
                    } else {
                        stringResource(R.string.time_hours_minutes_short, countdown.nextDoorHours, countdown.nextDoorMinutes)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TinselYellow)
                            .border(2.dp, PitchInk, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = PitchInk,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.countdown_next_door, countdown.nextDoorDay, nextDoorText),
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchInk,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hard-bordered illustration cutout poster
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(2.5.dp, brutal.ink, RoundedCornerShape(10.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_winter_hero_1797179186955),
                    contentDescription = stringResource(R.string.countdown_heading),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .scale(1.04f),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .rotate(2f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PureSnow)
                        .border(2.dp, PitchInk, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.countdown_target_date),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = 11.sp,
                        color = HollyRed,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (countdown.isChristmasDay) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoBrutal(
                            backgroundColor = TinselYellow,
                            cornerRadius = 10.dp,
                            borderWidth = 2.5.dp,
                            shadowOffset = 3.dp,
                            borderColor = PitchInk,
                            shadowColor = PitchInk,
                        )
                        .padding(14.dp),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.merry_christmas_title).uppercaseForDisplay(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PitchInk,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.merry_christmas_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PitchInk,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NeoDigitBlock(
                        value = countdown.days,
                        label = stringResource(R.string.countdown_days),
                        bgColor = HollyRed,
                        textColor = PureSnow,
                        modifier = Modifier.weight(1f),
                    )
                    NeoDigitBlock(
                        value = countdown.hours,
                        label = stringResource(R.string.countdown_hours),
                        bgColor = PinePop,
                        textColor = PureSnow,
                        modifier = Modifier.weight(1f),
                    )
                    NeoDigitBlock(
                        value = countdown.minutes,
                        label = stringResource(R.string.countdown_minutes),
                        bgColor = MintFrost,
                        textColor = PitchInk,
                        modifier = Modifier.weight(1f),
                    )
                    NeoDigitBlock(
                        value = countdown.seconds,
                        label = stringResource(R.string.countdown_seconds),
                        bgColor = TinselYellow,
                        textColor = PitchInk,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress label + Candy-striped bar + Punchy CTA button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.progress_label, openedCount).uppercaseForDisplay(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CandyStripeProgressBar(
                        progress = progress,
                        height = 18.dp,
                        stripeColorA = HollyRed,
                        stripeColorB = TinselYellow.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (todayDay != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    NeoBrutalButton(
                        onClick = { onOpenTodayClick(todayDay) },
                        backgroundColor = if (todayAlreadyOpened) MintFrost else TinselYellow,
                        cornerRadius = 10.dp,
                        borderWidth = 2.5.dp,
                        shadowOffset = 3.dp,
                        modifier = Modifier.testTag("open_today_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = PitchInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.countdown_today_day, todayDay),
                            fontFamily = ArchivoBlackFamily,
                            fontSize = 12.sp,
                            color = PitchInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NeoDigitBlock(
    value: Long,
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    val formatted = value.toString().padStart(2, '0')
    Box(
        modifier = modifier
            .padding(end = 3.dp, bottom = 3.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoBrutal(
                    backgroundColor = bgColor,
                    cornerRadius = 8.dp,
                    borderWidth = 2.5.dp,
                    shadowOffset = 3.dp,
                )
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = formatted,
                transitionSpec = {
                    (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { it / 2 } + fadeOut())
                },
                label = "countdown_digit",
            ) { target ->
                Text(
                    text = target,
                    fontFamily = ArchivoBlackFamily,
                    fontSize = 24.sp,
                    lineHeight = 26.sp,
                    color = textColor,
                )
            }
            Text(
                text = label.uppercaseForDisplay(),
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.92f),
            )
        }
    }
}
