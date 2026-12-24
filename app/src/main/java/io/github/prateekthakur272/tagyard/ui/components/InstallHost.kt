package io.github.prateekthakur272.tagyard.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.InstallFailure
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.service.startSafely
import io.github.prateekthakur272.tagyard.ui.CatalogViewModel

/**
 * Handles what only an Activity can do around an install: the "install unknown apps"
 * permission, the system confirmation screen, opening and uninstalling.
 */
class InstallController(
    val actions: (AppListing) -> InstallActions,
    val install: (AppListing, Offer) -> Unit,
    val updateAll: () -> Unit,
    val uninstall: (packageName: String) -> Unit,
    val save: (AppListing) -> Unit,
)

@Composable
fun rememberInstallController(viewModel: CatalogViewModel, messages: Messages): InstallController {
    val context = LocalContext.current
    val platform = viewModel.platform
    var askPermission by rememberSaveable { mutableStateOf(false) }
    val afterPermission = remember { mutableStateListOf<() -> Unit>() }

    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (platform.canInstallApps()) afterPermission.toList().forEach { it() }
        afterPermission.clear()
    }

    fun withPermission(action: () -> Unit) {
        if (platform.canInstallApps()) action() else {
            afterPermission.add(action)
            askPermission = true
        }
    }

    // Show each system confirmation once, and only while we're in the foreground.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val shown = remember { mutableSetOf<String>() }
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.installStates.collect { states ->
                shown.retainAll(states.filterValues { it == InstallState.AwaitingConfirmation }.keys)
                states.filterValues { it == InstallState.AwaitingConfirmation }.keys
                    .filter(shown::add)
                    .forEach { id -> platform.confirmationFor(id)?.let { messages.reportOpen(context.startSafely(it)) } }
            }
        }
    }

    // Saveable, so a failure isn't announced again after a configuration change.
    var reported by rememberSaveable { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.installStates.collect { states ->
                val failed = states.mapNotNull { (id, state) -> (state as? InstallState.Failed)?.let { id to it } }
                failed.filter { (id, _) -> id !in reported }.forEach { (id, failure) ->
                    val listing = viewModel.state.value.all.firstOrNull { it.app.id == id }
                    val text = listOfNotNull(listing?.app?.name, describe(failure)).joinToString(": ")
                    // Trying again can't fix a signing key mismatch.
                    if (listing == null || failure.reason == InstallFailure.SIGNATURE_CONFLICT) {
                        messages.show(text)
                    } else {
                        messages.show(text, "Retry") { viewModel.install(listing) }
                    }
                }
                reported = failed.map { it.first }
            }
        }
    }

    var saveAfterPick by remember { mutableStateOf<AppListing?>(null) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        if (folder != null) {
            viewModel.useSaveFolder(folder)
            saveAfterPick?.let(viewModel::save)
        }
        saveAfterPick = null
    }

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.saveResults.collect { result ->
                val text = if (result.saved) "Saved ${result.fileName}"
                else "Couldn't save ${result.fileName}. Check the folder in Settings."
                messages.show(text)
            }
        }
    }

    if (askPermission) {
        AlertDialog(
            onDismissRequest = {
                askPermission = false
                afterPermission.clear()
            },
            title = { Text("Allow installs from Tagyard") },
            text = { Text("Android asks for this once before Tagyard can install or update apps.") },
            confirmButton = {
                TextButton(onClick = {
                    askPermission = false
                    platform.installPermissionSettings()?.let(settings::launch)
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = {
                    askPermission = false
                    afterPermission.clear()
                }) { Text("Not now") }
            },
        )
    }

    return InstallController(
        actions = { listing ->
            InstallActions(
                install = { withPermission { viewModel.install(listing) } },
                cancel = { viewModel.cancel(listing.app.id) },
                confirm = {
                    platform.confirmationFor(listing.app.id)?.let { messages.reportOpen(context.startSafely(it)) }
                },
                open = { packageName ->
                    val launch = platform.launchIntent(packageName)
                    if (launch != null) messages.reportOpen(context.startSafely(launch))
                    else messages.show("This app has no screen to open")
                },
            )
        },
        install = { listing, offer -> withPermission { viewModel.install(listing, offer) } },
        updateAll = { withPermission { viewModel.updateAll() } },
        uninstall = { messages.reportOpen(context.startSafely(platform.uninstallIntent(it))) },
        save = { listing ->
            if (viewModel.canSaveWithoutPicking) viewModel.save(listing)
            else {
                saveAfterPick = listing
                folderPicker.launch(null)
            }
        },
    )
}
