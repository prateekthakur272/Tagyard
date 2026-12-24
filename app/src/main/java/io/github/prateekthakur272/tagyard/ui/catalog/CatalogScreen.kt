package io.github.prateekthakur272.tagyard.ui.catalog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.usecase.SortOrder
import io.github.prateekthakur272.tagyard.ui.CatalogUiState
import io.github.prateekthakur272.tagyard.ui.CatalogViewModel
import io.github.prateekthakur272.tagyard.ui.components.AppRow
import io.github.prateekthakur272.tagyard.ui.components.CompactAction
import io.github.prateekthakur272.tagyard.ui.components.InstallController
import io.github.prateekthakur272.tagyard.ui.components.LocalBottomBarInset
import io.github.prateekthakur272.tagyard.ui.components.Message
import io.github.prateekthakur272.tagyard.ui.components.SectionTitle
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons
import io.github.prateekthakur272.tagyard.ui.components.collapsesHeader
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val SortOrder.label
    get() = when (this) {
        SortOrder.RECENT -> "Recent"
        SortOrder.POPULAR -> "Popular"
        SortOrder.NAME -> "A–Z"
    }

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    installStates: Map<String, InstallState>,
    viewModel: CatalogViewModel,
    controller: InstallController,
    onOpenApp: (String) -> Unit,
    onSearch: () -> Unit,
    headerCollapse: () -> Float,
) {
    val list = rememberLazyListState()
    var filtering by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        // Looks like a field, but opens the search screen.
        Surface(
            onClick = onSearch,
            modifier = Modifier.foldIntoCorner(headerCollapse).fillMaxWidth().padding(horizontal = 16.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Row(Modifier.height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                TagyardIcon(TagyardIcons.Search, null)
                Spacer(Modifier.width(16.dp))
                Text("Search apps", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SortOrder.entries.forEach {
                PillChip(it.label, selected = state.sort == it) {
                    viewModel.sortBy(it)
                    list.requestScrollToItem(0)
                }
            }
            if (state.categories.isNotEmpty()) {
                VerticalDivider(Modifier.height(24.dp))
                // Names the category while one is applied, so the sheet needn't be opened to see it.
                PillChip(state.category ?: "Filter", selected = state.category != null, TagyardIcons.Filter) {
                    filtering = true
                }
            }
        }
        if (filtering) {
            FilterSheet(
                categories = state.categories,
                selected = state.category,
                onSelect = {
                    viewModel.selectCategory(it)
                    list.requestScrollToItem(0)
                },
                onDismiss = { filtering = false },
            )
        }
        PullToRefreshBox(
            isRefreshing = state.loading && state.all.isNotEmpty(),
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                state.all.isEmpty() && state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.all.isEmpty() && state.error != null -> Message(state.error, "Try again", viewModel::refresh)
                state.all.isEmpty() -> Message("No Android apps have been released yet.", "Refresh", viewModel::refresh)
                state.visible.isEmpty() -> Message("No apps in this category.")
                else -> LazyColumn(
                    Modifier.fillMaxSize().collapsesHeader(),
                    state = list,
                    contentPadding = PaddingValues(
                        start = ListSidePadding, top = 8.dp, end = ListSidePadding, bottom = 8.dp + LocalBottomBarInset.current,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // The showcase is for browsing; filtering goes straight to results.
                    if (state.category == null) {
                        item(key = "featured") {
                            FeaturedCarousel(state.all.sortedByDescending { it.app.updatedAt }.take(4), onOpenApp)
                        }
                        item(key = "all") { SectionTitle("All apps") }
                    }
                    items(state.visible, key = { it.app.id }) { listing ->
                        AppRow(listing, onClick = { onOpenApp(listing.app.id) }) {
                            CompactAction(listing, installStates[listing.app.id], controller.actions(listing))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillChip(
    label: String,
    selected: Boolean,
    @DrawableRes icon: Int? = null,
    /** For chips on a card-coloured surface, where a fill alone wouldn't show. */
    outlined: Boolean = false,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = icon?.let { { Icon(painterResource(it), null, Modifier.size(FilterChipDefaults.IconSize)) } },
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            .takeIf { outlined && !selected },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            labelColor = if (outlined) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    // Slide the sheet away before dropping it.
    val choose = { category: String? ->
        onSelect(category)
        scope.launch { sheet.hide() }.invokeOnCompletion { onDismiss() }
        Unit
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
            Text("Filter by category", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip("All apps", selected = selected == null, outlined = true) { choose(null) }
                categories.forEach { PillChip(it, selected = selected == it, outlined = true) { choose(it) } }
            }
        }
    }
}

/** Shrinks towards the top right, where the header's search button takes over. */
private fun Modifier.foldIntoCorner(fraction: () -> Float) = this
    .layout { measurable, constraints ->
        val folded = fraction()
        val field = measurable.measure(constraints)
        val height = (field.height * (1 - folded)).roundToInt()
        layout(field.width, height) {
            field.placeWithLayer(0, 0) {
                transformOrigin = TransformOrigin(1f, 0f)
                scaleX = 1 - 0.85f * folded
                scaleY = 1 - folded
                alpha = (1 - folded * 1.5f).coerceAtLeast(0f)
            }
        }
    }
