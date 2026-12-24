package io.github.prateekthakur272.tagyard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallFailure
import io.github.prateekthakur272.tagyard.domain.model.InstallState

data class InstallActions(
    val install: () -> Unit,
    val cancel: () -> Unit,
    val confirm: () -> Unit,
    val open: (packageName: String) -> Unit,
)

/** The one-button control used in lists. */
@Composable
fun CompactAction(listing: AppListing, state: InstallState?, actions: InstallActions) {
    when (state) {
        is InstallState.Downloading -> ProgressButton(
            label = state.progress?.let { "${(it * 100).toInt()}%" } ?: "…",
            progress = state.progress,
        )
        InstallState.Queued -> ProgressButton("Waiting", null)
        InstallState.Installing -> ProgressButton("Installing", null)
        InstallState.AwaitingConfirmation -> Button(onClick = actions.confirm) { Text("Continue") }
        is InstallState.Failed -> OutlinedButton(onClick = actions.install) { Text("Retry") }
        null -> when (val status = listing.status) {
            is AppStatus.NotInstalled -> FilledTonalButton(onClick = actions.install) { Text("Install") }
            is AppStatus.UpdateAvailable -> Button(onClick = actions.install) { Text("Update") }
            is AppStatus.Installed -> OutlinedButton(onClick = { actions.open(status.installed.packageName) }) { Text("Open") }
            AppStatus.Unsupported -> Unit
        }
    }
}

/** The full-width control on the app page. */
@Composable
fun InstallPanel(
    listing: AppListing,
    state: InstallState?,
    actions: InstallActions,
    uninstall: (packageName: String) -> Unit,
    save: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (state) {
            is InstallState.Downloading -> Cancellable(
                state.progress?.let { "Downloading ${(it * 100).toInt()}%" } ?: "Downloading…",
                state.progress,
                actions.cancel,
            )
            InstallState.Queued -> Cancellable("Waiting for another install…", null, actions.cancel)
            InstallState.Installing -> ProgressButton("Installing…", null, Modifier.fillMaxWidth().height(52.dp))
            InstallState.AwaitingConfirmation -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = actions.cancel, Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = actions.confirm, Modifier.weight(1f)) { Text("Continue install") }
            }
            else -> {
                Buttons(listing.status, actions, uninstall, save)
            }
        }
    }
}

@Composable
private fun Buttons(status: AppStatus, actions: InstallActions, uninstall: (String) -> Unit, save: (() -> Unit)?) {
    val installed = when (status) {
        is AppStatus.Installed -> status.installed
        is AppStatus.UpdateAvailable -> status.installed
        else -> null
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (installed != null) {
            OutlinedButton(onClick = { uninstall(installed.packageName) }, Modifier.weight(1f).height(52.dp)) { Text("Uninstall") }
        }
        when (status) {
            is AppStatus.NotInstalled -> SplitButton("Install", actions.install, save, Modifier.weight(1f))
            is AppStatus.UpdateAvailable -> SplitButton("Update", actions.install, save, Modifier.weight(1f))
            is AppStatus.Installed ->
                SplitButton("Open", { actions.open(status.installed.packageName) }, save, Modifier.weight(1f))
            AppStatus.Unsupported -> Text("No APK in this app's releases runs on this device.")
        }
    }
}

private val SaveWidth = 60.dp
private val SegmentGap = 2.dp

/** The main action, with "save the APK" as a second segment of the same pill. */
@Composable
private fun SplitButton(label: String, onClick: () -> Unit, save: (() -> Unit)?, modifier: Modifier) {
    if (save == null) {
        Button(onClick, modifier.height(52.dp)) { Text(label) }
        return
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(SegmentGap)) {
        Button(
            onClick,
            Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp, topEnd = 4.dp, bottomEnd = 4.dp),
            // Balances the save segment, so the label sits in the middle of the whole pill.
            contentPadding = PaddingValues(start = SaveWidth + SegmentGap),
        ) { Text(label) }
        Button(
            save,
            Modifier.width(SaveWidth).height(52.dp),
            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 26.dp, bottomEnd = 26.dp),
            contentPadding = PaddingValues(0.dp),
        ) { TagyardIcon(TagyardIcons.Download, "Save APK to files") }
    }
}

@Composable
private fun Cancellable(label: String, progress: Float?, cancel: () -> Unit) {
    ProgressButton(
        label = label,
        progress = progress,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        onClick = cancel,
        icon = TagyardIcons.Clear,
        iconDescription = "Cancel",
    )
}

internal fun describe(failure: InstallState.Failed): String {
    val text = when (failure.reason) {
        InstallFailure.DOWNLOAD -> "Download failed. Check your connection and try again."
        InstallFailure.INVALID_APK -> "The downloaded file isn't a valid APK."
        InstallFailure.WRONG_PACKAGE -> "This APK belongs to a different app, so it was not installed."
        InstallFailure.SIGNATURE_CONFLICT ->
            "The installed copy is signed with a different key. Uninstall it first (its data will be lost), then install again."
        InstallFailure.INCOMPATIBLE -> "This APK isn't compatible with your device."
        InstallFailure.STORAGE -> "Not enough storage."
        InstallFailure.OTHER -> "Install failed."
    }
    val detail = failure.detail?.takeIf { failure.reason == InstallFailure.OTHER }
    return if (detail == null) text else "$text $detail"
}
