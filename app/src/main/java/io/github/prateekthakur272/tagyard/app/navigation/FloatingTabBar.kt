package io.github.prateekthakur272.tagyard.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons

/** A One UI style tab bar: a floating capsule with a pill behind the selected tab. */
@Composable
fun FloatingTabBar(
    selected: Tab,
    updateCount: Int,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        // Slightly see-through, so content is visible passing underneath.
        color = colors.surfaceContainerLowest.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 8.dp,
    ) {
        Row(
            Modifier.padding(6.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Tab.entries.forEach { tab ->
                val active = tab == selected
                val tint = if (active) colors.primary else colors.onSurfaceVariant
                Column(
                    Modifier
                        .width(96.dp)
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(if (active) colors.surfaceContainerHighest else Color.Transparent)
                        .selectable(selected = active, role = Role.Tab, onClick = { onSelect(tab) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BadgedBox(
                        badge = { if (tab == Tab.UPDATES && updateCount > 0) Badge { Text("$updateCount") } },
                    ) {
                        Icon(
                            painterResource(
                                when (tab) {
                                    Tab.APPS -> if (active) TagyardIcons.AppsFilled else TagyardIcons.Apps
                                    Tab.UPDATES -> if (active) TagyardIcons.UpdatesFilled else TagyardIcons.Updates
                                    Tab.SETTINGS -> if (active) TagyardIcons.SettingsFilled else TagyardIcons.Settings
                                },
                            ),
                            contentDescription = null,
                            tint = tint,
                        )
                    }
                    Text(
                        tab.label,
                        color = tint,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
