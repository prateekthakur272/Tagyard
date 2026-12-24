package io.github.prateekthakur272.tagyard.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/** Room scrolling screens leave at the end so content can clear the floating bottom bar. */
val LocalBottomBarInset = compositionLocalOf { 0.dp }
