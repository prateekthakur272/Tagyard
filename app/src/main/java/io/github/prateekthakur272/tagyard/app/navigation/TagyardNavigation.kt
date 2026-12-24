package io.github.prateekthakur272.tagyard.app.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.prateekthakur272.tagyard.R
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.ui.CatalogUiState
import io.github.prateekthakur272.tagyard.ui.CatalogViewModel
import io.github.prateekthakur272.tagyard.ui.catalog.CatalogScreen
import io.github.prateekthakur272.tagyard.ui.catalog.SearchScreen
import io.github.prateekthakur272.tagyard.ui.components.LocalBottomBarInset
import io.github.prateekthakur272.tagyard.ui.components.LocalHeaderScroll
import io.github.prateekthakur272.tagyard.ui.components.LocalMessages
import io.github.prateekthakur272.tagyard.ui.components.Message
import io.github.prateekthakur272.tagyard.ui.components.Messages
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcon
import io.github.prateekthakur272.tagyard.ui.components.TagyardIcons
import io.github.prateekthakur272.tagyard.ui.components.rememberInstallController
import io.github.prateekthakur272.tagyard.ui.detail.AboutScreen
import io.github.prateekthakur272.tagyard.ui.detail.DetailScreen
import io.github.prateekthakur272.tagyard.ui.detail.VersionsScreen
import io.github.prateekthakur272.tagyard.ui.settings.LicensesScreen
import io.github.prateekthakur272.tagyard.ui.settings.SettingsScreen
import io.github.prateekthakur272.tagyard.ui.updates.UpdatesScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagyardApp(
    viewModel: CatalogViewModel,
    openUpdates: Boolean,
    onUpdatesOpened: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val installStates by viewModel.installStates.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val messages = remember { Messages(snackbar, snackbarScope) }
    val controller = rememberInstallController(viewModel, messages)

    // With nothing cached, the screen itself shows the error instead.
    LaunchedEffect(state.error) {
        val error = state.error
        if (error != null && state.all.isNotEmpty()) {
            messages.show("Showing saved data. $error", "Retry", viewModel::refresh)
        }
    }
    val navigation = rememberNavController()
    val entry by navigation.currentBackStackEntryAsState()
    val destination = entry?.destination
    val tab = if (destination == null) Tab.APPS
    else Tab.entries.firstOrNull { destination.hasRoute(it.route::class) }
    val openApp = { id: String -> navigation.navigate(AppDetailRoute(id)) { launchSingleTop = true } }

    // One header state per tab, so it matches that tab's restored scroll position.
    val headers = Tab.entries.associateWith { key(it) { rememberTopAppBarState() } }
    val appsHeader = headers.getValue(Tab.APPS)
    val searchInHeader by remember(appsHeader) { derivedStateOf { appsHeader.collapsedFraction > 0.5f } }
    val openSearch: () -> Unit = { navigation.navigate(SearchRoute) { launchSingleTop = true } }

    // Ask to notify only once there is something to watch for updates.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val hasInstalled = state.all.any {
        it.status is AppStatus.Installed || it.status is AppStatus.UpdateAvailable
    }
    LaunchedEffect(hasInstalled) {
        if (hasInstalled && viewModel.notificationsEnabled) viewModel.platform.missingNotificationPermission()?.let(permission::launch)
    }

    LaunchedEffect(openUpdates) {
        if (openUpdates) {
            navigation.navigate(UpdatesRoute) {
                popUpTo(navigation.graph.startDestinationId)
                launchSingleTop = true
            }
            onUpdatesOpened()
        }
    }

    val tabScreen: @Composable (Tab, @Composable () -> Unit) -> Unit = { item, content ->
        Page {
            CollapsingHeader(
                title = if (item == Tab.APPS) "Tagyard" else item.label,
                subtitle = subtitle(item, state),
                state = headers.getValue(item),
                logo = R.drawable.ic_notification.takeIf { item == Tab.APPS },
            ) {
                AnimatedVisibility(
                    visible = item == Tab.APPS && searchInHeader,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                ) {
                    IconButton(onClick = openSearch) { TagyardIcon(TagyardIcons.Search, "Search apps") }
                }
            }
            val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(headers.getValue(item))
            CompositionLocalProvider(
                LocalBottomBarInset provides 96.dp,
                LocalHeaderScroll provides scroll.nestedScrollConnection,
                content = content,
            )
        }
    }
    val pushedScreen: @Composable (String, @Composable () -> Unit) -> Unit = { title, content ->
        Page {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navigation.popBackStack() }) { TagyardIcon(TagyardIcons.Back, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
            content()
        }
    }

    Scaffold(
        snackbarHost = {
            // Kept clear of the floating tab bar.
            SnackbarHost(snackbar, Modifier.padding(bottom = if (tab != null) 84.dp else 0.dp))
        },
        // Each screen draws its own header, so it travels with the screen during a back gesture.
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
        ),
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            CompositionLocalProvider(LocalMessages provides messages) {
                NavHost(
                    navigation,
                    startDestination = Tab.APPS.route,
                    // Screens slide as solid sheets; tabs just fade into each other.
                    enterTransition = { if (betweenTabs()) fadeIn(tween(200)) else slideInHorizontally { it } },
                    exitTransition = { if (betweenTabs()) fadeOut(tween(200)) else slideOutHorizontally { -it / 4 } },
                    popEnterTransition = { slideInHorizontally { -it / 4 } },
                    popExitTransition = { slideOutHorizontally { it } },
                    predictivePopEnterTransition = { _ -> slideInHorizontally { -it / 4 } },
                    predictivePopExitTransition = { _ -> slideOutHorizontally { it } },
                ) {
                    composable<AppsRoute> {
                        tabScreen(Tab.APPS) {
                            CatalogScreen(state, installStates, viewModel, controller, openApp, openSearch) {
                                appsHeader.collapsedFraction
                            }
                        }
                    }
                    composable<SearchRoute> {
                        Page {
                            SearchScreen(
                                state,
                                installStates,
                                viewModel,
                                controller,
                                openApp,
                                onBack = { navigation.popBackStack() },
                            )
                        }
                    }
                    composable<UpdatesRoute> {
                        tabScreen(Tab.UPDATES) {
                            UpdatesScreen(state, installStates, controller, viewModel::refresh, openApp)
                        }
                    }
                    composable<SettingsRoute> {
                        tabScreen(Tab.SETTINGS) {
                            SettingsScreen(
                                state.developer,
                                onLicenses = { navigation.navigate(LicensesRoute) { launchSingleTop = true } },
                            )
                        }
                    }
                    composable<LicensesRoute> { pushedScreen("Open source licenses") { LicensesScreen() } }
                    composable<AppDetailRoute> { backStack ->
                        val id = backStack.toRoute<AppDetailRoute>().id
                        // The app page draws its own bar, tinted to match the app.
                        Page {
                            WithListing(state, id) { listing ->
                                DetailScreen(
                                    listing,
                                    installStates[id],
                                    controller,
                                    onBack = { navigation.popBackStack() },
                                    onAbout = { navigation.navigate(AppAboutRoute(id)) { launchSingleTop = true } },
                                    onVersions = { navigation.navigate(AppVersionsRoute(id)) { launchSingleTop = true } },
                                )
                            }
                        }
                    }
                    composable<AppAboutRoute> { backStack ->
                        pushedScreen("Description") {
                            WithListing(state, backStack.toRoute<AppAboutRoute>().id) { AboutScreen(it.app) }
                        }
                    }
                    composable<AppVersionsRoute> { backStack ->
                        val id = backStack.toRoute<AppVersionsRoute>().id
                        pushedScreen("Previous versions") {
                            WithListing(state, id) {
                                VersionsScreen(it, installStates[id], controller, viewModel.deviceAbis)
                            }
                        }
                    }
                }
            }
            if (tab != null) {
                FloatingTabBar(
                    selected = tab,
                    updateCount = state.updates.size,
                    onSelect = { item ->
                        navigation.navigate(item.route) {
                            popUpTo(navigation.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                )
            }
        }
    }
}

/** A screen's solid background: without it both screens show through each other while moving. */
@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), content = content)
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.betweenTabs(): Boolean {
    fun NavBackStackEntry.isTab() = Tab.entries.any { destination.hasRoute(it.route::class) }
    return initialState.isTab() && targetState.isTab()
}

private fun subtitle(tab: Tab, state: CatalogUiState): String? = when (tab) {
    Tab.APPS -> when (val count = state.all.size) {
        0 -> null
        1 -> "1 app to explore"
        else -> "$count apps to explore"
    }
    Tab.UPDATES -> when (val count = state.updates.size) {
        0 -> "Everything is up to date"
        1 -> "1 update available"
        else -> "$count updates available"
    }
    Tab.SETTINGS -> "Downloads and notifications"
}

@Composable
private fun WithListing(state: CatalogUiState, id: String, content: @Composable (AppListing) -> Unit) {
    val listing = state.all.firstOrNull { it.app.id == id }
    if (listing == null) Message(if (state.loading) "Loading…" else "This app is no longer listed.")
    else content(listing)
}
