package io.github.prateekthakur272.tagyard.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard

@Composable
fun AboutScreen(app: App) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TagyardCard {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (app.tagline.isNotEmpty()) Text(app.tagline, style = MaterialTheme.typography.titleMedium)
                if (app.description != app.tagline) {
                    Text(app.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
