package ir.music.rinu.amir.feature.feedback

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.music.rinu.amir.core.navigation.Screen

/**
 * Feedback is unavailable for now: no contact channel is configured yet, so the page is intentionally left empty.
 * [crash] is still accepted so a crash report can open this screen; it is simply not shown or sent anywhere yet.
 * Restore the previous implementation from git history when a contact channel is added.
 */
data class FeedbackScreen(val crash: String? = null) : Screen {
    override val titleRes: Int get() = R.string.feedback_title

    @Composable
    override fun Content() {
        // Intentionally empty for now - no email or other contact method is offered.
        Box(Modifier.fillMaxSize())
    }
}
