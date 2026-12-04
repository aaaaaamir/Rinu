package ir.music.rinu.amir.feature.download

import android.text.format.Formatter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.designsystem.R as DesignR
import ir.music.rinu.amir.core.designsystem.component.RinuConnectedChoice
import ir.music.rinu.amir.core.designsystem.component.RinuGroupRow
import ir.music.rinu.amir.core.designsystem.component.RinuRowGroup
import ir.music.rinu.amir.core.designsystem.component.RinuValueRow
import ir.music.rinu.amir.core.designsystem.component.dialog.TranslateDialog
import ir.music.rinu.amir.core.designsystem.component.sheet.RinuBottomSheet
import ir.music.rinu.amir.core.designsystem.theme.buttonPressShapes
import ir.music.rinu.amir.core.downloader.AudioTrack
import ir.music.rinu.amir.core.downloader.AudioTrackKind
import ir.music.rinu.amir.core.downloader.MediaInfo
import ir.music.rinu.amir.core.downloader.TRANSCRIBED_CAPTIONS
import ir.music.rinu.amir.core.navigation.LocalNavigator
import ir.music.rinu.amir.feature.download.settings.SubtitleSettingsScreen
import ir.music.rinu.amir.core.downloader.captionLanguageOf
import ir.music.rinu.amir.core.downloader.translatedCaptionCode
import ir.music.rinu.amir.core.downloader.captionGroups
import ir.music.rinu.amir.core.downloader.estimatedSizeBytes
import ir.music.rinu.amir.core.downloader.pickedCaptions
import ir.music.rinu.amir.core.downloader.transcribersFor
import ir.music.rinu.amir.core.downloader.videoQualities
import ir.music.rinu.amir.core.downloader.videoQualityFor
import ir.music.rinu.amir.core.model.AudioFormat
import ir.music.rinu.amir.core.model.DownloadChoices
import ir.music.rinu.amir.core.model.DownloadKind
import ir.music.rinu.amir.core.model.VideoQuality
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons

/** A picker's line under its title. */
@Composable
private fun PickerHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
    )
}

/** A row picked as one of several - its radio leading it - the picker closing with the pick. */
@Composable
private fun RadioRow(label: String, value: String?, selected: Boolean, shapes: ListItemShapes, onClick: () -> Unit) {
    RinuValueRow(
        label = label,
        shapes = shapes,
        value = value,
        leading = { RadioButton(selected = selected, onClick = null) },
        trailing = null,
        onClick = onClick,
    )
}

/**
 * How good the download is, for [info] - null while the link is read, every quality offered: a video's qualities, each with what it comes to for this video - or a song's formats -
 * kept for every download while "Use for every download" is on; and, for the few who want one, a format of the video's own.
 */
