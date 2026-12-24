package io.github.prateekthakur272.tagyard.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.Release
import io.github.prateekthakur272.tagyard.domain.model.offer
import io.github.prateekthakur272.tagyard.service.openUrl
import io.github.prateekthakur272.tagyard.service.shareText
import io.github.prateekthakur272.tagyard.ui.components.AppIcon
import io.github.prateekthakur272.tagyard.ui.components.InstallController
import io.github.prateekthakur272.tagyard.ui.components.InstallPanel
import io.github.prateekthakur272.tagyard.ui.components.LocalMessages
import io.github.prateekthakur272.tagyard.ui.components.SectionTitle
import io.github.prateekthakur272.tagyard.ui.components.StatsRow
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons
import io.github.prateekthakur272.tagyard.ui.components.formatDate
import io.github.prateekthakur272.tagyard.ui.components.formatSize
import io.github.prateekthakur272.tagyard.ui.components.rememberAccent
import io.github.prateekthakur272.tagyard.ui.components.summary

/** The overview, Play Store style: the essentials, with the long text behind its own pages. */
@Composable
fun DetailScreen(
    listing: AppListing,
    state: InstallState?,
    controller: InstallController,
    onBack: () -> Unit,
    onAbout: () -> Unit,
    onVersions: () -> Unit,
) {
    val app = listing.app
    val context = LocalContext.current
    val messages = LocalMessages.current
    var viewing by rememberSaveable { mutableStateOf<Int?>(null) }
    val side = Modifier.padding(horizontal = 16.dp)

    Column(Modifier.fillMaxSize()) {
    val tint = lerp(
        MaterialTheme.colorScheme.background,
        rememberAccent(app.iconUrl, MaterialTheme.colorScheme.primary),
        0.2f,
    )
    Bar(listing, tint, onBack)
    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header(listing, tint) }
        item {
            val latest = listing.status.offer
            TagyardCard(side) {
                StatsRow(
                    listOfNotNull(
                        latest?.let { it.release.tag to "Version" },
                        latest?.let { formatSize(it.apk.size) to "Size" },
                        app.downloads.toString() to "Downloads",
                        app.minAndroid?.let { "$it+" to "Android" },
                    ),
                )
            }
        }
        item {
            Column(side) {
                InstallPanel(
                    listing,
                    state,
                    controller.actions(listing),
                    controller.uninstall,
                    save = listing.status.offer?.let { { controller.save(listing) } },
                )
            }
        }
        if (app.screenshots.isNotEmpty()) {
            item { ScreenshotRow(app.screenshots, app.name) { viewing = it } }
        }
        item {
            SummaryCard("Description", onAbout, side) {
                Text(
                    app.tagline.ifEmpty { app.description },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (app.tags.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(app.tags) { tag ->
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                            Text(
                                tag,
                                Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        val latest = latestRelease(listing)
        if (latest != null) {
            item { WhatsNewCard(latest, side) }
        }
        val previous = app.releases.filter { it.tag != latest?.tag }
        if (previous.isNotEmpty()) {
            item {
                SummaryCard("Previous versions", onVersions, side) {
                    Text(
                        previous.take(3).joinToString(" · ") { it.tag },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("App info", side)
                TagyardCard(side) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                        listOfNotNull(
                            app.developer?.let { "Developer" to it },
                            app.category?.let { "Category" to it },
                            app.minAndroid?.let { "Requires" to "Android $it and up" },
                            "Downloads" to app.downloads.toString(),
                            app.license?.let { "License" to it },
                        ).forEachIndexed { index, (label, value) ->
                            if (index > 0) HorizontalDivider()
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(value)
                            }
                        }
                    }
                }
                // Equal tiles, so any number of links stays on one line.
                Row(side.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("Source", app.repoUrl, TagyardIcons.Source),
                        Triple("Website", app.website, TagyardIcons.Website),
                        Triple("Support", app.supportUrl, TagyardIcons.Support),
                        Triple("Privacy", app.privacyPolicy, TagyardIcons.Privacy),
                    ).forEach { (label, url, icon) ->
                        if (!url.isNullOrEmpty()) {
                            TagyardCard(Modifier.weight(1f), onClick = { messages.reportOpen(context.openUrl(url)) }) {
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    TagyardIcon(icon, null)
                                    Text(label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)) }
    }
    }

    viewing?.let { start ->
        ScreenshotViewer(app.screenshots, app.name, start) { viewing = null }
    }
}

/** Play Store style: an otherwise empty bar holding back and share. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Bar(listing: AppListing, tint: Color, onBack: () -> Unit) {
    val app = listing.app
    val context = LocalContext.current
    val messages = LocalMessages.current
    TopAppBar(
        title = {},
        navigationIcon = { IconButton(onClick = onBack) { TagyardIcon(TagyardIcons.Back, "Back") } },
        actions = {
            val link = app.website?.ifEmpty { null } ?: app.repoUrl
            if (!link.isNullOrEmpty()) {
                IconButton(onClick = { messages.reportOpen(context.shareText("${app.name}: $link")) }) {
                    TagyardIcon(TagyardIcons.Share, "Share")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = tint),
    )
}

/** Icon beside the name; scrolls with the page. */
@Composable
private fun Header(listing: AppListing, tint: Color) {
    val app = listing.app
    Row(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(tint, MaterialTheme.colorScheme.background)))
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = RoundedCornerShape(19.dp), shadowElevation = 8.dp) { AppIcon(app.iconUrl, 84.dp) }
        Column(Modifier.weight(1f).padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(app.name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            app.developer?.let {
                Text(it, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            val line = if (listing.status is AppStatus.NotInstalled) app.category else summary(listing.status)
            line?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** A tappable preview of a longer page. */
@Composable
private fun SummaryCard(title: String, onClick: () -> Unit, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    TagyardCard(modifier, onClick = onClick) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                TagyardIcon(TagyardIcons.More, null)
            }
            content()
        }
    }
}

/** The latest release only; the notes open up in place. */
@Composable
private fun WhatsNewCard(release: Release, modifier: Modifier) {
    val context = LocalContext.current
    var expanded by rememberSaveable(release.tag) { mutableStateOf(false) }
    TagyardCard(modifier, onClick = { expanded = !expanded }) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("What's new", style = MaterialTheme.typography.titleMedium)
            val facts = listOfNotNull(release.tag, release.publishedAt?.let { formatDate(context, it) })
            Text(facts.joinToString(" · "), style = MaterialTheme.typography.labelMedium)
            val notes = plainText(release.notes)
            if (notes.isNotEmpty()) {
                Text(
                    notes,
                    maxLines = if (expanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
