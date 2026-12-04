package ir.music.rinu.amir.feature.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.data.itemsOrEmpty
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.InfoSeparator
import ir.music.rinu.amir.core.designsystem.component.RinuGenreCover
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.Screen
import ir.music.rinu.amir.feature.library.R
import ir.music.rinu.amir.feature.library.options.GenreOptionsContext
import ir.music.rinu.amir.feature.library.options.OptionsTarget

data class GenreDetailScreen(val genreId: Long) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current
        val viewModel = hiltViewModel<GenreDetailViewModel, GenreDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(genreId) },
        )
        val genre by viewModel.genre.collectAsStateWithLifecycle()
        val tracks by viewModel.tracks.collectAsStateWithLifecycle()

        TrackListDetail(
            title = genre?.name ?: stringResource(R.string.options_type_genre),
            header = DetailHeaderContent(
                type = stringResource(R.string.options_type_genre),
                subhead = null,
                info = listOf(
                    countLabel(R.plurals.library_artists, genre?.artistCount ?: 0),
                    trackCountLabel(tracks.itemsOrEmpty.size),
                ).joinToString(InfoSeparator),
                cover = {
                    RinuGenreCover(
                        coverArtUris = genre?.coverArtUris.orEmpty(),
                        seed = genreId.hashCode(),
                        size = CoverArtDefaults.DetailHeaderSize,
                        cornerRadius = CoverArtDefaults.DetailHeaderCornerRadius,
                    )
                },
            ),
            onBack = navigator::back,
            viewModel = viewModel,
            emptyMessage = stringResource(R.string.genre_empty),
            collection = genre?.let { OptionsTarget.ForGenre(it, GenreOptionsContext.FROM_DETAIL) },
        )
    }
}
