package io.github.prateekthakur272.tagyard.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.ui.CatalogUiState
import io.github.prateekthakur272.tagyard.ui.CatalogViewModel
import io.github.prateekthakur272.tagyard.ui.components.AppRow
import io.github.prateekthakur272.tagyard.ui.components.CompactAction
import io.github.prateekthakur272.tagyard.ui.components.InstallController
import io.github.prateekthakur272.tagyard.ui.components.Message
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: CatalogUiState,
    installStates: Map<String, InstallState>,
    viewModel: CatalogViewModel,
    controller: InstallController,
    onOpenApp: (String) -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(query) { viewModel.search(query) }

    // Raise the keyboard on arrival, but not again when coming back from an app page.
    var focused by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) {
        if (!focused) {
            focus.requestFocus()
            focused = true
        }
    }

    // The same top inset as an app bar, which also clears a desktop window's caption buttons.
    Column(Modifier.fillMaxSize().windowInsetsPadding(TopAppBarDefaults.windowInsets).imePadding()) {
        Row(
            Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { TagyardIcon(TagyardIcons.Clear, "Close search") }
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp).focusRequester(focus),
                placeholder = { Text("Search apps") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { TagyardIcon(TagyardIcons.Clear, "Clear search") }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
        }
        if (state.results.isEmpty()) {
            Message(if (state.all.isEmpty()) "No apps to search yet." else "Nothing matches your search.")
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.results, key = { it.app.id }) { listing ->
                    AppRow(listing, onClick = { onOpenApp(listing.app.id) }) {
                        CompactAction(listing, installStates[listing.app.id], controller.actions(listing))
                    }
                }
            }
        }
    }
}
