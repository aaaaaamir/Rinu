package ir.music.rinu.amir.feature.library.uncounted

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.music.rinu.amir.core.data.LibraryContent
import ir.music.rinu.amir.core.data.LibraryRepository
import ir.music.rinu.amir.core.datastore.PlaybackSettings
import ir.music.rinu.amir.core.datastore.stateIn
import ir.music.rinu.amir.core.model.Album
import ir.music.rinu.amir.core.model.Artist
import ir.music.rinu.amir.core.model.Folder
import ir.music.rinu.amir.core.model.Genre
import ir.music.rinu.amir.core.model.PlaybackParent
import ir.music.rinu.amir.core.model.Playlist
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Every collection a play can come from, as the library lists them, and which of them count towards Most played. */
@HiltViewModel
internal class CountedCollectionsViewModel @Inject constructor(
    repository: LibraryRepository,
    private val playbackSettings: PlaybackSettings,
) : ViewModel() {

    val artists: StateFlow<LibraryContent<Artist>> = repository.artists
    val albums: StateFlow<LibraryContent<Album>> = repository.albums
    val genres: StateFlow<LibraryContent<Genre>> = repository.genres
    val folders: StateFlow<LibraryContent<Folder>> = repository.allFolders
    val playlists: StateFlow<LibraryContent<Playlist>> = repository.playlists

    /** The collections whose plays are kept out of Most played - every other one counts. */
    val uncountedParents: StateFlow<Set<PlaybackParent>> = playbackSettings.uncountedParents.stateIn(viewModelScope)

    /** Has plays from [parents] count towards Most played where [counted], or keeps them out of it otherwise. */
    fun setCounted(parents: Collection<PlaybackParent>, counted: Boolean) {
        viewModelScope.launch { playbackSettings.setPlaysCounted(parents, counted) }
    }
}
