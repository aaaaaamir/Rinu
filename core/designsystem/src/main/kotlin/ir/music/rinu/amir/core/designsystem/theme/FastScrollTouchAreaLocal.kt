package ir.music.rinu.amir.core.designsystem.theme

import androidx.compose.runtime.compositionLocalOf
import ir.music.rinu.amir.core.model.FastScrollTouchArea
import kotlinx.coroutines.flow.StateFlow

/** The [FastScrollTouchArea] every fast scroller below [RinuTheme] grabs its thumb with. */
val LocalFastScrollTouchArea = compositionLocalOf<FastScrollTouchArea> {
    error("No FastScrollTouchArea provided: fast scrollers must be drawn inside RinuTheme")
}

/**
 * The app's current [FastScrollTouchArea], for whichever activity themes itself.
 *
 * The setting is stored in `:core:datastore`, which this module cannot see, so the app hands it over -
 * the same split as [AppCoverStyle].
 */
interface AppFastScrollTouchArea {
    val touchArea: StateFlow<FastScrollTouchArea>
}
