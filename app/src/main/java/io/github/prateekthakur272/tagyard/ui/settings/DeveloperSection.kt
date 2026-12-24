package io.github.prateekthakur272.tagyard.ui.settings

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.prateekthakur272.tagyard.domain.model.Developer
import io.github.prateekthakur272.tagyard.service.openUrl
import io.github.prateekthakur272.tagyard.ui.components.LocalMessages
import io.github.prateekthakur272.tagyard.ui.components.SectionTitle
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard


@Composable
fun DeveloperSection(developer: Developer) {
    val context = LocalContext.current
    val messages = LocalMessages.current
    SectionTitle("Developer")
    TagyardCard(onClick = { messages.reportOpen(context.openUrl(developer.profileUrl)) }) {
        ListItem(
            leadingContent = {
                AsyncImage(
                    model = developer.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(CircleShape),
                )
            },
            headlineContent = { Text(developer.name ?: developer.login) },
            supportingContent = { Text("@${developer.login}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingContent = { Text("GitHub", color = MaterialTheme.colorScheme.primary) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        if (developer.links.isNotEmpty()) {
            FlowRow(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 4.dp)) {
                developer.links.forEach { link ->
                    TextButton(onClick = { messages.reportOpen(context.openUrl(link.url)) }) { Text(link.label) }
                }
            }
        }
    }
}
