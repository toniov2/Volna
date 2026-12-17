package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.scale
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.ui.components.resolveDrawableRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class ArtworkPaletteColors(
    val vibrantAccent: Color,
    val surfaceTopTint: Color,
    val surfaceBottomTint: Color,
    val luminousGlow: Color
)

object ArtworkPaletteCache {
    private val cache = LruCache<String, ArtworkPaletteColors>(64)

    fun get(key: String): ArtworkPaletteColors? = cache.get(key)
    fun put(key: String, value: ArtworkPaletteColors) {
        cache.put(key, value)
    }
}

@Composable
fun rememberArtworkPalette(
    artworkResName: String?,
    artworkUrl: String?,
    enabled: Boolean,
    fallbackAccent: Color,
    fallbackTopTint: Color,
    fallbackBottomTint: Color
): ArtworkPaletteColors {
    val context = LocalContext.current
    val fallback = remember(fallbackAccent, fallbackTopTint, fallbackBottomTint) {
        ArtworkPaletteColors(
            vibrantAccent = fallbackAccent,
            surfaceTopTint = fallbackTopTint,
            surfaceBottomTint = fallbackBottomTint,
            luminousGlow = fallbackAccent.copy(alpha = 0.24f)
        )
    }
    if (!enabled) return fallback

    val cacheKey = artworkUrl ?: artworkResName ?: "default"
    val state by produceState(
        initialValue = ArtworkPaletteCache.get(cacheKey) ?: fallback,
        key1 = cacheKey,
        key2 = enabled
    ) {
        val cached = ArtworkPaletteCache.get(cacheKey)
        if (cached != null) {
            value = cached
            return@produceState
        }
        val extracted = extractArtworkPalette(
            context = context,
            artworkResName = artworkResName,
            artworkUrl = artworkUrl,
            fallback = fallback
        )
        ArtworkPaletteCache.put(cacheKey, extracted)
        value = extracted
    }
    return state
}

private suspend fun extractArtworkPalette(
    context: Context,
    artworkResName: String?,
    artworkUrl: String?,
    fallback: ArtworkPaletteColors
): ArtworkPaletteColors = withContext(Dispatchers.IO) {
    val isFromResource = artworkUrl.isNullOrBlank()
    val bitmap: Bitmap? = runCatching {
        if (!isFromResource) {
            val req = ImageRequest.Builder(context)
                .data(artworkUrl)
                .size(36)
                .allowHardware(false)
                .build()
            val result = context.imageLoader.execute(req)
            (result as? SuccessResult)?.drawable?.let { (it as? BitmapDrawable)?.bitmap }
        } else {
            val resId = resolveDrawableRes(artworkResName)
            val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        }
    }.getOrNull()

    if (bitmap == null || bitmap.width <= 0 || bitmap.height <= 0) {
        return@withContext fallback
    }

    val scaled = if (bitmap.width > 24 || bitmap.height > 24) {
        bitmap.scale(24, 24)
    } else {
        bitmap
    }

    val w = scaled.width
    val h = scaled.height
    val pixels = IntArray(w * h)
    scaled.getPixels(pixels, 0, w, 0, 0, w, h)
    if (scaled !== bitmap && !scaled.isRecycled) {
        scaled.recycle()
    }
    if (isFromResource && !bitmap.isRecycled) {
        bitmap.recycle()
    }

    val hsl = FloatArray(3)
    var bestScore = -1f
    var bestColorInt = fallback.vibrantAccent.toArgb()
    var sumR = 0L
    var sumG = 0L
    var sumB = 0L
    var totalPixels = 0

    for (i in pixels.indices) {
        val px = pixels[i]
        val alpha = (px ushr 24) and 0xFF
        if (alpha < 128) continue
        val r = (px ushr 16) and 0xFF
        val g = (px ushr 8) and 0xFF
        val b = px and 0xFF
        sumR += r
        sumG += g
        sumB += b
        totalPixels++

        ColorUtils.colorToHSL(px, hsl)
        val sat = hsl[1]
        val lum = hsl[2]
        if (lum in 0.16f..0.82f && sat > 0.15f) {
            val lumBalance = 1f - kotlin.math.abs(lum - 0.52f) * 1.4f
            val score = sat * 2.2f + lumBalance
            if (score > bestScore) {
                bestScore = score
                bestColorInt = px
            }
        }
    }

    if (totalPixels == 0) return@withContext fallback

    val avgColorInt = android.graphics.Color.rgb(
        (sumR / totalPixels).toInt(),
        (sumG / totalPixels).toInt(),
        (sumB / totalPixels).toInt()
    )
    val vibrant = Color(bestColorInt)
    val mutedTop = Color(ColorUtils.blendARGB(avgColorInt, bestColorInt, 0.42f))
    val mutedBottom = Color(ColorUtils.blendARGB(avgColorInt, fallback.surfaceBottomTint.toArgb(), 0.72f))

    ArtworkPaletteColors(
        vibrantAccent = vibrant,
        surfaceTopTint = mutedTop,
        surfaceBottomTint = mutedBottom,
        luminousGlow = vibrant.copy(alpha = 0.28f)
    )
}
