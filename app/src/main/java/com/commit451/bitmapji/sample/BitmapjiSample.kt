package com.commit451.bitmapji.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

internal const val SAMPLE_SCREEN_TAG = "bitmapji-screen"
internal const val PREVIEW_AREA_TAG = "bitmap-preview-area"
internal const val BITMAP_PREVIEW_TAG = "bitmap-preview"
internal const val MAX_ACTIVE_BURSTS = 8

@Composable
internal fun BitmapjiSample() {
    // Save only the stable choice, never an Android bitmap in the instance state.
    var selectedName by rememberSaveable { mutableStateOf(ShowcaseEmoji.HEART.name) }
    val selectedEmoji = ShowcaseEmoji.entries.firstOrNull { it.name == selectedName } ?: ShowcaseEmoji.HEART
    val bitmap = rememberEmojiBitmap(selectedEmoji)
    val bursts = remember { mutableStateListOf<ConfettiBurst>() }
    var nextBurstId by remember { mutableLongStateOf(0L) }

    // Confetti is transient decoration, not saved state to replay after returning.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { bursts.clear() }

    BitmapjiScreen(
        bitmap = bitmap,
        selectedEmoji = selectedEmoji,
        onEmojiSelected = { emoji ->
            if (emoji != selectedEmoji) {
                // Do not turn already-falling particles into a different emoji.
                bursts.clear()
                selectedName = emoji.name
            }
        },
        bursts = bursts,
        onConfetti = {
            if (bursts.size == MAX_ACTIVE_BURSTS) bursts.removeAt(0)
            bursts.add(ConfettiBurst(nextBurstId++, createConfettiParticles()))
        },
        onBurstFinished = { id -> bursts.removeAll { it.id == id } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BitmapjiScreen(
    bitmap: ImageBitmap,
    selectedEmoji: ShowcaseEmoji,
    onEmojiSelected: (ShowcaseEmoji) -> Unit,
    bursts: List<ConfettiBurst>,
    onConfetti: () -> Unit,
    onBurstFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize().testTag(SAMPLE_SCREEN_TAG),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        bottomBar = {
            EmojiControls(
                selectedEmoji = selectedEmoji,
                onEmojiSelected = onEmojiSelected,
                onConfetti = onConfetti,
            )
        },
    ) { contentPadding ->
        Box(Modifier.fillMaxSize().padding(contentPadding).testTag(PREVIEW_AREA_TAG)) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.bitmap_description, stringResource(selectedEmoji.labelRes)),
                modifier = Modifier.align(Alignment.Center).size(80.dp).testTag(BITMAP_PREVIEW_TAG),
            )
            // Canvas layers draw the same generated bitmap and do not intercept taps.
            bursts.forEach { burst ->
                key(burst.id) {
                    BitmapConfetti(
                        bitmap = bitmap,
                        burst = burst,
                        onFinished = onBurstFinished,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BitmapjiPreview() {
    BitmapjiTheme { BitmapjiSample() }
}
