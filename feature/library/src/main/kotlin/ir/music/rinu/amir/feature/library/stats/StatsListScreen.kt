package ir.music.rinu.amir.feature.library.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import ir.music.rinu.amir.core.data.LibraryContent
import ir.music.rinu.amir.core.data.LibraryRepository
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.InfoSeparator
import ir.music.rinu.amir.core.designsystem.component.LocalBottomContentPadding
import ir.music.rinu.amir.core.designsystem.component.RinuPlaylistCover
import ir.music.rinu.amir.core.designsystem.component.RinuTopAppBar
import ir.music.rinu.amir.core.designsystem.component.coverSeed
import ir.music.rinu.amir.core.designsystem.component.fastscroll.FastScroller
import ir.music.rinu.amir.core.common.cover.rankedCoverArtUris
import ir.music.rinu.amir.core.designsystem.theme.RinuComponentStyle
import ir.music.rinu.amir.core.model.BuiltInList
import ir.music.rinu.amir.core.model.PlaybackParent
import ir.music.rinu.amir.core.model.Track
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.ContinueWatching
import ir.music.rinu.amir.feature.library.DetailHeaderContent
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.TrackListDetail
import ir.music.rinu.amir.feature.library.TrackListDetailViewModel
import ir.music.rinu.amir.feature.library.trackCountAndDuration
import ir.music.rinu.amir.feature.playback.PlaybackController
import ir.music.rinu.amir.core.designsystem.R as DesignR
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** All of what Listening stats ranks in [category] for [choice] - or, with none, the tracks new in it. */
data class StatsListScreen(val choice: StatsChoice, val category: TopCategory?) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val text = rememberStatsText()
        val viewModel = hiltViewModel<StatsListViewModel, StatsListViewModel.Factory>(creationCallback = { it.create(choice, category) })
        val content by viewModel.content.collectAsStateWithLifecycle()
        val title = stringResource(if (category == null) R.string.stats_new_songs_title else DesignR.string.built_in_most_played)
        val kind = category?.let { stringResource(it.titleRes) }
        val subtitle = content?.let { listOfNotNull(kind, text.label(choice.period, it.today)).joinToString(InfoSeparator) }

        if (category == null || category == TopCategory.SONGS || category == TopCategory.VIDEOS) {
            val tracks by viewModel.tracks.collectAsStateWithLifecycle()
            val plays = content?.top.orEmpty()[category].orEmpty().filterIsInstance<TopItem.OfTrack>().associate { it.track.id to it.plays }
            TrackListDetail(
                title = title,
                header = DetailHeaderContent(
                    type = stringResource(DesignR.string.listening_stats_title),
                    subhead = subtitle,
                    info = trackCountAndDuration(tracks.itemsOrEmpty),
                    cover = {
                        RinuPlaylistCover(
                            coverArtUris = rankedCoverArtUris(tracks.itemsOrEmpty.map { it.coverArtUri }),
                            seed = BuiltInList.MOST_PLAYED.coverSeed,
                            size = CoverArtDefaults.DetailHeaderSize,
                            cornerRadius = CoverArtDefaults.DetailHeaderCornerRadius,
                        )
                    },
                ),
                onBack = navigator::back,
                viewModel = viewModel,
                emptyMessage = stringResource(R.string.stats_empty_title),
                collection = null,
                trackSubtitle = { track ->
                    // The count first: a long artist is what gives way.
                    listOfNotNull(plays[track.id]?.let { text.count(R.plurals.stats_plays, it) }, track.knownArtist.takeIf { it.isNotEmpty() }).joinToString(InfoSeparator)
                },
            )
        } else {
            val statsViewModel: ListeningStatsViewModel = hiltViewModel()
            val items = content?.top.orEmpty()[category].orEmpty()
            Column(modifier = Modifier.fillMaxSize()) {
                RinuTopAppBar(
                    title = title,
                    subtitle = subtitle,
                    onNavigateBack = navigator::back,
                )
                val listState = rememberLazyListState()
                FastScroller(listState, Modifier.fillMaxSize()) { overscrollEffect ->
                    LazyColumn(
                        state = listState,
                        overscrollEffect = overscrollEffect,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = RinuComponentStyle.ContentHorizontalPadding,
                            end = RinuComponentStyle.ContentHorizontalPadding,
                            bottom = LocalBottomContentPadding.current,
                        ),
                    ) {
                        itemsIndexed(items, key = { _, item -> item.key }) { index, item ->
                            RankRow(index + 1, items.size, item, text, onClick = { openTopItem(item, items, navigator, statsViewModel) }, modifier = Modifier.animateItem())
                        }
                    }
                }
            }
        }
    }
}

@HiltViewModel(assistedFactory = StatsListViewModel.Factory::class)
class StatsListViewModel @AssistedInject constructor(
    @Assisted choice: StatsChoice,
    @Assisted category: TopCategory?,
    contents: StatsContents,
    repository: LibraryRepository,
    playbackController: PlaybackController,
    continueWatching: ContinueWatching,
) : TrackListDetailViewModel(playbackController, repository, continueWatching) {

    @AssistedFactory
    interface Factory {
        fun create(choice: StatsChoice, category: TopCategory?): StatsListViewModel
    }

    override val playbackParent: PlaybackParent = if (category == null) PlaybackParent.RecentlyPlayed else PlaybackParent.MostPlayed

    val content: StateFlow<StatsContent?> = contents.of(choice)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    override val tracks: StateFlow<LibraryContent<Track>> = contents.of(choice)
        .map { content ->
            LibraryContent.Ready(
                if (category == null) content.newTracks else content.top[category].orEmpty().filterIsInstance<TopItem.OfTrack>().map { it.track },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryContent.Loading)
}
