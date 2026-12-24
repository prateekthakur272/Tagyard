package io.github.prateekthakur272.tagyard.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.model.Release
import io.github.prateekthakur272.tagyard.domain.model.offer
import io.github.prateekthakur272.tagyard.domain.rules.ApkSelector
import io.github.prateekthakur272.tagyard.ui.components.InstallController
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard
import io.github.prateekthakur272.tagyard.ui.components.formatDate
import io.github.prateekthakur272.tagyard.ui.components.formatSize

/** The release the app page is about: the one on offer here, else the newest. */
fun latestRelease(listing: AppListing): Release? = listing.status.offer?.release ?: listing.app.releases.firstOrNull()

@Composable
fun VersionsScreen(
    listing: AppListing,
    state: InstallState?,
    controller: InstallController,
    deviceAbis: List<String>,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val latest = latestRelease(listing)?.tag
        items(listing.app.releases.filter { it.tag != latest }, key = { it.tag }) { release ->
            ReleaseItem(
                release = release,
                listing = listing,
                offer = ApkSelector.select(release.apks, deviceAbis)?.let { Offer(release, it) },
                busy = state != null && state !is InstallState.Failed,
                onInstall = { controller.install(listing, it) },
            )
        }
    }
}

@Composable
private fun ReleaseItem(
    release: Release,
    listing: AppListing,
    offer: Offer?,
    busy: Boolean,
    onInstall: (Offer) -> Unit,
) {
    val context = LocalContext.current
    var expanded by rememberSaveable(release.tag) { mutableStateOf(false) }
    TagyardCard(Modifier.padding(horizontal = 16.dp), onClick = { expanded = !expanded }) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        release.tag + if (release.prerelease) " · pre-release" else "",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    val facts = listOfNotNull(
                        release.publishedAt?.let { formatDate(context, it) },
                        offer?.let { formatSize(it.apk.size) },
                        if (offer == null) "not for this device" else null,
                    )
                    Text(
                        facts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Android refuses downgrades, so older builds are only offered for a fresh install.
                if (offer != null && listing.status is AppStatus.NotInstalled) {
                    TextButton(onClick = { onInstall(offer) }, enabled = !busy) { Text("Install") }
                }
            }
            val notes = plainText(release.notes)
            if (notes.isNotEmpty()) {
                Text(
                    notes,
                    maxLines = if (expanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Release notes are Markdown; drop the markers and the auto-added changelog link, which read as noise. */
fun plainText(markdown: String) = markdown
    .replace("**", "")
    .replace(Regex("(?m)^Full Changelog:.*$"), "")
    .replace(Regex("(?m)^#{1,6}\\s*"), "")
    .trim()
