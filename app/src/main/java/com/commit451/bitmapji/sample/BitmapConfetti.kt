package com.commit451.bitmapji.sample

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import kotlin.random.Random

internal const val CONFETTI_BURST_TAG = "bitmap-confetti-burst"
internal const val CONFETTI_DURATION_MILLIS = 3_000
internal const val CONFETTI_PARTICLE_COUNT = 10

internal data class ConfettiBurst(val id: Long, val particles: List<ConfettiParticle>)

internal data class ConfettiParticle(
    val horizontalFraction: Float,
    val speedDpPerSecond: Float,
    val rotationDegreesPerSecond: Float,
) {
    fun frame(
        progress: Float,
        canvasWidth: Float,
        bitmapWidth: Int,
        bitmapHeight: Int,
        density: Float,
    ): ConfettiFrame {
        val fraction = progress.coerceIn(0f, 1f)
        val seconds = fraction * CONFETTI_DURATION_MILLIS / 1_000f
        return ConfettiFrame(
            center = Offset(
                x = bitmapWidth / 2f + horizontalFraction * (canvasWidth - bitmapWidth).coerceAtLeast(0f),
                y = -bitmapHeight / 2f + speedDpPerSecond * density * seconds,
            ),
            rotation = rotationDegreesPerSecond * seconds,
            alpha = 1f - fraction,
        )
    }
}

internal data class ConfettiFrame(val center: Offset, val rotation: Float, val alpha: Float)

internal fun createConfettiParticles(random: Random = Random.Default): List<ConfettiParticle> =
    List(CONFETTI_PARTICLE_COUNT) {
        ConfettiParticle(
            horizontalFraction = random.nextFloat(),
            speedDpPerSecond = 200f + (random.nextFloat() * 2f - 1f) * 20f,
            rotationDegreesPerSecond = 45f + (random.nextFloat() * 2f - 1f) * 60f,
        )
    }

@Composable
internal fun BitmapConfetti(
    bitmap: ImageBitmap,
    burst: ConfettiBurst,
    onFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember(burst.id) { Animatable(0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(burst.id) {
        progress.animateTo(1f, tween(CONFETTI_DURATION_MILLIS, easing = LinearEasing))
        currentOnFinished(burst.id)
    }
    Canvas(modifier.clipToBounds().testTag(CONFETTI_BURST_TAG)) {
        // Read animation state in the draw phase: no per-frame recomposition or bitmaps.
        burst.particles.forEach { particle ->
            val frame = particle.frame(progress.value, size.width, bitmap.width, bitmap.height, density)
            rotate(frame.rotation, pivot = frame.center) {
                drawImage(
                    image = bitmap,
                    topLeft = frame.center - Offset(bitmap.width / 2f, bitmap.height / 2f),
                    alpha = frame.alpha,
                )
            }
        }
    }
}
