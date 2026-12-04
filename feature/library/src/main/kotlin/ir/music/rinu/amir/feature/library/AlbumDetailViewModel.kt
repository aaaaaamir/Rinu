package ir.music.rinu.amir.feature.library

import androidx.lifecycle.viewModelScope
import ir.music.rinu.amir.core.data.LibraryContent
import ir.music.rinu.amir.core.data.LibraryRepository
import ir.music.rinu.amir.core.data.sort.LibrarySortOrders
import ir.music.rinu.amir.core.model.Album
import ir.music.rinu.amir.core.model.PlaybackParent
import ir.music.rinu.amir.core.model.Track
import ir.music.rinu.amir.core.model.sort.SortableList
import ir.music.rinu.amir.feature.library.sort.SortControl
import ir.music.rinu.amir.feature.library.sort.control
import ir.music.rinu.amir.feature.playback.PlaybackController
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = AlbumDetailViewModel.Factory::class)
class AlbumDetailViewModel @AssistedInject constructor(
    @Assisted albumId: Long,
    repository: LibraryRepository,
    sortOrders: LibrarySortOrders,
    playbackController: PlaybackController,
    continueWatching: ContinueWatching,
) : TrackListDetailViewModel(playbackController, repository, continueWatching) {

    @AssistedFactory
    interface Factory {
        fun create(albumId: Long): AlbumDetailViewModel
    }

    override val playbackParent: PlaybackParent = PlaybackParent.Album(albumId)

    val album: StateFlow<Album?> = repository.album(albumId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    override val tracks: StateFlow<LibraryContent<Track>> = repository.albumTracks(albumId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryContent.Loading)

    override val sort: SortControl = sortOrders.control(SortableList.ALBUM_TRACKS, albumId.toString())
}
