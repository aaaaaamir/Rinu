package ir.music.rinu.amir.feature.settings.updates

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.designsystem.component.section.rememberSectionListState
import ir.music.rinu.amir.core.designsystem.component.section.section
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.settings.R
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsLazyList
import ir.music.rinu.amir.feature.settings.component.settingsLoad
import ir.music.rinu.amir.feature.update.ui.ReleaseNotes
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Every release on the chosen channel, newest first, with its notes - ArchiveTune's `ChangelogScreen`: each
 * release a section, titled by its version and the day it came out, whose long notes fold away to reach the
 * releases under it.
 */
data object ChangelogScreen : Screen {
    override val titleRes: Int get() = R.string.changelog_title

    @Composable
    override fun Content() {
        val viewModel: ChangelogViewModel = hiltViewModel()
        val releases by viewModel.releases.load.collectAsStateWithLifecycle()
        val sections = rememberSectionListState()

        SettingsLazyList {
            settingsLoad(releases, onRetry = viewModel.releases::retry) { loaded ->
                loaded.forEachIndexed { index, release ->
                    section(
                        key = release.tagName,
                        title = listOf(release.versionName, formatReleaseDate(release.publishedAt)).joinToString(" · "),
                        state = sections,
                        hasDividerAbove = index > 0,
                    ) {
                        release.notes?.let { notes ->
                            item(key = "notes-${release.tagName}") {
                                ReleaseNotes(
                                    markdown = notes,
                                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** "September 26, 2026", or the date as GitHub wrote it when it cannot be read. */
private fun formatReleaseDate(isoDate: String): String =
    runCatching {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate.substring(0, 10))!!
        SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(date)
    }.getOrDefault(isoDate)
