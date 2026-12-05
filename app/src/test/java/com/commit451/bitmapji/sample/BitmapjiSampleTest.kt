package com.commit451.bitmapji.sample

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        // Apply input recomposition even when the animation clock is paused.
        compose.mainClock.advanceTimeByFrame()
    }

    private fun selectEmoji(emoji: ShowcaseEmoji) {
        compose.onNodeWithTag(EMOJI_PICKER_TAG).performScrollToIndex(emoji.ordinal)
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag(emojiOptionTag(emoji)).assertIsDisplayed().performClick()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun description(emoji: ShowcaseEmoji): String =
        compose.activity.getString(R.string.bitmap_description, compose.activity.getString(emoji.labelRes))

    @Test
    fun showsTheActualBitmapAndConfettiAction() {
        compose.onNodeWithText("Bitmapji").assertIsDisplayed()
        compose.onNodeWithContentDescription("Heart emoji rendered as a bitmap").assertIsDisplayed()
        compose.onNodeWithText("Confetti").assertIsDisplayed().assertHasClickAction()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
    }

    @Test
    fun startsWithHeartClearlySelected() {
        compose.onNodeWithText("Choose an emoji").assertIsDisplayed()
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.HEART)).assertIsSelected()
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.GRINNING)).assertIsNotSelected()
        compose.onAllNodes(isSelected()).assertCountEquals(1)
    }

    @Test
    fun browsingTheListDoesNotChangeTheSelectionOrSnapBack() {
        compose.onNodeWithTag(EMOJI_PICKER_TAG).performScrollToIndex(ShowcaseEmoji.MUSIC.ordinal)
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.MUSIC)).assertIsDisplayed().assertIsNotSelected()
        compose.onNodeWithContentDescription(description(ShowcaseEmoji.HEART)).assertIsDisplayed()
    }

    @Test
    fun keepsTheSelectedCardVisibleWhenThePickerNarrows() {
        val pickerWidth = mutableStateOf(300.dp)
        compose.runOnUiThread {
            compose.activity.setContent {
                BitmapjiTheme {
                    EmojiControls(
                        selectedEmoji = ShowcaseEmoji.MUSIC,
                        onEmojiSelected = {},
                        onConfetti = {},
                        modifier = Modifier.width(pickerWidth.value),
                    )
                }
            }
        }
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.MUSIC)).assertIsDisplayed().assertIsSelected()
        compose.runOnIdle { pickerWidth.value = 160.dp }
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.MUSIC)).assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun everyEmojiCanBeScrolledToSelectedAndRenderedAsADifferentBitmap() {
        val renderedBitmaps = mutableSetOf<Int>()
        ShowcaseEmoji.entries.forEach { emoji ->
            selectEmoji(emoji)
            compose.onNodeWithTag(emojiOptionTag(emoji)).assertIsSelected()
            compose.onAllNodes(isSelected()).assertCountEquals(1)
            compose.onNodeWithContentDescription(description(emoji)).assertIsDisplayed()
            val image = compose.onNodeWithTag(BITMAP_PREVIEW_TAG).captureToImage()
            val pixels = IntArray(image.width * image.height)
            image.readPixels(pixels)
            assertTrue("The preview must change for ${emoji.name}", renderedBitmaps.add(pixels.contentHashCode()))
            println("Verified emoji option: ${emoji.name}")
        }
        assertEquals(20, renderedBitmaps.size)
        // Returning from the far end must not retain a recycled card's selected state.
        selectEmoji(ShowcaseEmoji.HEART)
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.HEART)).assertIsSelected()
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.GRINNING)).assertIsNotSelected()
    }

    @Test
    fun changingEmojiClearsOldConfettiAndTheNewChoiceCanCelebrate() {
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
        selectEmoji(ShowcaseEmoji.FIRE)
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
        compose.onNodeWithContentDescription(description(ShowcaseEmoji.FIRE)).assertIsDisplayed()
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
        // Tapping the already-selected card is not a deselect or an animation reset.
        selectEmoji(ShowcaseEmoji.FIRE)
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.FIRE)).assertIsSelected()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
        compose.mainClock.advanceTimeBy(CONFETTI_DURATION_MILLIS + 100L)
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(0)
    }

    @Test
    fun selectionAndScrollSurviveActivityRecreation() {
        selectEmoji(ShowcaseEmoji.MUSIC)
        compose.activityRule.scenario.recreate()
        compose.onNodeWithContentDescription(description(ShowcaseEmoji.MUSIC)).assertIsDisplayed()
        compose.onNodeWithTag(emojiOptionTag(ShowcaseEmoji.MUSIC)).assertIsDisplayed().assertIsSelected()
        compose.mainClock.autoAdvance = false
        clickConfetti()
        compose.onAllNodesWithTag(CONFETTI_BURST_TAG).assertCountEquals(1)
    }

    @Test
    fun previewIsCenteredInTheSpaceAboveThePicker() {
        val body = compose.onNodeWithTag(PREVIEW_AREA_TAG).getUnclippedBoundsInRoot()
        val preview = compose.onNodeWithTag(BITMAP_PREVIEW_TAG).getUnclippedBoundsInRoot()
        val picker = compose.onNodeWithTag(EMOJI_PICKER_TAG).getUnclippedBoundsInRoot()
        assertEquals((body.left.value + body.right.value) / 2f, (preview.left.value + preview.right.value) / 2f, 1f)
        assertEquals((body.top.value + body.bottom.value) / 2f, (preview.top.value + preview.bottom.value) / 2f, 1f)
        assertTrue(preview.bottom <= picker.top)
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
        val pixels = compose.onNodeWithTag(PREVIEW_AREA_TAG).captureToImage().toPixelMap()
        assertEquals(0xFFF7F9FC.toInt(), pixels[4, pixels.height / 2].toArgb())
    }

    @Test
    @Config(qualifiers = "night")
    fun followsTheSystemDarkThemeByDefault() {
        val pixels = compose.onNodeWithTag(PREVIEW_AREA_TAG).captureToImage().toPixelMap()
        assertEquals(0xFF142232.toInt(), pixels[4, pixels.height / 2].toArgb())
    }
}
