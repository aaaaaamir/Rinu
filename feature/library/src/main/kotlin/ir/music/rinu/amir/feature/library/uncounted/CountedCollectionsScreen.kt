package ir.music.rinu.amir.feature.library.uncounted

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.data.LibraryContent
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.designsystem.component.SelectionState
import ir.music.rinu.amir.core.designsystem.component.RinuSwitch
import ir.music.rinu.amir.core.designsystem.component.RinuTabRow
import ir.music.rinu.amir.core.designsystem.component.RinuTopAppBar
import ir.music.rinu.amir.core.designsystem.component.TopBarAction
import ir.music.rinu.amir.core.designsystem.component.TopBarSearch
import ir.music.rinu.amir.core.designsystem.component.rememberSelectionState
import ir.music.rinu.amir.core.designsystem.component.selectAllAction
import ir.music.rinu.amir.core.designsystem.component.toTopBarSelection
import ir.music.rinu.amir.core.designsystem.component.topBarBackground
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.designsystem.theme.RinuComponentStyle
import ir.music.rinu.amir.core.model.Album
import ir.music.rinu.amir.core.model.Artist
import ir.music.rinu.amir.core.model.Folder
import ir.music.rinu.amir.core.model.Genre
import ir.music.rinu.amir.core.model.PlaybackParent
import ir.music.rinu.amir.core.model.Playlist
import ir.music.rinu.amir.core.model.playbackParent
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.AlbumRow
import ir.music.rinu.amir.feature.library.ArtistRow
import ir.music.rinu.amir.feature.library.CollectionTab
import ir.music.rinu.amir.feature.library.FolderRow
import ir.music.rinu.amir.feature.library.GenreRow
import ir.music.rinu.amir.feature.library.LibraryList
import ir.music.rinu.amir.feature.library.PlaylistRow
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.searchEmptyMessage
import ir.music.rinu.amir.feature.library.searchedFor
import ir.music.rinu.amir.feature.library.selection.selectionKeyOf
import kotlinx.coroutines.launch

/** What a play from [this] collection is played as - what keeping it out of Most played names. */
private val Any.countedParent: PlaybackParent?
    get() = when (this) {
        is Artist -> PlaybackParent.Artist(id)
        is Album -> PlaybackParent.Album(id)
        is Genre -> PlaybackParent.Genre(id)
        is Folder -> playbackParent
        is Playlist -> PlaybackParent.Playlist(id)
        else -> null
    }

/** What a tab says when it has nothing to list. */
private val CollectionTab.emptyTitleRes: Int
    get() = when (this) {
        CollectionTab.ARTISTS -> R.string.library_no_artists_found
        CollectionTab.ALBUMS -> R.string.library_no_albums_found
        CollectionTab.GENRES -> R.string.library_no_genres_found
        CollectionTab.FOLDERS -> R.string.library_no_folders_found
        CollectionTab.PLAYLISTS -> R.string.playlists_none_found
    }

/**
 * Which collections' plays count towards Most played - every one, until the user says otherwise.
 *
 * Simple by default: each kind of collection on a tab of its own, as the library lists it, each row with its switch - a tap
 * turns it on or off. More at once when wanted: one search narrows every tab, and a long press starts a selection - across
 * tabs, Select all taking the tab on screen - which the bar has count, or not.
 */
