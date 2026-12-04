package ir.music.rinu.amir.feature.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.InfoSeparator
import ir.music.rinu.amir.core.designsystem.component.RinuAlbumCover
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.options.AlbumOptionsContext
import ir.music.rinu.amir.feature.library.options.OptionsTarget
import ir.music.rinu.amir.feature.library.options.TrackOptionsContext

data class AlbumDetailScreen(val albumId: Long) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = hiltViewModel<AlbumDetailViewModel, AlbumDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(albumId) },
        )
        val album by viewModel.album.collectAsStateWithLifecycle()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()

        TrackListDetail(
            title = album?.title ?: stringResource(R.string.options_type_album),
            header = DetailHeaderContent(
                type = stringResource(R.string.options_type_album),
                subhead = album?.artistName,
                info = listOf(
                    album?.year?.toString() ?: stringResource(R.string.library_no_date),
                    trackCountAndDuration(tracks.itemsOrEmpty),
                ).joinToString(InfoSeparator),
                cover = {
                    RinuAlbumCover(
                        coverArtUri = album?.coverArtUri,
                        size = CoverArtDefaults.DetailHeaderSize,
                        cornerRadius = CoverArtDefaults.DetailHeaderCornerRadius,
                    )
                },
            ),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.album_empty),
            collection = album?.let { OptionsTarget.ForAlbum(it, AlbumOptionsContext.FROM_DETAIL) },
            trackOptionsContext = TrackOptionsContext.FROM_ALBUM,
            groupsByDisc = true,
        )
    }
}
