package com.commit451.bitmapji

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.lang.reflect.Modifier

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 37])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BitmapjiTest {
    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun rendersEmojiIntoTransparentArgbBitmap() {
        val bitmap = Bitmapji.create(context, "❤️", 48f)

        assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
        assertTrue(bitmap.width > 0)
        assertTrue(bitmap.height > 0)
        assertTrue(bitmap.hasAlpha())
        val pixels = bitmap.pixels()
        assertTrue("The emoji must draw visible pixels", pixels.any { Color.alpha(it) > 0 })
        assertTrue("The background must remain transparent", pixels.any { Color.alpha(it) == 0 })
    }

    @Test
    fun rendersOrdinaryTextAsWellAsEmoji() {
        val bitmap = Bitmapji.create(context, "Bitmapji", 32f)

        assertTrue("Text must draw visible pixels", bitmap.pixels().any { Color.alpha(it) > 0 })
    }

    @Test
    fun largerTextSizeProducesLargerBitmap() {
        val small = Bitmapji.create(context, "Hello", 24f)
        val large = Bitmapji.create(context, "Hello", 48f)

        assertTrue(large.width > small.width)
        assertTrue(large.height > small.height)
    }

    @Test
    fun eachCallReturnsAnIndependentBitmap() {
        val first = Bitmapji.create(context, "🔥", 48f)
        val second = Bitmapji.create(context, "🔥", 48f)

        assertNotSame(first, second)
        first.recycle()
        assertTrue(!second.isRecycled)
        assertTrue(second.pixels().any { Color.alpha(it) > 0 })
    }

    @Test
    fun retainsJavaStaticCreateEntryPoint() {
        val method = Bitmapji::class.java.getMethod(
            "create", Context::class.java, String::class.java, Float::class.javaPrimitiveType,
        )

        assertTrue(Modifier.isStatic(method.modifiers))
        val bitmap = method.invoke(null, context, "🔥", 48f) as Bitmap
        assertTrue(bitmap.width > 0)
    }

    private fun Bitmap.pixels(): IntArray = IntArray(width * height).also {
        getPixels(it, 0, width, 0, 0, width, height)
    }
}
