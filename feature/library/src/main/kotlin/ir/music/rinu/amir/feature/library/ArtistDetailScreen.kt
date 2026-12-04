package ir.music.rinu.amir.feature.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.InfoSeparator
import ir.music.rinu.amir.core.designsystem.component.RinuArtistCover
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.options.ArtistOptionsContext
import ir.music.rinu.amir.feature.library.options.OptionsTarget
import ir.music.rinu.amir.feature.library.options.TrackOptionsContext

data class ArtistDetailScreen(val artistId: Long) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = hiltViewModel<ArtistDetailViewModel, ArtistDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(artistId) },
        )
        val artist by viewModel.artist.collectAsStateWithLifecycle()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()
        val genreNames by viewModel.genreNames.collectAsStateWithLifecycle()

        TrackListDetail(
            title = artist?.name ?: stringResource(R.string.options_type_artist),
            header = DetailHeaderContent(
                type = stringResource(R.string.options_type_artist),
                subhead = genreNames.joinToString(", ").ifEmpty { null },
                info = listOf(
                    countLabel(R.plurals.library_albums, artist?.albumCount ?: 0),
                    trackCountLabel(tracks.itemsOrEmpty.size),
                ).joinToString(InfoSeparator),
                cover = {
                    RinuArtistCover(
                        coverArtUris = artist?.coverArtUris.orEmpty(),
                        seed = artistId.hashCode(),
                        size = CoverArtDefaults.DetailHeaderSize,
                    )
                },
            ),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.artist_empty),
            collection = artist?.let { OptionsTarget.ForArtist(it, ArtistOptionsContext.FROM_DETAIL) },
            trackOptionsContext = TrackOptionsContext.FROM_ARTIST,
            // Every track here is the artist's, so each is told apart by its album - as Auxio's are.
            trackSubtitle = { it.album },
        )
    }
}
