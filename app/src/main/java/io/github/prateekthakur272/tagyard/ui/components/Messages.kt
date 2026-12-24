package io.github.prateekthakur272.tagyard.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** The app's one place for passing messages, shown as snackbars. */
class Messages(val host: SnackbarHostState, private val scope: CoroutineScope) {
    /** [onAction] runs if the user taps [action]. Messages queue up and show one at a time. */
    fun show(text: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            val result = host.showSnackbar(
                text,
                actionLabel = action,
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }

    /** For the result of opening a link, another app or a system screen. */
    fun reportOpen(opened: Boolean) {
        if (!opened) show("Couldn't open that")
    }
}

val LocalMessages = staticCompositionLocalOf<Messages> { error("No Messages provided") }
