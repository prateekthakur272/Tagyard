package io.github.prateekthakur272.tagyard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import io.github.prateekthakur272.tagyard.service.notification.EXTRA_OPEN_UPDATES
import io.github.prateekthakur272.tagyard.ui.CatalogViewModel
import io.github.prateekthakur272.tagyard.app.navigation.TagyardApp
import io.github.prateekthakur272.tagyard.app.theme.TagyardTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: CatalogViewModel by viewModels()

    /** Set when the update notification was tapped. */
    private var openUpdates by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) openUpdates = intent.wantsUpdates()
        setContent {
            TagyardTheme {
                TagyardApp(viewModel, openUpdates, onUpdatesOpened = { openUpdates = false })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.wantsUpdates()) openUpdates = true
    }

    private fun Intent.wantsUpdates() = getBooleanExtra(EXTRA_OPEN_UPDATES, false)

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
