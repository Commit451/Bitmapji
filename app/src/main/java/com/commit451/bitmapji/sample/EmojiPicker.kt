package com.commit451.bitmapji.sample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal const val EMOJI_PICKER_TAG = "emoji-picker"
internal fun emojiOptionTag(emoji: ShowcaseEmoji): String = "emoji-option-${emoji.name}"

@Composable
internal fun EmojiControls(
    selectedEmoji: ShowcaseEmoji,
    onEmojiSelected: (ShowcaseEmoji) -> Unit,
    onConfetti: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 2.dp) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.choose_emoji),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // A wide viewport can move the saved first-visible index. Reveal
                // the selection when resizing/restoring, but never interrupt browsing.
                LaunchedEffect(maxWidth) { listState.scrollToItem(selectedEmoji.ordinal) }
                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().selectableGroup().testTag(EMOJI_PICKER_TAG),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ShowcaseEmoji.entries, key = { it.name }) { emoji ->
                        EmojiOption(
                            emoji = emoji,
                            selected = emoji == selectedEmoji,
                            onClick = { onEmojiSelected(emoji) },
                        )
                    }
                }
            }
            Button(onClick = onConfetti, modifier = Modifier.padding(top = 12.dp)) {
                Text(stringResource(R.string.confetti))
            }
        }
    }
}

@Composable
private fun EmojiOption(emoji: ShowcaseEmoji, selected: Boolean, onClick: () -> Unit) {
    val label = stringResource(emoji.labelRes)
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .size(72.dp)
            .testTag(emojiOptionTag(emoji))
            .semantics {
                role = Role.RadioButton
                contentDescription = label
            },
        shape = RoundedCornerShape(18.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                bitmap = rememberEmojiBitmap(emoji, 28.dp),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .background(colors.primary, CircleShape)
                        .padding(3.dp)
                        .size(12.dp),
                )
            }
        }
    }
}
