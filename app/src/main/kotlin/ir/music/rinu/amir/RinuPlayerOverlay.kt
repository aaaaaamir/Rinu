package ir.music.rinu.amir

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.core.navigation.PlayerOverlay
import ir.music.rinu.amir.feature.download.browser.BrowserScreen
import ir.music.rinu.amir.feature.equalizer.EqualizerScreen
import ir.music.rinu.amir.feature.library.AlbumDetailScreen
import ir.music.rinu.amir.feature.library.ArtistDetailScreen
import ir.music.rinu.amir.feature.library.PlayingList
import ir.music.rinu.amir.feature.library.playingListOf
import ir.music.rinu.amir.feature.library.options.OptionsSheet
import ir.music.rinu.amir.feature.library.options.OptionsTarget
import ir.music.rinu.amir.feature.playback.PlaybackSpace
import ir.music.rinu.amir.feature.playback.VideoPlayback
import ir.music.rinu.amir.feature.player.BottomSheetPlayerHost
import ir.music.rinu.amir.feature.tageditor.lyricseditor.LyricsEditorScreen
import ir.music.rinu.amir.feature.vault.VaultTrackOptionsSheet
import ir.music.rinu.amir.feature.video.openVideoPlayer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/**
 * The player laid over every activity - the library's, or over a Private Folder screen the folder's, each with
 * the options its tracks have: the library's album and artist screens, the list its queue plays from, its lyrics
 * editor and its options sheet; the folder's own options.
 *
 * Whichever activity is in front opens the video player as a video starts being watched - see
 * [VideoPlayback.openings] - so it opens wherever a video was started from, and only once.
 */
class RinuPlayerOverlay @Inject constructor(
    private val videoPlayback: VideoPlayback,
) : PlayerOverlay {

    @Composable
    override fun Content(isPrivate: Boolean, expandsPlayer: Boolean, collapseKey: Any?, content: @Composable () -> Unit) {
        val navigator = LocalNavigator.current
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                videoPlayback.openings.collect(context::openVideoPlayer)
            }
        }

        if (isPrivate) {
            BottomSheetPlayerHost(
                space = PlaybackSpace.Private,
                onGoToAlbum = null,
                onGoToArtist = null,
                onGoToPlayingFrom = null,
                onOpenEqualizer = { navigator.go(EqualizerScreen) },
                onEditLyrics = null,
                onSearchWeb = null,
                trackOptionsSheet = { track, onDismissRequest -> VaultTrackOptionsSheet(track, onDismissRequest) },
                expandsOnOpen = expandsPlayer,
                collapseKey = collapseKey,
                content = content,
            )
        } else {
            BottomSheetPlayerHost(
                space = PlaybackSpace.Library,
                onGoToAlbum = { albumId -> navigator.go(AlbumDetailScreen(albumId)) },
                onGoToArtist = { artistId -> navigator.go(ArtistDetailScreen(artistId)) },
                // A collection's own screen, or the library's tab for the whole library and every video.
                onGoToPlayingFrom = { parent ->
                    when (val list = playingListOf(parent)) {
                        is PlayingList.OnScreen -> navigator.go(list.screen)
                        is PlayingList.OnTab -> context.startActivity(MainActivity.libraryTabIntent(context, list.tab))
                    }
                },
                onOpenEqualizer = { navigator.go(EqualizerScreen) },
                // Over the lyrics sheet, which is still open on the way back, with the lyrics as saved.
                onEditLyrics = { trackId -> navigator.go(LyricsEditorScreen(trackId)) },
                // In the app's own browser, as its words: the search engine chosen for it.
                onSearchWeb = { query -> navigator.go(BrowserScreen(page = query)) },
                // The player and its queue open the same options sheet every track row in the library
                // opens - the app is where the two features are introduced to each other.
                trackOptionsSheet = { track, onDismissRequest ->
                    OptionsSheet(
                        target = OptionsTarget.ForTrack(track),
                        onDismissRequest = onDismissRequest,
                    )
                },
                expandsOnOpen = expandsPlayer,
                collapseKey = collapseKey,
                content = content,
            )
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PlayerOverlayModule {
    @Binds
    abstract fun bindPlayerOverlay(overlay: RinuPlayerOverlay): PlayerOverlay
}
