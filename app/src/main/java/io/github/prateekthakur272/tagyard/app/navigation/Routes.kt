package io.github.prateekthakur272.tagyard.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object AppsRoute

@Serializable
data object UpdatesRoute

@Serializable
data object SettingsRoute

@Serializable
data object SearchRoute

@Serializable
data object LicensesRoute

@Serializable
data class AppDetailRoute(val id: String)

@Serializable
data class AppAboutRoute(val id: String)

@Serializable
data class AppVersionsRoute(val id: String)

/** The bottom bar destinations. */
enum class Tab(val route: Any, val label: String) {
    APPS(AppsRoute, "Apps"),
    UPDATES(UpdatesRoute, "Updates"),
    SETTINGS(SettingsRoute, "Settings"),
}
