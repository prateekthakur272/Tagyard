package io.github.prateekthakur272.tagyard.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.ui.components.AppIcon
import io.github.prateekthakur272.tagyard.ui.components.rememberAccent

/** Matches the side padding of the list this sits in. */
val ListSidePadding = 16.dp
private val CardInset = 28.dp
private val CardGap = 14.dp

/** The newest releases as big cards, each in its own app's colour. */
@Composable
fun FeaturedCarousel(apps: List<AppListing>, onOpenApp: (String) -> Unit) {
    // Looping is a very long pager that starts in the middle, on the first app.
    val loops = apps.size > 1
    val pages = if (loops) Int.MAX_VALUE else apps.size
    val start = if (loops) Int.MAX_VALUE / 2 - Int.MAX_VALUE / 2 % apps.size else 0
    val pager = rememberPagerState(initialPage = start) { pages }
    Column(
        Modifier.bleed(ListSidePadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pager,
            // Centred, with the previous and next cards' edges showing equally.
            contentPadding = PaddingValues(horizontal = if (loops) CardInset else ListSidePadding),
            pageSpacing = CardGap,
        ) { page ->
            val listing = apps[page % apps.size]
            FeaturedCard(listing) { onOpenApp(listing.app.id) }
        }
        if (apps.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(apps.size) {
                    val current = it == pager.currentPage % apps.size
                    Box(
                        Modifier
                            .size(width = if (current) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (current) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                    )
                }
            }
        }
    }
}

/** Reaches [side] past each edge of the parent, cancelling a list's side padding. */
private fun Modifier.bleed(side: Dp) = layout { measurable, constraints ->
    val width = constraints.maxWidth + side.roundToPx() * 2
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-side.roundToPx(), 0) }
}

@Composable
private fun FeaturedCard(listing: AppListing, onClick: () -> Unit) {
    val app = listing.app
    val accent = rememberAccent(app.iconUrl, MaterialTheme.colorScheme.primary)
    val fill = Brush.linearGradient(listOf(accent, lerp(accent, Color.Black, 0.45f)))
    Surface(onClick, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = Color.Transparent) {
        Box(Modifier.fillMaxWidth().height(184.dp).background(fill)) {
            // A tilted screenshot peeking in from the corner; the icon stands in when there is none.
            AsyncImage(
                model = app.screenshots.firstOrNull() ?: app.iconUrl,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 14.dp, y = 26.dp)
                    .rotate(8f)
                    .size(width = 108.dp, height = 190.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.fillMaxHeight().fillMaxWidth(0.66f).padding(20.dp)) {
                Text(
                    listOfNotNull("NEW RELEASE", app.releases.firstOrNull()?.tag).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                )
                Text(
                    app.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    app.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app.iconUrl, 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Surface(shape = CircleShape, color = Color.White) {
                        Text(
                            "View",
                            Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                    }
                }
            }
        }
    }
}
