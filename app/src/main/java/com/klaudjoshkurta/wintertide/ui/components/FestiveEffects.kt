package com.klaudjoshkurta.wintertide.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val driftAmplitude: Float,
    val driftPhase: Float,
    val alpha: Float,
    val isSquare: Boolean,
)

@Composable
fun SnowfallOverlay(
    enabled: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return

    val flakes = remember {
        val rng = Random(20261225)
        List(30) {
            Snowflake(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radiusDp = 2.2f + rng.nextFloat() * 3.0f,
                speedFactor = 0.55f + rng.nextFloat() * 0.85f,
                driftAmplitude = 10f + rng.nextFloat() * 20f,
                driftPhase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = if (isDarkTheme) 0.28f + rng.nextFloat() * 0.35f else 0.55f + rng.nextFloat() * 0.35f,
                isSquare = rng.nextInt(4) == 0,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "snowfall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snow_progress",
    )

    val flakeTint = if (isDarkTheme) Color(0xFFFAF5E8) else Color(0xFFFFFFFF)
    val outlineTint = Color(0xFF111111).copy(alpha = if (isDarkTheme) 0f else 0.22f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        flakes.forEach { flake ->
            val travel = (flake.yOffset + progress * flake.speedFactor * 2f) % 1f
            val y = travel * (h + 40f) - 20f
            val drift = sin(progress * 2f * PI.toFloat() * flake.speedFactor + flake.driftPhase) *
                flake.driftAmplitude * density
            val x = (flake.xFraction * w + drift).let { raw ->
                when {
                    raw < -12f -> raw + w + 24f
                    raw > w + 12f -> raw - w - 24f
                    else -> raw
                }
            }
            val r = flake.radiusDp * density
            if (flake.isSquare) {
                rotate(degrees = progress * 360f * flake.speedFactor, pivot = Offset(x, y)) {
                    drawRect(
                        color = flakeTint.copy(alpha = flake.alpha),
                        topLeft = Offset(x - r, y - r),
                        size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    )
                    if (!isDarkTheme) {
                        drawRect(
                            color = outlineTint,
                            topLeft = Offset(x - r, y - r),
                            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                }
            } else {
                drawCircle(
                    color = flakeTint.copy(alpha = flake.alpha),
                    radius = r,
                    center = Offset(x, y),
                )
                if (!isDarkTheme) {
                    drawCircle(
                        color = outlineTint,
                        radius = r,
                        center = Offset(x, y),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
        }
    }
}

private data class SparkleParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val color: Color,
    val spinSpeed: Float,
    val isStar: Boolean,
)

@Composable
fun FestiveBurstOverlay(
    burstToken: Int,
    modifier: Modifier = Modifier,
) {
    if (burstToken == 0) return

    val progress = remember(burstToken) { Animatable(0f) }
    val particles = remember(burstToken) {
        val rng = Random(burstToken * 997)
        val palette = listOf(
            Color(0xFFFFD43B), // Tinsel Yellow
            Color(0xFFE62B3E), // Holly Red
            Color(0xFF0E8A52), // Pine Pop
            Color(0xFF7CE7C6), // Mint Frost
            Color(0xFFFF9BB0), // Peppermint Blush
        )
        List(46) {
            SparkleParticle(
                angleRad = rng.nextFloat() * 2f * PI.toFloat(),
                speedFactor = 0.25f + rng.nextFloat() * 0.95f,
                sizeDp = 5f + rng.nextFloat() * 7f,
                color = palette[rng.nextInt(palette.size)],
                spinSpeed = (rng.nextFloat() - 0.5f) * 420f,
                isStar = rng.nextBoolean(),
            )
        }
    }

    LaunchedEffect(burstToken) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1_100, easing = LinearEasing),
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width * 0.5f, size.height * 0.44f)
        val maxRadius = minOf(size.width, size.height) * 0.58f
        val fade = (1f - t * t).coerceIn(0f, 1f)
        val eased = 1f - (1f - t) * (1f - t)

        particles.forEach { p ->
            val distance = maxRadius * p.speedFactor * eased
            val gravity = t * t * 145f * density
            val x = origin.x + cos(p.angleRad) * distance
            val y = origin.y + sin(p.angleRad) * distance + gravity
            val r = p.sizeDp * density * (1f - 0.25f * t)

            rotate(degrees = p.spinSpeed * t, pivot = Offset(x, y)) {
                if (p.isStar) {
                    val path = Path().apply {
                        moveTo(x, y - r * 1.3f)
                        lineTo(x + r * 0.38f, y - r * 0.38f)
                        lineTo(x + r * 1.3f, y)
                        lineTo(x + r * 0.38f, y + r * 0.38f)
                        lineTo(x, y + r * 1.3f)
                        lineTo(x - r * 0.38f, y + r * 0.38f)
                        lineTo(x - r * 1.3f, y)
                        lineTo(x - r * 0.38f, y - r * 0.38f)
                        close()
                    }
                    drawPath(path, color = p.color.copy(alpha = fade))
                    drawPath(path, color = Color(0xFF111111).copy(alpha = fade * 0.85f), style = Stroke(width = 1.5.dp.toPx()))
                } else {
                    drawRect(
                        color = p.color.copy(alpha = fade),
                        topLeft = Offset(x - r * 0.6f, y - r * 0.6f),
                        size = androidx.compose.ui.geometry.Size(r * 1.2f, r * 1.2f),
                    )
                    drawRect(
                        color = Color(0xFF111111).copy(alpha = fade * 0.85f),
                        topLeft = Offset(x - r * 0.6f, y - r * 0.6f),
                        size = androidx.compose.ui.geometry.Size(r * 1.2f, r * 1.2f),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
            }
        }
    }
}
