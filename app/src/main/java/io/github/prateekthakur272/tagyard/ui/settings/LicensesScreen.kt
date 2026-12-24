package io.github.prateekthakur272.tagyard.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard

private class Library(val name: String, val by: String, val license: String, val file: String)

private const val APACHE = "apache-2.0.txt"

/** What ships in the release build. Update this when a dependency is added or removed. */
private val Libraries = listOf(
    Library("AndroidX and Jetpack Compose", "The Android Open Source Project", "Apache 2.0", APACHE),
    Library("Kotlin, Coroutines and Serialization", "JetBrains", "Apache 2.0", APACHE),
    Library("Dagger and Hilt", "The Dagger Authors", "Apache 2.0", APACHE),
    Library("Retrofit", "Square", "Apache 2.0", APACHE),
    Library("OkHttp and Okio", "Square", "Apache 2.0", APACHE),
    Library("Coil", "Coil Contributors", "Apache 2.0", APACHE),
    Library("Accompanist, Guava, JSpecify, JSR 305, Inject", "Their respective authors", "Apache 2.0", APACHE),
    Library("Lucide icons", "Lucide Contributors and Cole Bemis", "ISC and MIT", "lucide.txt"),
    Library("Compose Icons", "Composable Horizons", "MIT", "compose-icons.txt"),
    Library("Plus Jakarta Sans font", "The Plus Jakarta Sans Project Authors", "OFL 1.1", "plus-jakarta-sans.txt"),
)

@Composable
fun LicensesScreen() {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(Libraries, key = { it.name }) { LibraryItem(it) }
    }
}

@Composable
private fun LibraryItem(library: Library) {
    var expanded by rememberSaveable(library.name) { mutableStateOf(false) }
    val context = LocalContext.current
    TagyardCard(onClick = { expanded = !expanded }) {
        ListItem(
            headlineContent = { Text(library.name) },
            supportingContent = { Text("${library.by} · ${library.license}") },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        if (expanded) {
            val text = remember(library.file) {
                context.assets.open("licenses/${library.file}").bufferedReader().use { reflow(it.readText()) }
            }
            Text(
                text,
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** License files are hard-wrapped for terminals; rejoin the lines so they fit a phone. */
private fun reflow(text: String) = text.trim()
    .split(Regex("\\n\\s*\\n"))
    .joinToString("\n\n") { paragraph -> paragraph.lines().joinToString(" ") { it.trim() } }
