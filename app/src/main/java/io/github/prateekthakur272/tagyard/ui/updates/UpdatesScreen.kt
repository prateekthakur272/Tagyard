package io.github.prateekthakur272.tagyard.ui.updates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.ui.CatalogUiState
import io.github.prateekthakur272.tagyard.ui.components.AppRow
import io.github.prateekthakur272.tagyard.ui.components.CompactAction
import io.github.prateekthakur272.tagyard.ui.components.InstallController
import io.github.prateekthakur272.tagyard.ui.components.LocalBottomBarInset
import io.github.prateekthakur272.tagyard.ui.components.Message
import io.github.prateekthakur272.tagyard.ui.components.SectionTitle
import io.github.prateekthakur272.tagyard.ui.components.collapsesHeader

@Composable
fun UpdatesScreen(
    state: CatalogUiState,
    installStates: Map<String, InstallState>,
    controller: InstallController,
    onRefresh: () -> Unit,
    onOpenApp: (String) -> Unit,
) {
    val updates = state.updates
    val installed = state.all.filter { it.status is AppStatus.Installed }

    @Composable
    fun row(listing: AppListing) = AppRow(listing, onClick = { onOpenApp(listing.app.id) }) {
        CompactAction(listing, installStates[listing.app.id], controller.actions(listing))
    }

    PullToRefreshBox(isRefreshing = state.loading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().collapsesHeader(),
            contentPadding = PaddingValues(
                start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp + LocalBottomBarInset.current,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (updates.isEmpty() && installed.isEmpty()) {
                item {
                    Message(
                        "Apps you install from Tagyard appear here, with their updates.",
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            }
            if (updates.isNotEmpty()) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitle("Updates available (${updates.size})")
                        Button(onClick = controller.updateAll) { Text("Update all") }
                    }
                }
                items(updates, key = { it.app.id }) { row(it) }
            }
            if (installed.isNotEmpty()) {
                item {
                    SectionTitle("Up to date")
                }
                items(installed, key = { it.app.id }) { row(it) }
            }
        }
    }
}
