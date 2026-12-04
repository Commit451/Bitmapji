package com.commit451.bitmapji.sample

import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BitmapjiSampleTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun clickConfetti() {
        compose.onNodeWithText("Confetti").performClick()
        // With autoAdvance disabled, apply the click's recomposition explicitly
        // before inspecting the animation, without advancing its whole lifetime.
        compose.mainClock.advanceTimeByFrame()
    }

    @Test
    fun showsTheActualBitmapAndConfettiAction() {
        compose.onNodeWithText("Bitmapji").assertIsDisplayed()
        compose.onNodeWithContentDescription("Heart emoji rendered as a bitmap").assertIsDisplayed()
        compose.onNodeWithText("Confetti").assertIsDisplayed().assertHasClickAction()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
    }

    @Test
    fun clickingConfettiCreatesAnAnimationThatCleansUp() {
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.mainClock.advanceTimeByFrame()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)

        compose.mainClock.advanceTimeBy(CONFETTI_DURATION_MILLIS + 100L)
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
        compose.onNodeWithContentDescription("Heart emoji rendered as a bitmap").assertIsDisplayed()
    }

    @Test
    fun repeatedClicksOverlapAndRapidClicksRemainBounded() {
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.mainClock.advanceTimeBy(500)
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(2)

        repeat(MAX_ACTIVE_BURSTS + 3) { clickConfetti() }
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(MAX_ACTIVE_BURSTS)
        compose.mainClock.advanceTimeBy(CONFETTI_DURATION_MILLIS + 100L)
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
    }

    @Test
    fun leavingTheActivityClearsTransientConfetti() {
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)

        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.mainClock.advanceTimeByFrame()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
    }

    @Test
    fun recreationKeepsTheSampleUsableWithoutReplayingConfetti() {
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
        compose.activityRule.scenario.recreate()
        compose.mainClock.advanceTimeByFrame()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
        compose.onNodeWithContentDescription("Heart emoji rendered as a bitmap").assertIsDisplayed()
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun followsTheSystemLightThemeByDefault() {
        val pixels = compose.onNodeWithTag(SAMPLE_SCREEN_TAG).captureToImage().toPixelMap()
        assertEquals(0xFFF7F9FC.toInt(), pixels[4, pixels.height / 2].toArgb())
    }

    @Test
    @Config(qualifiers = "night")
    fun followsTheSystemDarkThemeByDefault() {
        val pixels = compose.onNodeWithTag(SAMPLE_SCREEN_TAG).captureToImage().toPixelMap()
        assertEquals(0xFF142232.toInt(), pixels[4, pixels.height / 2].toArgb())
    }
}
