package ir.music.rinu.amir.feature.download.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsList
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsNavigationItem
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.download.R
import ir.music.rinu.amir.feature.download.tools.CommandsScreen
import ir.music.rinu.amir.feature.download.tools.TerminalScreen
import ir.music.rinu.amir.feature.download.tools.WatchesScreen

/**
 * Downloading from links, as Seal lays its settings out: a page for each part of it - the downloader and how downloads run,
 * where they are saved, how they reach their sites, their subtitles - then the downloader's tools. The
 * downloads themselves are on their own screen.
 */
data object DownloadsSettingsScreen : Screen {
    override val titleRes: Int get() = R.string.downloads_settings_screen_title

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        SettingsList {
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_general_title),
                summary = stringResource(R.string.downloads_settings_general_summary),
                icon = RinuIcons.SettingsApplications,
                onClick = { navigator.go(GeneralDownloadSettingsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_directory_title),
                summary = stringResource(R.string.downloads_settings_directory_summary),
                icon = RinuIcons.Folder,
                onClick = { navigator.go(DownloadDirectorySettingsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_network_title),
                summary = stringResource(R.string.downloads_settings_network_summary),
                icon = RinuIcons.SignalWifi,
                onClick = { navigator.go(NetworkSettingsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_browser_title),
                summary = stringResource(R.string.downloads_settings_browser_summary),
                icon = RinuIcons.Language,
                onClick = { navigator.go(BrowserSettingsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_subtitles_title),
                summary = stringResource(R.string.downloads_settings_subtitles_summary),
                icon = RinuIcons.Subtitles,
                onClick = { navigator.go(SubtitleSettingsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_commands_title),
                summary = stringResource(R.string.downloads_settings_commands_summary),
                icon = RinuIcons.Terminal,
                onClick = { navigator.go(CommandsScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_watches_title),
                summary = stringResource(R.string.downloads_settings_watches_summary),
                icon = RinuIcons.Subscriptions,
                onClick = { navigator.go(WatchesScreen) },
            )
            SettingsNavigationItem(
                title = stringResource(R.string.downloads_settings_terminal_title),
                summary = stringResource(R.string.downloads_settings_terminal_summary),
                icon = RinuIcons.Code,
                onClick = { navigator.go(TerminalScreen) },
            )
        }
    }
}
