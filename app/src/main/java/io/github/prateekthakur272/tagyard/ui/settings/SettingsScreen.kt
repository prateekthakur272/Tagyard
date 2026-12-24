package io.github.prateekthakur272.tagyard.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.prateekthakur272.tagyard.domain.model.Developer
import io.github.prateekthakur272.tagyard.service.DEFAULT_SAVE_FOLDER
import io.github.prateekthakur272.tagyard.service.startSafely
import io.github.prateekthakur272.tagyard.ui.components.LocalBottomBarInset
import io.github.prateekthakur272.tagyard.ui.components.LocalMessages
import io.github.prateekthakur272.tagyard.ui.components.SectionTitle
import io.github.prateekthakur272.tagyard.ui.components.TagyardCard
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons
import io.github.prateekthakur272.tagyard.ui.components.collapsesHeader

@Composable
fun SettingsScreen(developer: Developer?, onLicenses: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val messages = LocalMessages.current
    val platform = viewModel.platform

    // Re-read after returning from system settings.
    var blocked by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        blocked = platform.missingNotificationPermission() != null
        onPauseOrDispose {}
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        blocked = !it
    }

    var enableCopiesAfterPick by remember { mutableStateOf(false) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        if (folder != null) {
            viewModel.setFolder(folder)
            if (enableCopiesAfterPick) viewModel.setSaveCopies(true)
        }
        enableCopiesAfterPick = false
    }

    Column(
        Modifier.fillMaxSize().collapsesHeader().verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp + LocalBottomBarInset.current),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle("Downloads")
        TagyardCard {
            SwitchItem(
                icon = TagyardIcons.Download,
                title = "Save APK copies",
                detail = "Keep a copy of every app you install or update",
                checked = settings.saveApkCopies,
                onChange = { enabled ->
                    if (enabled && settings.saveFolder == null && !viewModel.hasDefaultFolder) {
                        enableCopiesAfterPick = true
                        folderPicker.launch(null)
                    } else {
                        viewModel.setSaveCopies(enabled)
                    }
                },
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            val folder = settings.saveFolder?.let(platform::folderName)
                ?: if (viewModel.hasDefaultFolder) DEFAULT_SAVE_FOLDER else "Not chosen"
            ListItem(
                leadingContent = { TagyardIcon(TagyardIcons.Folder, null) },
                headlineContent = { Text("Save folder") },
                supportingContent = { Text(folder) },
                trailingContent = { Text("Change", color = MaterialTheme.colorScheme.primary) },
                colors = transparentItem(),
                modifier = Modifier.clickable { folderPicker.launch(null) },
            )
            if (settings.saveFolder != null && viewModel.hasDefaultFolder) {
                TextButton(onClick = { viewModel.setFolder(null) }, Modifier.padding(horizontal = 4.dp)) {
                    Text("Use $DEFAULT_SAVE_FOLDER")
                }
            }
        }
        SectionTitle("Notifications")
        TagyardCard {
            SwitchItem(
                icon = TagyardIcons.Notifications,
                title = "Update notifications",
                detail = "Check for new releases in the background",
                checked = settings.updateNotifications,
                onChange = { enabled ->
                    viewModel.setNotifications(enabled)
                    if (enabled) platform.missingNotificationPermission()?.let(permission::launch)
                },
            )
            if (settings.updateNotifications && blocked) {
                ListItem(
                    headlineContent = { Text("Notifications are blocked", color = MaterialTheme.colorScheme.error) },
                    supportingContent = { Text("Allow them in system settings") },
                    colors = transparentItem(),
                    modifier = Modifier.clickable {
                        platform.notificationSettings()?.let { messages.reportOpen(context.startSafely(it)) }
                    },
                )
            }
        }
        developer?.let { DeveloperSection(it) }
        SectionTitle("About")
        TagyardCard(onClick = onLicenses) {
            ListItem(
                leadingContent = { TagyardIcon(TagyardIcons.Licenses, null) },
                headlineContent = { Text("Open source licenses") },
                trailingContent = { TagyardIcon(TagyardIcons.More, null) },
                colors = transparentItem(),
            )
        }
    }
}

@Composable
private fun transparentItem() = ListItemDefaults.colors(containerColor = Color.Transparent)

@Composable
private fun SwitchItem(@DrawableRes icon: Int, title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(
        leadingContent = { TagyardIcon(icon, null) },
        headlineContent = { Text(title) },
        supportingContent = { Text(detail) },
        trailingContent = { Switch(checked, onCheckedChange = null) },
        colors = transparentItem(),
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
    )
}
