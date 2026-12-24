package io.github.prateekthakur272.tagyard.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll

/** Lets the collapsing header follow whatever the current tab scrolls. */
val LocalHeaderScroll = compositionLocalOf<NestedScrollConnection?> { null }

/**
 * Goes on the scrolling list or column itself. Sitting inside pull-to-refresh means a pull first
 * brings the large header back and only then starts a refresh.
 */
@Composable
fun Modifier.collapsesHeader(): Modifier = LocalHeaderScroll.current?.let { nestedScroll(it) } ?: this
