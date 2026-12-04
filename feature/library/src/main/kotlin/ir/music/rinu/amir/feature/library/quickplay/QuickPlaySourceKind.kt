package ir.music.rinu.amir.feature.library.quickplay

import androidx.compose.ui.graphics.vector.ImageVector
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.model.PlaybackParent

/** The kinds of collection quick play can be set to play, each chosen on its own picker. */
enum class QuickPlaySourceKind(internal val icon: ImageVector) {
    PLAYLIST(RinuIcons.Playlist),
    ARTIST(RinuIcons.Artist),
    ALBUM(RinuIcons.Album),
    GENRE(RinuIcons.Genre),
    FOLDER(RinuIcons.Folder),
}

/**
 * The kind of collection [this] is, or null for what is chosen without a picker - the listening histories,
 * which are one each - and for the videos, never a quick play source.
 */
val PlaybackParent.quickPlaySourceKind: QuickPlaySourceKind?
    get() = when (this) {
        is PlaybackParent.Playlist -> QuickPlaySourceKind.PLAYLIST
        is PlaybackParent.Artist -> QuickPlaySourceKind.ARTIST
        is PlaybackParent.Album -> QuickPlaySourceKind.ALBUM
        is PlaybackParent.Genre -> QuickPlaySourceKind.GENRE
        is PlaybackParent.Folder -> QuickPlaySourceKind.FOLDER
        PlaybackParent.Videos, PlaybackParent.RecentlyPlayed, PlaybackParent.MostPlayed -> null
    }
