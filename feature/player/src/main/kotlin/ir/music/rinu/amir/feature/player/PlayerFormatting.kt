package ir.music.rinu.amir.feature.player

import android.view.HapticFeedbackConstants
import android.view.View
import ir.music.rinu.amir.core.designsystem.effect.performRinuHaptic

/** The light tick ArchiveTune's player controls answer a press with. */
@Suppress("DEPRECATION")
internal fun View.performContextClick() {
    performRinuHaptic(HapticFeedbackConstants.CONTEXT_CLICK, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING)
}
