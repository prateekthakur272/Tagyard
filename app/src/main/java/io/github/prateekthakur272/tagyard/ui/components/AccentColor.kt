package io.github.prateekthakur272.tagyard.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cache = ConcurrentHashMap<String, Color>()

/** The icon's most vivid colour, dark enough for white text on it. [fallback] for grey icons. */
@Composable
fun rememberAccent(iconUrl: String?, fallback: Color): Color {
    val context = LocalContext.current
    val accent by produceState(cache[iconUrl.orEmpty()] ?: fallback, iconUrl) {
        if (iconUrl == null || cache.containsKey(iconUrl)) return@produceState
        val request = ImageRequest.Builder(context).data(iconUrl).size(64).allowHardware(false).build()
        val bitmap = SingletonImageLoader.get(context).execute(request).image?.toBitmap() ?: return@produceState
        val found = withContext(Dispatchers.Default) { vividColor(bitmap) } ?: fallback
        cache[iconUrl] = found
        value = found
    }
    return accent
}

private fun vividColor(bitmap: Bitmap): Color? {
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    val weight = FloatArray(24)
    val saturation = FloatArray(24)
    val value = FloatArray(24)
    val hsv = FloatArray(3)
    for (pixel in pixels) {
        if (pixel ushr 24 < 200) continue
        android.graphics.Color.colorToHSV(pixel, hsv)
        if (hsv[1] < 0.35f || hsv[2] < 0.3f) continue
        val bucket = (hsv[0] / 15f).toInt().coerceIn(0, 23)
        val w = hsv[1] * hsv[2]
        weight[bucket] += w
        saturation[bucket] += hsv[1] * w
        value[bucket] += hsv[2] * w
    }
    val best = weight.indices.maxBy { weight[it] }
    // Too few coloured pixels to call it the icon's colour.
    if (weight[best] < pixels.size * 0.01f) return null
    var brightness = (value[best] / weight[best]).coerceAtMost(0.8f)
    val hue = best * 15f + 7.5f
    val richness = (saturation[best] / weight[best]).coerceIn(0.5f, 0.85f)
    var color = Color.hsv(hue, richness, brightness)
    while (color.luminance() > 0.2f) {
        brightness -= 0.04f
        color = Color.hsv(hue, richness, brightness)
    }
    return color
}