@Composable
internal fun QualitySheet(viewModel: DownloadViewModel, info: MediaInfo?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val choices by viewModel.sheetChoices.collectAsStateWithLifecycle()
    var forEveryDownload by remember { mutableStateOf(true) }
    var isPickingFormat by remember { mutableStateOf(false) }
    fun sizeOf(bytes: Long?) = bytes?.let { Formatter.formatShortFileSize(context, it) }
    val isVideo = choices.kind == DownloadKind.VIDEO
    RinuBottomSheet(
        title = stringResource(if (isVideo) R.string.download_quality else R.string.download_format),
        onDismissRequest = onDismiss,
    ) {
        PickerHint(stringResource(R.string.download_quality_sizes))
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            val pick = { change: (DownloadChoices) -> DownloadChoices ->
                viewModel.onPickFormat(null)
                viewModel.onSheetChoicesChange(forEveryDownload, change)
                dismiss()
            }
            RinuRowGroup(
                if (isVideo) {
                    // A playlist's videos are read as they download: every quality is offered for them.
                    // The one it comes to marked: a quality the video lacks falls back to the best it has under it.
                    val shown = info?.videoQualityFor(choices) ?: choices.videoQuality
                    info?.videoQualities.orEmpty().ifEmpty { VideoQuality.entries }.map<VideoQuality, RinuGroupRow> { quality ->
                        { shapes ->
                            RadioRow(
                                label = stringResource(quality.labelRes),
                                value = sizeOf(info?.estimatedSizeBytes(choices.copy(videoQuality = quality))),
                                selected = quality == shown,
                                shapes = shapes,
                                onClick = { pick { it.copy(videoQuality = quality) } },
                            )
                        }
                    }
                } else {
                    AudioFormat.entries.map<AudioFormat, RinuGroupRow> { format ->
                        { shapes ->
                            RadioRow(
                                label = stringResource(format.labelRes),
                                value = sizeOf(info?.estimatedSizeBytes(choices.copy(audioFormat = format))),
                                selected = format == choices.audioFormat,
                                shapes = shapes,
                                onClick = { pick { it.copy(audioFormat = format) } },
                            )
                        }
                    }
                },
            )
            RinuRowGroup(
                listOf(
                    { shapes ->
                        SwitchRow(
                            label = stringResource(R.string.download_for_every_download),
                            icon = RinuIcons.Bookmark,
                            shapes = shapes,
                            checked = forEveryDownload,
                            value = stringResource(R.string.download_for_every_download_off).takeIf { !forEveryDownload },
                        ) { forEveryDownload = it }
                    },
                    { shapes ->
                        RinuValueRow(
                            label = stringResource(R.string.download_option_format),
                            shapes = shapes,
                            icon = RinuIcons.Tune,
                            enabled = info?.formats?.isNotEmpty() == true,
                            onClick = { isPickingFormat = true },
                        )
                    },
                ),
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
    if (isPickingFormat && info != null) ExactFormatDialog(viewModel, info, onDismiss = { isPickingFormat = false })
}

/**
 * The videos's sounds - the one recorded first - one picked; a video's others, any added beside it as tracks of their own; and
 * whether every download keeps to the one recorded.
 */
@Composable
internal fun AudioTrackSheet(viewModel: DownloadViewModel, info: MediaInfo, onDismiss: () -> Unit) {
    val choices by viewModel.sheetChoices.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val remembered by viewModel.choices.collectAsStateWithLifecycle()
    var alwaysOriginal by remember { mutableStateOf(remembered.audioLanguage == null) }
    val tracks = info.audioTracks
    val chosen = info.audioLanguageFor(choices.audioLanguage)
    RinuBottomSheet(title = stringResource(R.string.download_audio_track), onDismissRequest = onDismiss) {
        PickerHint(pluralStringResource(R.plurals.download_audio_tracks, tracks.size, tracks.size))
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            RinuRowGroup(
                tracks.map<AudioTrack, RinuGroupRow> { track ->
                    { shapes ->
                        RadioRow(
                            label = languageName(track.language),
                            value = stringResource(track.kind.summaryRes),
                            selected = track.language == chosen,
                            shapes = shapes,
                            onClick = {
                                viewModel.onAudioTrackChange(track.language.takeUnless { track.kind == AudioTrackKind.ORIGINAL }, alwaysOriginal)
                                dismiss()
                            },
                        )
                    }
                },
            )
            val others = tracks.filter { it.language != chosen }
            if (choices.kind == DownloadKind.VIDEO && others.isNotEmpty()) {
                SectionLabel(stringResource(R.string.download_audio_more))
                RinuRowGroup(
                    others.map<AudioTrack, RinuGroupRow> { track ->
                        { shapes ->
                            val isAdded = track.language in options.audioLanguages
                            RinuValueRow(
                                label = languageName(track.language),
                                shapes = shapes,
                                value = stringResource(track.kind.summaryRes),
                                trailing = if (isAdded) ({ Icon(RinuIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }) else null,
                                onClick = { viewModel.onMoreAudioToggle(track.language) },
                            )
                        }
                    },
                )
            }
            RinuRowGroup(
                listOf(
                    { shapes ->
                        SwitchRow(
                            label = stringResource(R.string.download_track_always_original),
                            icon = RinuIcons.Verified,
                            shapes = shapes,
                            checked = alwaysOriginal,
                            value = stringResource(R.string.download_track_remembered),
                        ) {
                            alwaysOriginal = it
                            viewModel.onAudioTrackChange(choices.audioLanguage, it)
                        }
                    },
                ),
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

/**
 * The video's captions, any picked - those made by people, those made from the speech, those translated, each group under its
 * heading - added into the video or as files beside it, or, downloading them alone, just which; Done keeps the picks.
 */
@Composable
internal fun SubtitlesSheet(viewModel: DownloadViewModel, info: MediaInfo, onDismiss: () -> Unit) {
    val choices by viewModel.sheetChoices.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val groups = info.captionGroups
    // The services that can transcribe this very link - none where neither can, whatever keys are given.
    val transcribers = info.transcribersFor(preferences)
    var picked by remember { mutableStateOf(info.pickedCaptions(choices, options, preferences, transcribers.isNotEmpty())) }
    var asFile by remember { mutableStateOf(choices.subtitlesAsFile) }
    var isAddingLanguage by remember { mutableStateOf(false) }
    val translationSource = groups.translationSource ?: TRANSCRIBED_CAPTIONS.takeIf { transcribers.isNotEmpty() }
    fun pickRow(code: String, label: String, value: String? = null): RinuGroupRow = { shapes ->
        val isPicked = code in picked
        RinuValueRow(
            label = label,
            shapes = shapes,
            value = value,
            trailing = if (isPicked) ({ Icon(RinuIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }) else null,
            onClick = { picked = if (isPicked) picked - code else picked + code },
        )
    }
    RinuBottomSheet(title = stringResource(R.string.download_subtitles), onDismissRequest = onDismiss) {
        PickerHint(stringResource(R.string.download_subtitles_hint))
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            if (groups.made.isNotEmpty()) {
                SectionLabel(stringResource(R.string.download_subtitles_made))
                RinuRowGroup(groups.made.map { pickRow(it, languageName(it)) })
            }
            if (groups.spoken.isNotEmpty()) {
                SectionLabel(stringResource(R.string.download_subtitles_auto))
                val autoLabel = stringResource(R.string.download_subtitles_auto_language)
                RinuRowGroup(groups.spoken.map { pickRow(it, autoLabel.format(languageName(it))) })
            }
            // Translated by Rinu from the video's own - see CaptionTranslation - or, with none, from its speech transcribed.
            translationSource?.let { source ->
                SectionLabel(stringResource(R.string.download_subtitles_translated))
                val translatedFrom = if (source == TRANSCRIBED_CAPTIONS) {
                    stringResource(R.string.download_subtitles_translated_from_speech)
                } else {
                    stringResource(R.string.download_subtitles_translated_from, languageName(source))
                }
                val addLanguage: RinuGroupRow = { shapes ->
                    RinuValueRow(
                        label = stringResource(DesignR.string.action_add_language),
                        shapes = shapes,
                        icon = RinuIcons.Add,
                        onClick = { isAddingLanguage = true },
                    )
                }
                RinuRowGroup(
                    picked.filter { it != captionLanguageOf(it) }.map { code -> pickRow(code, languageName(captionLanguageOf(code)), translatedFrom) } + addLanguage,
                )
            }
            // Made from its speech by the user's own keys - see CaptionTranscription - or where to give one.
            SectionLabel(stringResource(R.string.download_subtitles_transcribed))
            RinuRowGroup(
                listOf(
                    if (transcribers.isNotEmpty()) {
                        val services = transcribers.map { it.title }
                        val by = services.getOrNull(1)?.let { stringResource(R.string.download_subtitles_transcribe_by_else, services[0], it) }
                            ?: stringResource(R.string.download_subtitles_transcribe_by, services[0])
                        pickRow(TRANSCRIBED_CAPTIONS, stringResource(R.string.download_subtitles_transcribe), by)
                    } else if (preferences.transcribes) {
                        // A key is given, but this link is none either service reads - said so, rather than offered to fail.
                        { shapes ->
                            RinuValueRow(
                                label = stringResource(R.string.download_subtitles_transcribe),
                                shapes = shapes,
                                value = stringResource(R.string.download_subtitles_transcribe_unavailable),
                                enabled = false,
                                trailing = null,
                                onClick = {},
                            )
                        }
                    } else {
                        { shapes ->
                            RinuValueRow(
                                label = stringResource(R.string.download_subtitles_transcribe),
                                shapes = shapes,
                                value = stringResource(R.string.download_subtitles_transcribe_needs_key),
                                onClick = {
                                    navigator.go(SubtitleSettingsScreen)
                                    dismiss()
                                },
                            )
                        }
                    },
                ),
            )
            if (choices.kind == DownloadKind.VIDEO) {
                SectionLabel(stringResource(R.string.download_subtitles_add))
                RinuConnectedChoice(
                    options = listOf(false, true),
                    selected = asFile,
                    onSelect = { asFile = it },
                    label = { stringResource(if (it) R.string.download_subtitles_as_file else R.string.download_subtitles_in_video) },
                    icon = { if (it) RinuIcons.Description else RinuIcons.Video },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(
                onClick = {
                    viewModel.onSubtitlesChange(picked, asFile)
                    dismiss()
                },
                shapes = buttonPressShapes(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(top = 16.dp),
            ) {
                Text(stringResource(DesignR.string.action_done))
            }
        }
    }
    val source = translationSource
    if (isAddingLanguage && source != null) {
        val pickedLanguages = picked.map(::captionLanguageOf)
        TranslateDialog(
            title = stringResource(DesignR.string.action_add_language),
            excluded = (pickedLanguages + captionLanguageOf(source)).toSet(),
            onTranslate = { language -> picked = picked + translatedCaptionCode(language, source) },
            onDismiss = { isAddingLanguage = false },
        )
    }
}

/**
 * The quality row's value: the quality it comes to - the one chosen, or the best the video has under it - a song's format, and
 * what it comes to, where that is known.
 */
@Composable
internal fun qualityValue(info: MediaInfo?, choices: DownloadChoices): String {
    val context = LocalContext.current
    val quality = info?.videoQualityFor(choices) ?: choices.videoQuality
    val label = stringResource(if (choices.kind == DownloadKind.VIDEO) quality.labelRes else choices.audioFormat.labelRes)
    val size = info?.estimatedSizeBytes(choices)?.let { Formatter.formatShortFileSize(context, it) }
    return listOfNotNull(label, size).joinToString(" · ")
}
