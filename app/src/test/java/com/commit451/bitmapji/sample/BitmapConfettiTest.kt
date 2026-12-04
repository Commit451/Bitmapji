package com.commit451.bitmapji.sample

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BitmapConfettiTest {
    @Test
    fun generatesTenParticlesWithTheOriginalVelocityAndSpinRanges() {
        val particles = createConfettiParticles(Random(451))
        assertEquals(10, particles.size)
        particles.forEach {
            assertTrue(it.horizontalFraction >= 0f && it.horizontalFraction < 1f)
            assertTrue(it.speedDpPerSecond in 180f..220f)
            assertTrue(it.rotationDegreesPerSecond in -15f..105f)
        }
        assertEquals(particles, createConfettiParticles(Random(451)))
    }

    @Test
    fun startsAboveTheCanvasAndEndsTransparent() {
        val particle = ConfettiParticle(0.5f, 200f, 45f)
        val start = particle.frame(0f, 300f, 40, 60, 2f)
        val finish = particle.frame(1f, 300f, 40, 60, 2f)

        assertEquals(-60f, start.center.y - 60f / 2f, 0.001f)
        assertEquals(1f, start.alpha, 0.001f)
        assertTrue(finish.center.y > start.center.y)
        assertEquals(0f, finish.alpha, 0.001f)
        assertEquals(45f * 3f, finish.rotation, 0.001f)
        assertEquals(start.center.x, finish.center.x, 0.001f)
    }

    @Test
    fun movementScalesWithDensityAndFadeIsLinear() {
        val particle = ConfettiParticle(0.5f, 200f, 45f)
        val mdpi = particle.frame(0.5f, 300f, 40, 60, 1f)
        val xhdpi = particle.frame(0.5f, 600f, 80, 120, 2f)

        assertEquals(mdpi.center.x * 2f, xhdpi.center.x, 0.001f)
        assertEquals(mdpi.center.y * 2f, xhdpi.center.y, 0.001f)
        assertEquals(0.5f, mdpi.alpha, 0.001f)
        assertEquals(mdpi.rotation, xhdpi.rotation, 0.001f)
    }

    @Test
    fun clampsOutOfRangeProgressAndHandlesNarrowCanvases() {
        val particle = ConfettiParticle(0.9f, 200f, 45f)
        assertEquals(1f, particle.frame(-1f, 10f, 40, 60, 1f).alpha, 0.001f)
        assertEquals(0f, particle.frame(2f, 10f, 40, 60, 1f).alpha, 0.001f)
        assertTrue(particle.frame(0f, 10f, 40, 60, 1f).center.x.isFinite())
    }
}
