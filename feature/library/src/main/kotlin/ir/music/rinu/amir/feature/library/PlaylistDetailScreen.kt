package ir.music.rinu.amir.feature.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.common.cover.rankedCoverArtUris
import ir.music.rinu.amir.core.designsystem.R as DesignR
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.RinuPlaylistCover
import ir.music.rinu.amir.core.designsystem.component.TopBarAction
import ir.music.rinu.amir.core.designsystem.component.coverSeed
import ir.music.rinu.amir.core.designsystem.component.title
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.model.BuiltInList
import ir.music.rinu.amir.core.model.Track
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.stats.ListeningStatsScreen
import ir.music.rinu.amir.feature.library.options.OptionsTarget
import ir.music.rinu.amir.feature.library.options.PlaylistOptionsContext
import ir.music.rinu.amir.feature.library.options.RemovableTrackList
import ir.music.rinu.amir.feature.library.uncounted.CountedCollectionsScreen

/**
 * One playlist's tracks, in the order they are sorted - the ones added last first, until the user picks
 * another order or arranges them by hand. Favorites arrives here too.
 *
 * Its menu is the playlist's own options, the ones its row's sheet offers - adding tracks, playing,
 * editing, importing, exporting and deleting - so the two can never disagree.
 */
data class PlaylistDetailScreen(val playlistId: Long) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = hiltViewModel<PlaylistDetailViewModel, PlaylistDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(playlistId) },
        )
        val playlist by viewModel.playlist.collectAsStateWithLifecycle()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()

        TrackListDetail(
            title = playlist?.title ?: stringResource(R.string.options_type_playlist),
            header = DetailHeaderContent(
                type = stringResource(R.string.options_type_playlist),
                subhead = null,
                info = trackCountAndDuration(tracks.itemsOrEmpty),
                cover = {
                    RinuPlaylistCover(
                        coverArtUris = playlist?.coverArtUris.orEmpty(),
                        seed = playlistId.hashCode(),
                        size = CoverArtDefaults.DetailHeaderSize,
                        cornerRadius = CoverArtDefaults.DetailHeaderCornerRadius,
                    )
                },
            ),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.playlist_empty_message),
            collection = playlist?.let { OptionsTarget.ForPlaylist(it, PlaylistOptionsContext.FROM_DETAIL) },
        )
    }
}

/** Everything ever played, most recent first. */
data object RecentlyPlayedScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel: RecentlyPlayedViewModel = hiltViewModel()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()

        TrackListDetail(
            title = BuiltInList.RECENTLY_PLAYED.title,
            header = listeningHistoryHeader(tracks.itemsOrEmpty, BuiltInList.RECENTLY_PLAYED),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.recently_played_empty),
            collection = null,
            removableList = RemovableTrackList.RecentlyPlayed,
            barActions = listOf(
                TopBarAction(label = stringResource(DesignR.string.listening_stats_title), icon = RinuIcons.ShowChart) { navigator.go(ListeningStatsScreen) },
            ),
        )
    }
}

/** Every track played, the most played first. */
data object MostPlayedScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel: MostPlayedViewModel = hiltViewModel()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()

        TrackListDetail(
            title = BuiltInList.MOST_PLAYED.title,
            header = listeningHistoryHeader(tracks.itemsOrEmpty, BuiltInList.MOST_PLAYED),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.most_played_empty),
            collection = null,
            removableList = RemovableTrackList.MostPlayed,
            barActions = listOf(
                TopBarAction(label = stringResource(R.string.most_played_choose), icon = RinuIcons.Tune) { navigator.go(CountedCollectionsScreen) },
            ),
        )
    }
}

/**
 * Recent's and Most played's header: no collection of the library's own, so named for what they are,
 * with a cover stacked from the tracks they hold - as the playlists tab draws their rows.
 */
@Composable
private fun listeningHistoryHeader(tracks: List<Track>, list: BuiltInList) = DetailHeaderContent(
    type = stringResource(DesignR.string.listening_stats_title),
    subhead = null,
    info = trackCountAndDuration(tracks),
    cover = {
        RinuPlaylistCover(
            coverArtUris = rankedCoverArtUris(tracks.map { it.coverArtUri }),
            seed = list.coverSeed,
            size = CoverArtDefaults.DetailHeaderSize,
            cornerRadius = CoverArtDefaults.DetailHeaderCornerRadius,
        )
    },
)
