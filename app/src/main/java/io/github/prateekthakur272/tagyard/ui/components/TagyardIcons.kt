package io.github.prateekthakur272.tagyard.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.composables.icons.lucide.R
import io.github.prateekthakur272.tagyard.R as AppR

/** The app's icons: Lucide, the same set the marketplace website uses. */
object TagyardIcons {
    val Apps = R.drawable.lucide_ic_house
    val AppsFilled = AppR.drawable.ic_tab_apps_filled
    val Updates = R.drawable.lucide_ic_circle_arrow_up
    val UpdatesFilled = AppR.drawable.ic_tab_updates_filled
    val Back = R.drawable.lucide_ic_arrow_left
    val More = R.drawable.lucide_ic_arrow_right
    val Settings = R.drawable.lucide_ic_settings
    val SettingsFilled = AppR.drawable.ic_tab_settings_filled
    val Search = R.drawable.lucide_ic_search
    val Clear = R.drawable.lucide_ic_x
    val Filter = R.drawable.lucide_ic_sliders_horizontal
    val Download = R.drawable.lucide_ic_download
    val Share = R.drawable.lucide_ic_share_2
    val Source = R.drawable.lucide_ic_code
    val Website = R.drawable.lucide_ic_globe
    val Support = R.drawable.lucide_ic_life_buoy
    val Privacy = R.drawable.lucide_ic_shield
    val Folder = R.drawable.lucide_ic_folder
    val Licenses = R.drawable.lucide_ic_scale
    val Notifications = R.drawable.lucide_ic_bell
}

@Composable
fun TagyardIcon(@DrawableRes icon: Int, description: String?) {
    Icon(painterResource(icon), contentDescription = description)
}
