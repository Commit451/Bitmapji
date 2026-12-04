package com.commit451.bitmapji.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.commit451.bitmapji.Bitmapji

internal const val SAMPLE_SCREEN_TAG = "bitmapji-screen"
internal const val MAX_ACTIVE_BURSTS = 8

@Composable
internal fun BitmapjiSample() {
    val context = LocalContext.current
    val bitmapSizePx = with(LocalDensity.current) { 34.dp.toPx() }
    // Bitmapji captures an Android TextView, so create the bitmap on the UI thread,
    // once per context/density rather than on every animation frame or button tap.
    val bitmap = remember(context, bitmapSizePx) {
        Bitmapji.create(context, "❤️", bitmapSizePx).asImageBitmap()
    }
    val bursts = remember { mutableStateListOf<ConfettiBurst>() }
    var nextBurstId by remember { mutableLongStateOf(0L) }

    // Confetti is transient decoration, not saved state to replay after returning.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { bursts.clear() }

    BitmapjiScreen(
        bitmap = bitmap,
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
    bursts: List<ConfettiBurst>,
    onConfetti: () -> Unit,
    onBurstFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize().testTag(SAMPLE_SCREEN_TAG),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
    ) { contentPadding ->
        Box(Modifier.fillMaxSize().padding(contentPadding)) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.bitmap_description),
                modifier = Modifier.align(Alignment.Center),
            )
            Button(
                onClick = onConfetti,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            ) {
                Text(stringResource(R.string.confetti))
            }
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