data object CountedCollectionsScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel: CountedCollectionsViewModel = hiltViewModel()
        val artists by viewModel.artists.collectAsStateWithLifecycle()
        val albums by viewModel.albums.collectAsStateWithLifecycle()
        val genres by viewModel.genres.collectAsStateWithLifecycle()
        val folders by viewModel.folders.collectAsStateWithLifecycle()
        val playlists by viewModel.playlists.collectAsStateWithLifecycle()
        val uncountedParents by viewModel.uncountedParents.collectAsStateWithLifecycle()
        val selection = rememberSelectionState()
        var searchQuery by remember { mutableStateOf<String?>(null) }
        val pagerState = rememberPagerState(pageCount = { CollectionTab.entries.size })
        val scope = rememberCoroutineScope()

        val visible: Map<CollectionTab, LibraryContent<Any>> = mapOf(
            CollectionTab.ARTISTS to artists.searchedFor(searchQuery) { listOf(it.name) },
            CollectionTab.ALBUMS to albums.searchedFor(searchQuery) { listOf(it.title, it.artistName) },
            CollectionTab.GENRES to genres.searchedFor(searchQuery) { listOf(it.name) },
            CollectionTab.FOLDERS to folders.searchedFor(searchQuery) { listOf(it.name) },
            CollectionTab.PLAYLISTS to playlists.searchedFor(searchQuery) { listOf(it.name) },
        )

        // The selection runs across every tab: each pick is found among them all.
        fun setPickedCounted(counted: Boolean) {
            val picked = visible.values.flatMap { it.itemsOrEmpty }.filter { selectionKeyOf(it)?.let(selection::isSelected) == true }
            viewModel.setCounted(picked.mapNotNull { it.countedParent }, counted)
            selection.clear()
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.topBarBackground()) {
                RinuTopAppBar(
                    title = stringResource(R.string.most_played_counted_title),
                    drawsBackground = false,
                    onNavigateBack = navigator::back,
                    actions = listOf(TopBarAction(label = stringResource(R.string.library_search), icon = RinuIcons.Search) { searchQuery = "" }),
                    search = searchQuery?.let { query ->
                        TopBarSearch(query = query, onQueryChange = { searchQuery = it }, onClose = { searchQuery = null })
                    },
                    selection = selection.toTopBarSelection(
                        actions = listOf(
                            selection.selectAllAction(
                                visible.getValue(CollectionTab.entries[pagerState.currentPage]).itemsOrEmpty.mapNotNull(::selectionKeyOf),
                            ),
                            TopBarAction(label = stringResource(R.string.options_count_plays), icon = RinuIcons.TrendingUp) {
                                setPickedCounted(true)
                            },
                            TopBarAction(label = stringResource(R.string.options_stop_counting_plays), icon = RinuIcons.TrendingFlat) {
                                setPickedCounted(false)
                            },
                        ),
                        onMoreOptions = null,
                    ),
                )
                RinuTabRow(
                    tabTitles = CollectionTab.entries.map { stringResource(it.labelRes) },
                    selectedPosition = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                    onTabClick = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
                    modifier = Modifier.padding(vertical = 8.dp),
                    edgePadding = RinuComponentStyle.ContentHorizontalPadding,
                )
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                // Every tab kept composed, so a list keeps its place while another tab is on screen.
                beyondViewportPageCount = CollectionTab.entries.size - 1,
            ) { page ->
                val tab = CollectionTab.entries[page]
                CountedList(
                    content = visible.getValue(tab),
                    selection = selection,
                    emptyTitle = stringResource(tab.emptyTitleRes),
                    emptyMessage = searchEmptyMessage(searchQuery),
                    isCounted = { it.countedParent !in uncountedParents },
                    onCountedChange = { item, counted -> item.countedParent?.let { viewModel.setCounted(listOf(it), counted) } },
                )
            }
        }
    }
}

/** One tab's collections, each row's switch saying whether its plays count - which a tap on the row turns over. */
@Composable
private fun CountedList(
    content: LibraryContent<Any>,
    selection: SelectionState,
    emptyTitle: String,
    emptyMessage: String,
    isCounted: (Any) -> Boolean,
    onCountedChange: (item: Any, counted: Boolean) -> Unit,
) {
    val countLabel = stringResource(R.string.options_count_plays)
    LibraryList(
        content = content,
        selection = selection,
        hasPermission = true,
        isScanning = false,
        emptyTitle = emptyTitle,
        emptyMessage = emptyMessage,
        // Unique across the kinds, as a play names each: a music folder and a video folder at one path apart.
        key = { item -> item.countedParent.toString() },
        modifier = Modifier.fillMaxSize(),
    ) { item ->
        val counted = isCounted(item)
        val toggle = { onCountedChange(item, !counted) }
        val switch: @Composable () -> Unit = {
            RinuSwitch(
                checked = counted,
                onCheckedChange = { onCountedChange(item, it) },
                modifier = Modifier.semantics { contentDescription = countLabel },
            )
        }
        when (item) {
            is Artist -> ArtistRow(item, selection, isCurrent = { false }, isPlaying = { false }, onClick = toggle, onOpenOptions = null, trailing = switch)
            is Album -> AlbumRow(item, selection, isCurrent = { false }, isPlaying = { false }, onClick = toggle, onOpenOptions = null, trailing = switch)
            is Genre -> GenreRow(item, selection, isCurrent = { false }, isPlaying = { false }, onClick = toggle, onOpenOptions = null, trailing = switch)
            is Folder -> FolderRow(item, selection, isCurrent = { false }, isPlaying = { false }, onClick = toggle, onOpenOptions = null, trailing = switch)
            is Playlist -> PlaylistRow(item, selection, isCurrent = { false }, isPlaying = { false }, onClick = toggle, onOpenOptions = null, trailing = switch)
        }
    }
}
