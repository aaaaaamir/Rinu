package ir.music.rinu.amir.feature.settings.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ir.music.rinu.amir.core.data.search.SearchIndex
import ir.music.rinu.amir.core.designsystem.R as DesignR
import ir.music.rinu.amir.core.designsystem.component.RinuEmptyState
import ir.music.rinu.amir.core.designsystem.component.TopBarAction
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.settings.R
import ir.music.rinu.amir.feature.settings.SettingsCategory
import ir.music.rinu.amir.feature.settings.SettingsRowScreen
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsList
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsNavigationItem
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsRecentSearchItem
import ir.music.rinu.amir.core.designsystem.component.settings.SettingsSection
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons

/** Something a settings search can find, as it is listed: [title] where it is - its [location] - and opened at [destination]. */
private class SettingsSearchResult(
    val title: String,
    val summary: String?,
    val location: String,
    val icon: ImageVector,
    val destination: Screen,
)

/**
 * Every category and every setting a search finds, in the app's language - read once, and again only as the language
 * changes. A category stands where the settings home lists it; a setting in its category - and in the screen of its
 * category's that holds it, where that is not the category's own - and in its section there.
 */
@Composable
private fun rememberSettingsSearchResults(): List<SettingsSearchResult> {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration) {
        val categories = SettingsCategory.entries.map { category ->
            SettingsSearchResult(
                title = context.getString(category.titleRes),
                summary = context.getString(category.summaryRes),
                location = context.getString(category.group.titleRes),
                icon = category.icon,
                destination = category.screen,
            )
        }
        val settings = SettingsSearchEntries.map { entry ->
            val screenTitle = entry.screen.title(context).takeIf { entry.screen != entry.category.screen }
            SettingsSearchResult(
                title = context.getString(entry.titleRes),
                summary = entry.summaryRes?.let(context::getString),
                location = listOfNotNull(context.getString(entry.category.titleRes), screenTitle, context.getString(entry.sectionRes))
                    .joinToString(" › "),
                icon = entry.category.icon,
                destination = SettingsRowScreen(entry.screen, entry.titleRes),
            )
        }
        categories + settings
    }
}

/**
 * What [query] finds among the settings, best first - by title, then by what it does and where it is, through the
 * library's own search, typos and all: see [SearchIndex]. Opening one keeps the search - [onResultOpened].
 */
@Composable
internal fun SettingsSearchResults(query: String, onResultOpened: () -> Unit) {
    val navigator = LocalNavigator.current
    val results = rememberSettingsSearchResults()
    val index = remember(results) { SearchIndex(results) { listOf(it.title) + listOfNotNull(it.summary) + it.location } }
    val found = remember(index, query) { index.search(query).items }
    if (found.isEmpty()) {
        RinuEmptyState(title = stringResource(R.string.settings_search_none_found), message = stringResource(R.string.settings_search_no_match, query))
        return
    }
    SettingsList {
        found.forEach { result ->
            SettingsNavigationItem(
                title = result.title,
                summary = result.location,
                icon = result.icon,
                onClick = {
                    onResultOpened()
                    navigator.go(result.destination)
                },
            )
        }
    }
}

/** What the settings were searched for lately, the latest first, any of which is searched again at a press. */
@Composable
internal fun SettingsRecentSearches(
    searches: List<String>,
    onSearch: (String) -> Unit,
    onForget: (String) -> Unit,
    onClear: () -> Unit,
) {
    if (searches.isEmpty()) {
        RinuEmptyState(title = stringResource(R.string.settings_search_title), message = stringResource(R.string.settings_search_message))
        return
    }
    SettingsList {
        SettingsSection(
            title = stringResource(R.string.settings_recent_searches),
            actions = listOf(TopBarAction(label = stringResource(DesignR.string.action_clear), icon = RinuIcons.DeleteSweep, onClick = onClear)),
        ) {
            searches.forEach { search ->
                SettingsRecentSearchItem(query = search, onClick = { onSearch(search) }, onForget = { onForget(search) })
            }
        }
    }
}
