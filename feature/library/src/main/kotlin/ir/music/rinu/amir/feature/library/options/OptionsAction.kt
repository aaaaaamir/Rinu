package ir.music.rinu.amir.feature.library.options

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import ir.music.rinu.amir.core.designsystem.R as DesignR
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.feature.library.R

/**
 * Every row an options sheet can offer, icon and label together - Auxio's `action_*` menu items.
 *
 * [VIEW_DETAILS] is a song's own "View properties" as much as an album's, artist's, genre's or
 * playlist's "View" - two labels over the one glyph, the way Auxio's `lbl_song_detail` and
 * `lbl_parent_detail` are. [ADD_TRACKS], [ADD_COLLECTIONS], [EXCLUDE] and [REMOVE_FROM_PLAYLIST] are
 * Rinu's own, with no Auxio glyph to draw, so they draw the Material glyphs the playlist's menu and the
 * selection bar already use.
 *
 * [DELETE] deletes a playlist, and never a file; [DELETE_FROM_DEVICE] deletes tracks' files - Fossify's
 * delete - so the two are told apart by name wherever both could be read.
 * Which [OptionsAction]s a sheet shows, and in what order, is [OptionsTarget]'s
 * to decide - this only says what each one looks like once chosen.
 */
enum class OptionsAction(val icon: ImageVector, @StringRes val labelRes: Int) {
    PLAY(RinuIcons.Play, DesignR.string.action_play),
    SHUFFLE(RinuIcons.Shuffle, DesignR.string.action_shuffle),
    PLAY_NEXT(RinuIcons.PlayNext, R.string.options_play_next),
    QUEUE_ADD(RinuIcons.QueueAdd, R.string.options_queue_add),
    PLAYLIST_ADD(RinuIcons.PlaylistAdd, R.string.options_playlist_add),
    ARTIST_DETAILS(RinuIcons.GoToArtist, R.string.options_artist_details),
    ALBUM_DETAILS(RinuIcons.GoToAlbum, R.string.options_album_details),
    SONG_PROPERTIES(RinuIcons.Details, R.string.options_song_properties),
    EDIT_TAGS(RinuIcons.EditNote, R.string.options_edit_tags),
    AUTO_TAG(RinuIcons.AutoFixHigh, R.string.options_auto_tag),
    MARK_WATCHED(RinuIcons.Visibility, R.string.options_mark_watched),
    MARK_UNWATCHED(RinuIcons.VisibilityOff, R.string.options_mark_unwatched),
    VIEW_DETAILS(RinuIcons.Details, R.string.options_view_details),
    BROWSE_FOLDER(RinuIcons.FolderOpen, R.string.options_browse_folder),
    ADD_TRACKS(RinuIcons.PlaylistAdd, R.string.options_add_tracks),
    ADD_COLLECTIONS(RinuIcons.LibraryAdd, R.string.options_add_collections),
    EDIT(RinuIcons.Edit, R.string.options_edit),
    PIN(RinuIcons.PushPin, R.string.options_pin),
    UNPIN(RinuIcons.PushPin, R.string.options_unpin),
    IMPORT(RinuIcons.Import, R.string.options_import),
    EXPORT(RinuIcons.Export, R.string.options_export),
    DELETE(RinuIcons.Delete, DesignR.string.action_delete),
    REMOVE_FROM_PLAYLIST(RinuIcons.RemoveCircleOutline, R.string.options_remove_from_playlist),
    REMOVE_FROM_RECENTLY_PLAYED(RinuIcons.RemoveCircleOutline, R.string.options_remove_from_recently_played),
    REMOVE_FROM_MOST_PLAYED(RinuIcons.RemoveCircleOutline, R.string.options_remove_from_most_played),
    ADD_TO_PRIVATE(RinuIcons.Lock, R.string.options_add_to_private),
    DELETE_FROM_DEVICE(RinuIcons.Delete, R.string.options_delete_from_device),
    EXCLUDE(RinuIcons.Block, R.string.options_exclude),
    SHARE(RinuIcons.Share, DesignR.string.action_share),
}

/** What [this] action is called, as every sheet, menu and bar names it. */
val OptionsAction.label: String
    @Composable get() = stringResource(labelRes)
