package ir.music.rinu.amir.feature.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import ir.music.rinu.amir.core.designsystem.R as DesignR
import ir.music.rinu.amir.core.designsystem.component.CoverArtDefaults
import ir.music.rinu.amir.core.designsystem.component.RinuCoverArt
import ir.music.rinu.amir.core.designsystem.component.dialog.TranslateDialog
import ir.music.rinu.amir.core.designsystem.component.sheet.RinuBottomSheet
import ir.music.rinu.amir.core.designsystem.component.sheet.RinuOptionRow
import ir.music.rinu.amir.core.designsystem.component.sheet.RinuOptionsSheetHeader
import ir.music.rinu.amir.core.model.Track
import ir.music.rinu.amir.feature.playback.R as PlaybackR
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.designsystem.component.RinuSwitch

/**
 * The open lyrics' overflow menu: first what the player puts away while its lyrics are open - the favourite,
 * the queue and the sleep timer - then ArchiveTune's `LyricsMenu` without the actions that go online - editing
 * the lyrics, nudging their timing, and showing or hiding the player controls beneath them - laid out as
 * every options sheet in the app is: the track's cover, what the menu is for, its name and artist, then its
 * options.
 *
 * Editing opens the lyrics editor - [onEditLyrics] - and is done with the menu; translating asks which language into
 * first - [onTranslateLyrics]. As with every options sheet, an
 * option that opens a dialog takes the sheet out of sight, and the menu is done once the dialog is; the switch
 * changes in place. The menu is about the track it opened for: should another start playing meanwhile, it
 * closes, rather than edit or retime lyrics that are no longer the ones on screen.
 */
@Composable
internal fun LyricsMenuSheet(
    track: Track,
    isFavorite: Boolean,
    /** Null for a track that cannot be a favourite, which leaves Favourite out. */
    onToggleFavorite: (() -> Unit)?,
    onOpenQueue: () -> Unit,
    onSleepTimerClick: () -> Unit,
    lyricsSyncOffset: Int,
    onLyricsSyncOffsetChange: (Int) -> Unit,
    showPlayerControls: Boolean,
    onShowPlayerControlsChange: (Boolean) -> Unit,
    /** Null for lyrics the editor cannot open - a Private Folder item's - which leaves Edit out. */
    onEditLyrics: (() -> Unit)?,
    /** Null where there are none, or they may not be sent out - a Private Folder item's - which leaves Translate out. */
    onTranslateLyrics: ((language: String) -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val openedForTrackId = rememberSaveable { track.id }
    if (track.id != openedForTrackId) {
        LaunchedEffect(Unit) { onDismissRequest() }
        return
    }
    var isSettingSyncOffset by rememberSaveable { mutableStateOf(false) }
    var isPickingLanguage by rememberSaveable { mutableStateOf(false) }

    if (isPickingLanguage && onTranslateLyrics != null) {
        TranslateDialog(onTranslate = onTranslateLyrics, onDismiss = onDismissRequest)
    } else if (!isSettingSyncOffset) {
        RinuBottomSheet(
            onDismissRequest = onDismissRequest,
            header = {
                RinuOptionsSheetHeader(
                    cover = { RinuCoverArt(coverArtUri = track.coverArtUri, contentDescription = null, size = CoverArtDefaults.OptionsHeaderSize) },
                    type = stringResource(R.string.player_lyrics),
                    name = track.title,
                    info = track.artist,
                )
            },
        ) {
            if (onToggleFavorite != null) {
                RinuOptionRow(
                    label = stringResource(
                        if (isFavorite) PlaybackR.string.playback_action_remove_favorite else PlaybackR.string.playback_action_add_favorite,
                    ),
                    icon = if (isFavorite) RinuIcons.Favorite else RinuIcons.FavoriteBorder,
                    onClick = {
                        onToggleFavorite()
                        onDismissRequest()
                    },
                )
            }
            RinuOptionRow(
                label = stringResource(R.string.player_queue),
                icon = RinuIcons.QueueMusic,
                onClick = {
                    onOpenQueue()
                    onDismissRequest()
                },
            )
            RinuOptionRow(
                label = stringResource(R.string.player_sleep_timer),
                icon = RinuIcons.Bedtime,
                onClick = {
                    onSleepTimerClick()
                    onDismissRequest()
                },
            )
            if (onEditLyrics != null) {
                RinuOptionRow(
                    label = stringResource(R.string.player_edit),
                    icon = RinuIcons.Edit,
                    onClick = {
                        onEditLyrics()
                        onDismissRequest()
                    },
                )
            }
            if (onTranslateLyrics != null) {
                RinuOptionRow(
                    label = stringResource(DesignR.string.action_translate),
                    icon = RinuIcons.Translate,
                    onClick = { isPickingLanguage = true },
                )
            }
            RinuOptionRow(
                label = stringResource(R.string.player_lyrics_sync_offset),
                icon = RinuIcons.Speed,
                detail = formatLyricsSyncOffset(lyricsSyncOffset),
                onClick = { isSettingSyncOffset = true },
            )
            RinuOptionRow(
                label = stringResource(R.string.player_show_lyrics_player_controls),
                icon = RinuIcons.PlayCircle,
                trailingContent = { RinuSwitch(checked = showPlayerControls, onCheckedChange = onShowPlayerControlsChange) },
                onClick = { onShowPlayerControlsChange(!showPlayerControls) },
            )
        }
    } else {
        LyricsSyncOffsetDialog(
            lyricsSyncOffset = lyricsSyncOffset,
            onDismiss = onDismissRequest,
            onConfirm = {
                onLyricsSyncOffsetChange(it)
                onDismissRequest()
            },
        )
    }
}
