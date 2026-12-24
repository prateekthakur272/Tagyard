package io.github.prateekthakur272.tagyard.ui.components

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import java.util.Date
import java.util.Locale

@Composable
fun AppIcon(url: String?, size: Dp, modifier: Modifier = Modifier) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 4.5f))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    )
}

@Composable
fun AppRow(listing: AppListing, onClick: () -> Unit, trailing: @Composable () -> Unit) {
    TagyardCard(onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(listing.app.iconUrl, 60.dp)
            Column(
                Modifier.weight(1f).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(listing.app.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listing.app.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    summary(listing.status),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (listing.status is AppStatus.UpdateAvailable) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            trailing()
        }
    }
}

fun summary(status: AppStatus): String = when (status) {
    AppStatus.Unsupported -> "Not available for this device"
    is AppStatus.NotInstalled -> "${status.offer.release.tag} · ${formatSize(status.offer.apk.size)}"
    is AppStatus.Installed -> "Installed" + (status.installed.versionName?.let { " · $it" } ?: "")
    is AppStatus.UpdateAvailable ->
        "${status.installed.versionName ?: "Installed"} → ${status.offer.release.tag} · ${formatSize(status.offer.apk.size)}"
}

@Composable
fun Message(text: String, action: String? = null, onAction: () -> Unit = {}, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (action != null) Button(onClick = onAction) { Text(action) }
        }
    }
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1_000_000 -> String.format(Locale.getDefault(), "%.1f MB", bytes / 1_000_000.0)
    bytes > 0 -> "${maxOf(1, bytes / 1000)} kB"
    else -> ""
}

fun formatDate(context: Context, millis: Long): String =
    DateFormat.getMediumDateFormat(context).format(Date(millis))
