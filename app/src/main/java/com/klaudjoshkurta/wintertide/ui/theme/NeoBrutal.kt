package com.klaudjoshkurta.wintertide.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws a crisp, zero-blur hard offset drop shadow + solid thick ink border.
 */
fun Modifier.neoBrutal(
    backgroundColor: Color,
    cornerRadius: Dp = 12.dp,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    borderColor: Color? = null,
    shadowColor: Color? = null,
    pressShift: Dp = 0.dp,
): Modifier = composed {
    val brutal = LocalNeoBrutalColors.current
    val resolvedBorder = borderColor ?: brutal.ink
    val resolvedShadow = shadowColor ?: brutal.shadow
    val shape = RoundedCornerShape(cornerRadius)

    this
        .drawBehind {
            val r = cornerRadius.toPx()
            val s = shadowOffset.toPx()
            val shift = pressShift.toPx()
            if (s > 0f && shift < s) {
                drawRoundRect(
                    color = resolvedShadow,
                    topLeft = Offset(s, s),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
        }
        .offset(x = pressShift, y = pressShift)
        .clip(shape)
        .background(backgroundColor, shape)
        .border(borderWidth, resolvedBorder, shape)
}

@Composable
fun NeoBrutalBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    cornerRadius: Dp = 12.dp,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .neoBrutal(
                backgroundColor = backgroundColor,
                cornerRadius = cornerRadius,
                borderWidth = borderWidth,
                shadowOffset = shadowOffset,
                shadowColor = shadowColor,
            ),
        content = content,
    )
}

@Composable
fun NeoBrutalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = TinselYellow,
    cornerRadius: Dp = 10.dp,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    shadowColor: Color? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(
        targetValue = if (isPressed) shadowOffset else 0.dp,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.7f),
        label = "neo_btn_press",
    )

    Box(
        modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .neoBrutal(
                    backgroundColor = backgroundColor,
                    cornerRadius = cornerRadius,
                    borderWidth = borderWidth,
                    shadowOffset = shadowOffset,
                    shadowColor = shadowColor,
                    pressShift = shift,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = PitchInk.copy(alpha = 0.18f)),
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp, vertical = 11.dp),
            content = content,
        )
    }
}

@Composable
fun CandyStripeProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 18.dp,
    stripeColorA: Color = HollyRed,
    stripeColorB: Color = PureSnow,
) {
    val brutal = LocalNeoBrutalColors.current
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(2.5.dp, brutal.ink, shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillWidth = size.width * clamped
            if (fillWidth > 0f) {
                clipRect(right = fillWidth) {
                    drawRect(
                        color = stripeColorB,
                        topLeft = Offset.Zero,
                        size = Size(fillWidth, size.height),
                    )
                    val stripeWidth = 10.dp.toPx()
                    val step = stripeWidth * 2f
                    var x = -size.height
                    while (x < fillWidth + size.height) {
                        val path = Path().apply {
                            moveTo(x, size.height)
                            lineTo(x + stripeWidth, size.height)
                            lineTo(x + stripeWidth + size.height, 0f)
                            lineTo(x + size.height, 0f)
                            close()
                        }
                        drawPath(path, color = stripeColorA)
                        x += step
                    }
                }
                drawLine(
                    color = brutal.ink,
                    start = Offset(fillWidth, 0f),
                    end = Offset(fillWidth, size.height),
                    strokeWidth = 2.5.dp.toPx(),
                )
            }
        }
    }
}

@Composable
fun PrintshopDotBackdrop(modifier: Modifier = Modifier) {
    val brutal = LocalNeoBrutalColors.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 22.dp.toPx()
        val radius = 1.6.dp.toPx()
        var y = spacing * 0.5f
        while (y < size.height) {
            var x = spacing * 0.5f
            while (x < size.width) {
                drawCircle(
                    color = brutal.dotPattern,
                    radius = radius,
                    center = Offset(x, y),
                )
                x += spacing
            }
            y += spacing
        }
    }
}
