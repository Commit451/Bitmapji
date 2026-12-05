package com.commit451.bitmapji.sample

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.commit451.bitmapji.Bitmapji

internal enum class ShowcaseEmoji(val glyph: String, @param:StringRes val labelRes: Int) {
    HEART("❤️", R.string.emoji_heart),
    GRINNING("😀", R.string.emoji_grinning),
    JOY("😂", R.string.emoji_joy),
    SUNGLASSES("😎", R.string.emoji_sunglasses),
    HEART_EYES("😍", R.string.emoji_heart_eyes),
    STAR("⭐", R.string.emoji_star),
    FIRE("🔥", R.string.emoji_fire),
    ROCKET("🚀", R.string.emoji_rocket),
    PARTY("🎉", R.string.emoji_party),
    BALLOON("🎈", R.string.emoji_balloon),
    RAINBOW("🌈", R.string.emoji_rainbow),
    SUN("☀️", R.string.emoji_sun),
    MOON("🌙", R.string.emoji_moon),
    FLOWER("🌻", R.string.emoji_flower),
    CAT("🐱", R.string.emoji_cat),
    DOG("🐶", R.string.emoji_dog),
    PIZZA("🍕", R.string.emoji_pizza),
    DOUGHNUT("🍩", R.string.emoji_doughnut),
    SOCCER("⚽", R.string.emoji_soccer),
    MUSIC("🎵", R.string.emoji_music),
}

@Composable
internal fun rememberEmojiBitmap(emoji: ShowcaseEmoji, size: Dp = 34.dp): ImageBitmap {
    val context = LocalContext.current
    val sizePx = with(LocalDensity.current) { size.toPx() }
    // Bitmapji captures a TextView on the UI thread. A changed choice/context/density
    // gets a new bitmap, while unrelated recompositions and animation frames reuse it.
    return remember(context, sizePx, emoji.glyph) {
        Bitmapji.create(context, emoji.glyph, sizePx).asImageBitmap()
    }
}
