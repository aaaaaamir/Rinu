package ir.music.rinu.amir.feature.download.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsActionItem
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsList
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsNote
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsSwitchItem
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.download.R
import ir.music.rinu.amir.feature.download.browser.BrowserViewModel

/**
 * Brave's content filtering: the filter lists of its catalog one can choose - regional lists, cookie notices', annoyances' -
 * each on or off; those making up the Shields themselves are not among them.
 */
data object ContentFilteringScreen : Screen {
    override val titleRes: Int get() = R.string.browser_shields_content_filtering

    @Composable
    override fun Content() {
        val viewModel: BrowserViewModel = hiltViewModel()
        val shields by viewModel.shieldsPreferences.collectAsStateWithLifecycle()
        val lists by viewModel.filterLists.collectAsStateWithLifecycle()
        val isUpdating by viewModel.shields.lists.isUpdating.collectAsStateWithLifecycle()
        SettingsList {
            SettingsActionItem(
                title = stringResource(if (isUpdating) R.string.browser_shields_updating_lists else R.string.browser_shields_update_lists),
                onClick = viewModel.shields.lists::update,
                icon = RinuIcons.Refresh,
                isBusy = isUpdating,
            )
            val choosable = lists.filterNot { it.isHidden }
            if (choosable.isEmpty()) SettingsNote(stringResource(R.string.browser_shields_no_lists))
            choosable.forEach { list ->
                SettingsSwitchItem(
                    title = list.title,
                    summary = list.description.takeIf(String::isNotEmpty),
                    checked = list.isOn(shields),
                    onCheckedChange = { on ->
                        viewModel.shields.update {
                            // Kept only where it differs from the catalog's own default, which may change.
                            it.copy(
                                listsOn = if (on && !list.isDefault) it.listsOn + list.id else it.listsOn - list.id,
                                listsOff = if (!on && list.isDefault) it.listsOff + list.id else it.listsOff - list.id,
                            )
                        }
                    },
                )
            }
        }
    }
}
