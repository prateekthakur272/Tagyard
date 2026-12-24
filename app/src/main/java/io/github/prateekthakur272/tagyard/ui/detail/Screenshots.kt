package io.github.prateekthakur272.tagyard.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons

private val TallHeight = 360.dp
private val WideWidth = 320.dp
private const val MaxZoom = 4f

/** Thumbnails that show each screenshot whole, at its own shape. */
@Composable
fun ScreenshotRow(urls: List<String>, appName: String, onOpen: (Int) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(urls) { index, url ->
            // A phone's shape until the image says otherwise.
            var ratio by remember(url) { mutableFloatStateOf(9f / 16f) }
            val wide = ratio > 1f
            Surface(
                onClick = { onOpen(index) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = "Screenshot ${index + 1} of $appName",
                    modifier = Modifier.size(
                        width = if (wide) WideWidth else TallHeight * ratio,
                        height = if (wide) WideWidth / ratio else TallHeight,
                    ),
                    onSuccess = {
                        val size = it.painter.intrinsicSize
                        if (size.width > 0 && size.height > 0) ratio = size.width / size.height
                    },
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

/** Full screen on black: swipe between shots, pinch or double tap to zoom. */
@Composable
fun ScreenshotViewer(urls: List<String>, appName: String, start: Int, onClose: () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val pager = rememberPagerState(initialPage = start) { urls.size }
        var zoomed by remember { mutableStateOf(false) }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(pager, userScrollEnabled = !zoomed) { page ->
                ZoomableImage(
                    urls[page],
                    "Screenshot ${page + 1} of $appName",
                    current = page == pager.currentPage,
                    onZoomed = { zoomed = it },
                )
            }
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
                IconButton(
                    onClick = onClose,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.6f),
                        contentColor = Color.White,
                    ),
                ) { TagyardIcon(TagyardIcons.Clear, "Close") }
                if (urls.size > 1) {
                    Text(
                        "${pager.currentPage + 1} / ${urls.size}",
                        Modifier
                            .align(Alignment.BottomCenter)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableImage(url: String, description: String, current: Boolean, onZoomed: (Boolean) -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    fun zoomTo(next: Float, pan: Offset, width: Int, height: Int) {
        scale = next.coerceIn(1f, MaxZoom)
        // Never drag the picture further than its zoomed edge.
        val x = width * (scale - 1) / 2
        val y = height * (scale - 1) / 2
        offset = if (scale == 1f) Offset.Zero
        else Offset((offset.x + pan.x).coerceIn(-x, x), (offset.y + pan.y).coerceIn(-y, y))
        onZoomed(scale > 1f)
    }
    // Swiped away: come back to it unzoomed.
    LaunchedEffect(current) {
        if (!current) {
            scale = 1f
            offset = Offset.Zero
        }
    }
    AsyncImage(
        model = url,
        contentDescription = description,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    zoomTo(if (scale > 1f) 1f else 2.5f, Offset.Zero, size.width, size.height)
                })
            }
            .pointerInput(Unit) {
                // Only claims pinches, and drags once zoomed, leaving plain swipes to the pager.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.size > 1 || scale > 1f) {
                            val pan = event.calculatePan()
                            zoomTo(scale * event.calculateZoom(), pan, size.width, size.height)
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
        contentScale = ContentScale.Fit,
    )
}
