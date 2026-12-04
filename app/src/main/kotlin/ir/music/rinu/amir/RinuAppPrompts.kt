package ir.music.rinu.amir

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.common.di.ApplicationScope
import ir.music.rinu.amir.core.datastore.TipSettings
import ir.music.rinu.amir.core.datastore.UpdateSettings
import ir.music.rinu.amir.core.designsystem.component.tip.TipCoach
import ir.music.rinu.amir.core.navigation.AppPrompts
import ir.music.rinu.amir.feature.feedback.CrashReportPrompt
import ir.music.rinu.amir.feature.feedback.CrashReports
import ir.music.rinu.amir.feature.update.ui.UpdateGate
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The prompts every activity raises: an update found, while its prompt is turned on, the offer to report a crash, and the
 * tips - which wait for the others, as they wait for anything else over the window.
 */
class RinuAppPrompts @Inject constructor(
    private val updateSettings: UpdateSettings,
    private val crashReports: CrashReports,
    private val tipSettings: TipSettings,
    @ApplicationScope private val scope: CoroutineScope,
) : AppPrompts {

    @Composable
    override fun Content() {
        val isUpdateAutoPromptEnabled by remember { updateSettings.autoPrompt.flow }
            .collectAsStateWithLifecycle(updateSettings.autoPrompt.value)
        UpdateGate(isAutoPromptEnabled = isUpdateAutoPromptEnabled)
        CrashReportPrompt(crashReports)
        val areTipsOn by remember { tipSettings.isOn.flow }.collectAsStateWithLifecycle(tipSettings.isOn.value)
        val seenTips by remember { tipSettings.seen.flow }.collectAsStateWithLifecycle(tipSettings.seen.value)
        TipCoach(isOn = areTipsOn, seen = seenTips, onSeen = { tip -> scope.launch { tipSettings.markSeen(tip.name) } })
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppPromptsModule {
    @Binds
    abstract fun bindAppPrompts(prompts: RinuAppPrompts): AppPrompts
}
