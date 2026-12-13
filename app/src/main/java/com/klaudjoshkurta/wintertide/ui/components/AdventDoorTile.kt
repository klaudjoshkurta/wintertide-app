package com.klaudjoshkurta.wintertide.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.DailySurprise
import com.klaudjoshkurta.wintertide.domain.model.DoorStyle
import com.klaudjoshkurta.wintertide.ui.theme.ArchivoBlackFamily
import com.klaudjoshkurta.wintertide.ui.theme.HollyRed
import com.klaudjoshkurta.wintertide.ui.theme.HollyRedBright
import com.klaudjoshkurta.wintertide.ui.theme.LocalNeoBrutalColors
import com.klaudjoshkurta.wintertide.ui.theme.MintFrost
import com.klaudjoshkurta.wintertide.ui.theme.PinePop
import com.klaudjoshkurta.wintertide.ui.theme.PitchInk
import com.klaudjoshkurta.wintertide.ui.theme.PureSnow
import com.klaudjoshkurta.wintertide.ui.theme.TinselYellow
import com.klaudjoshkurta.wintertide.ui.theme.neoBrutal
import kotlinx.coroutines.launch

@Composable
fun AdventDoorTile(
    surprise: DailySurprise,
    isUnlocked: Boolean,
    isOpened: Boolean,
    isFavorite: Boolean,
    isToday: Boolean,
    isUnlockingNow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brutal = LocalNeoBrutalColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val shadowDepth = 4.dp
    val pressShift by animateDpAsState(
        targetValue = if (isPressed) shadowDepth else 0.dp,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.7f),
        label = "door_press_shift",
    )

    val flipRotation by animateFloatAsState(
        targetValue = if (isUnlockingNow) 86f else 0f,
        animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing),
        label = "door_flip",
    )

    val pulseTransition = rememberInfiniteTransition(label = "today_wobble")
    val todayTilt by pulseTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "today_tilt",
    )

    LaunchedEffect(isUnlockingNow) {
        if (isUnlockingNow) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val tileColor = when {
        isOpened -> MaterialTheme.colorScheme.surfaceContainerLowest
        !isUnlocked -> when (surprise.doorStyle) {
            DoorStyle.PINE -> Color(0xFF4F6B5D)
            DoorStyle.CRANBERRY -> Color(0xFF8C5A62)
            DoorStyle.BRASS -> Color(0xFF9E8D63)
            DoorStyle.FROST -> Color(0xFF6B808C)
        }
        else -> when (surprise.doorStyle) {
            DoorStyle.PINE -> PinePop
            DoorStyle.CRANBERRY -> HollyRed
            DoorStyle.BRASS -> TinselYellow
            DoorStyle.FROST -> MintFrost
        }
    }

    val inkOnTile = when {
        isOpened -> MaterialTheme.colorScheme.onSurface
        !isUnlocked -> Color(0xFFE8E2D6)
        surprise.doorStyle == DoorStyle.BRASS || surprise.doorStyle == DoorStyle.FROST -> PitchInk
        else -> PureSnow
    }

    val categoryRibbonColor = surprise.category.badgeColor

    val title = stringResource(surprise.titleRes)
    val contentDesc = when {
        isOpened -> stringResource(R.string.door_cd_opened, surprise.day, title)
        isToday -> stringResource(R.string.door_cd_today, surprise.day)
        isUnlocked -> stringResource(R.string.door_cd_ready, surprise.day)
        else -> stringResource(R.string.door_cd_locked, surprise.day)
    }

    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .padding(end = shadowDepth, bottom = shadowDepth)
            .graphicsLayer {
                translationX = shakeOffset.value
                rotationZ = if (isToday && !isOpened) todayTilt else 0f
                rotationY = flipRotation
                cameraDistance = 12f * density
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .neoBrutal(
                    backgroundColor = tileColor,
                    cornerRadius = 10.dp,
                    borderWidth = if (isToday && !isOpened) 3.dp else 2.5.dp,
                    shadowOffset = shadowDepth,
                    shadowColor = if (isToday && !isOpened) HollyRedBright else brutal.shadow,
                    pressShift = pressShift,
                )
                .semantics { contentDescription = contentDesc }
                .testTag("door_tile_${surprise.day}")
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = if (inkOnTile == PitchInk) PitchInk.copy(alpha = 0.2f) else PureSnow.copy(alpha = 0.25f)),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isUnlocked) {
                            scope.launch {
                                shakeOffset.snapTo(0f)
                                for (target in listOf(-12f, 12f, -8f, 8f, 0f)) {
                                    shakeOffset.animateTo(target, tween(45))
                                }
                            }
                        }
                        onClick()
                    },
                ),
        ) {
            if (isOpened) {
                // Opened ticket style with bold color top stripe
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .background(categoryRibbonColor)
                            .border(width = 0.dp, color = Color.Transparent),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.door_day_short, surprise.day),
                                fontFamily = ArchivoBlackFamily,
                                fontSize = 10.sp,
                                color = PitchInk,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (isFavorite) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = stringResource(R.string.favorite_remove),
                                        tint = HollyRed,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = PitchInk,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                    // Thick divider under top header strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(brutal.ink),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(
                            imageVector = surprise.category.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 12.sp,
                        )
                    }
                }
            } else {
                // Bold diagonal wrapping stripes for Day 25 and playful ribbon mark for unlocked doors
                if (isUnlocked) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stripeW = if (surprise.day == 25) 14.dp.toPx() else 9.dp.toPx()
                        val stripeColor = if (inkOnTile == PitchInk) {
                            PureSnow.copy(alpha = 0.28f)
                        } else {
                            TinselYellow.copy(alpha = 0.24f)
                        }
                        if (surprise.day == 25) {
                            // Crossed gift-box ribbon on Christmas Day
                            drawRect(
                                color = stripeColor,
                                topLeft = Offset(size.width * 0.5f - stripeW / 2f, 0f),
                                size = androidx.compose.ui.geometry.Size(stripeW, size.height),
                            )
                            drawRect(
                                color = stripeColor,
                                topLeft = Offset(0f, size.height * 0.5f - stripeW / 2f),
                                size = androidx.compose.ui.geometry.Size(size.width, stripeW),
                            )
                        } else {
                            // Bold graphic corner diagonal slash
                            val path = Path().apply {
                                moveTo(0f, size.height * 0.35f)
                                lineTo(size.width * 0.35f, 0f)
                                lineTo(size.width * 0.55f, 0f)
                                lineTo(0f, size.height * 0.55f)
                                close()
                            }
                            drawPath(path, color = stripeColor)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .rotate(4f)
                                    .background(TinselYellow, RoundedCornerShape(4.dp))
                                    .border(1.5.dp, PitchInk, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.door_today_sticker),
                                    fontFamily = ArchivoBlackFamily,
                                    fontSize = 8.sp,
                                    color = PitchInk,
                                )
                            }
                        } else if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = inkOnTile,
                                modifier = Modifier.size(14.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = inkOnTile,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    Text(
                        text = surprise.day.toString(),
                        fontFamily = ArchivoBlackFamily,
                        fontSize = if (surprise.day == 25) 34.sp else 30.sp,
                        lineHeight = 32.sp,
                        color = inkOnTile,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = when {
                            surprise.day == 25 -> stringResource(R.string.door_christmas_label)
                            isUnlocked -> stringResource(R.string.door_open_label)
                            else -> stringResource(R.string.door_day_short, surprise.day)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = inkOnTile,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
