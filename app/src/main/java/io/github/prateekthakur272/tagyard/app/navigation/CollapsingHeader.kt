package io.github.prateekthakur272.tagyard.app.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

/** How far the content scrolls while the header goes from large to small. */
private val CollapseDistance = 64.dp

/** A single row, so the large title sits beside the actions with no empty band above it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingHeader(
    title: String,
    subtitle: String?,
    state: TopAppBarState,
    @DrawableRes logo: Int? = null,
    actions: @Composable RowScope.() -> Unit,
) {
    val limit = with(LocalDensity.current) { -CollapseDistance.toPx() }
    SideEffect { state.heightOffsetLimit = limit }
    val collapsed = state.collapsedFraction
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(TopAppBarDefaults.windowInsets)
            .height(lerp(72.dp, 56.dp, collapsed))
            .padding(start = 20.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (logo != null) {
            Surface(
                Modifier.padding(end = 12.dp).size(lerp(44.dp, 32.dp, collapsed)),
                shape = RoundedCornerShape(30),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(logo), null, Modifier.fillMaxSize(0.72f))
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = lerp(MaterialTheme.typography.headlineMedium, MaterialTheme.typography.titleLarge, collapsed),
                maxLines = 1,
            )
            // Only the large header has room for it.
            if (subtitle != null && collapsed < 0.5f) {
                Text(
                    subtitle,
                    Modifier.alpha(1 - collapsed * 2),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        actions()
    }
}
