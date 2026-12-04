package ir.music.rinu.amir.feature.debug

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import ir.music.rinu.amir.core.navigation.DebugTools
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.debug.database.DatabasesScreen
import ir.music.rinu.amir.feature.debug.files.FilesScreen
import ir.music.rinu.amir.feature.debug.logs.LogsScreen
import ir.music.rinu.amir.feature.debug.mediastore.MediaStoreScreen
import ir.music.rinu.amir.feature.debug.preferences.PreferencesScreen
import ir.music.rinu.amir.feature.debug.runtime.RuntimeScreen
import androidx.hilt.navigation.compose.hiltViewModel
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsActionItem
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsList
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsNavigationItem
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons

/** Every part of the debug tools: a screen added here is one the tools offer. */
private enum class DebugSection(val title: String, val summary: String, val icon: ImageVector, val screen: Screen) {
    RUNTIME("Runtime", "App, permissions, playback, scanner, backup and background work, live", RinuIcons.Monitor, RuntimeScreen),
    DATABASES("Databases", "Every database: tables, rows and SQL - to read and to change", RinuIcons.Storage, DatabasesScreen),
    PREFERENCES("Preferences", "Every settings file and shared preferences file - to read and to change", RinuIcons.Settings, PreferencesScreen),
    FILES("Files", "Everything the app keeps on storage, caches included - to read and to delete", RinuIcons.Folder, FilesScreen),
    MEDIA_STORE("MediaStore", "What Android itself says of the device's files, before the scanner reads it", RinuIcons.LibraryMusic, MediaStoreScreen),
    LOGS("Logs", "What this process has logged", RinuIcons.Subject, LogsScreen),
}

/** The debug tools' home: everything behind how the app behaves, to look into and to change. */
data object DebugToolsScreen : Screen {
    override fun title(context: Context): String = "Debug tools"

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = hiltViewModel<DebugViewModel>()
        SettingsList {
            DebugSection.entries.forEach { section ->
                SettingsNavigationItem(
                    title = section.title,
                    summary = section.summary,
                    icon = section.icon,
                    onClick = { navigator.go(section.screen) },
                )
            }
            SettingsActionItem(
                title = "Show setup again",
                summary = "Restart the app into the first-launch setup, from its first step",
                icon = RinuIcons.RestartAlt,
                onClick = viewModel::showSetupAgain,
            )
            SettingsActionItem(
                title = "Reset tips",
                summary = "Restart the app with every tip due again",
                icon = RinuIcons.Lightbulb,
                onClick = viewModel::resetTips,
            )
        }
    }
}

internal class RinuDebugTools @Inject constructor() : DebugTools {
    override val screen: Screen = DebugToolsScreen
    override val summary = "Databases, stored data, files, logs and live state"
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DebugToolsModule {
    @Binds
    abstract fun bindDebugTools(tools: RinuDebugTools): DebugTools
}
