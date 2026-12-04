@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package ir.music.rinu.amir.feature.player.style

import ir.music.rinu.amir.feature.player.PlayerBarEdgeGap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.music.rinu.amir.core.designsystem.icon.RinuIcons
import ir.music.rinu.amir.core.designsystem.player.PlayerBarButton
import ir.music.rinu.amir.core.designsystem.player.PlayerButtonGroup
import ir.music.rinu.amir.core.designsystem.player.formatPlaybackTime
import ir.music.rinu.amir.core.designsystem.player.playerButton
import ir.music.rinu.amir.core.designsystem.player.playerTextButton
import ir.music.rinu.amir.feature.player.PlayerBarButtonSize
import ir.music.rinu.amir.feature.player.PlayerHorizontalPadding
import ir.music.rinu.amir.feature.player.R
import ir.music.rinu.amir.feature.player.background.PlayerColors

/**
 * The default player's bottom row, which the queue sheet is dragged up by: the queue at its start, and the sleep timer and
 * the lyrics - on while they are open - together at its end. The sleep timer says the time it has left while it runs.
 */
@Composable
internal fun DefaultQueueBar(
    colors: PlayerColors,
    isLyricsOpen: Boolean,
    sleepTimerEnabled: Boolean,
    sleepTimerTimeLeft: Long,
    onToggleLyrics: () -> Unit,
    onExpandQueue: () -> Unit,
    onSleepTimerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The bar's buttons are their own touch targets: Material would otherwise pad each out past the row's keyline.
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides PlayerBarButtonSize) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = PlayerHorizontalPadding, vertical = PlayerBarEdgeGap)
                    .height(PlayerBarButtonSize),
        ) {
            PlayerBarButton(RinuIcons.QueueMusic, stringResource(R.string.player_queue), colors.content, onExpandQueue)
            Spacer(Modifier.weight(1f))
            val sleepTimerLabel = stringResource(R.string.player_sleep_timer)
            val lyricsLabel = stringResource(R.string.player_lyrics)
            PlayerButtonGroup {
                // Running, the time it has left in its button's place, on - tapped, it stops.
                if (sleepTimerEnabled) {
                    playerTextButton(formatPlaybackTime(sleepTimerTimeLeft), sleepTimerLabel, colors.content, checked = true, onClick = onSleepTimerClick)
                } else {
                    playerButton(RinuIcons.Bedtime, sleepTimerLabel, colors.content, onSleepTimerClick)
                }
                playerButton(RinuIcons.Lyrics, lyricsLabel, colors.content, onToggleLyrics, checked = isLyricsOpen)
            }
        }
    }
}
