package ir.music.rinu.amir.feature.download

import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.music.rinu.amir.core.designsystem.RinuActivity
import ir.music.rinu.amir.core.designsystem.component.toast
import ir.music.rinu.amir.core.designsystem.theme.AppCoverStyle
import ir.music.rinu.amir.core.designsystem.theme.AppFastScrollTouchArea
import ir.music.rinu.amir.core.designsystem.theme.AppTheme
import ir.music.rinu.amir.core.designsystem.theme.RinuTheme
import ir.music.rinu.amir.core.navigation.IntentNavigator
import ir.music.rinu.amir.core.navigation.LocalNavigator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * "Quick download" in the share sheet - Seal's: the link shared is read in the download sheet, laid over the app it was
 * shared from - Rinu itself never opens - downloaded from there as it is chosen, and the sheet gone with it. Whatever the
 * sheet opens - signing in, say - opens in Rinu as it would from the download screen.
 */
@AndroidEntryPoint
class QuickDownloadActivity : RinuActivity() {

    /** The same process-wide theme, cover style and fast scroll as every other window, so the sheet is drawn as Rinu's are. */
    @Inject lateinit var appTheme: AppTheme
    @Inject lateinit var appCoverStyle: AppCoverStyle
    @Inject lateinit var appFastScrollTouchArea: AppFastScrollTouchArea

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val link = linkIn(intent.getStringExtra(Intent.EXTRA_TEXT))
        if (link == null) {
            toast(R.string.download_no_link)
            finish()
            return
        }
        holdFirstFrameUntil(appTheme::awaitReady)
        setRinuContent {
            val themeConfig by appTheme.config.collectAsStateWithLifecycle()
            val coverStyle by appCoverStyle.style.collectAsStateWithLifecycle()
            val fastScrollTouchArea by appFastScrollTouchArea.touchArea.collectAsStateWithLifecycle()
            RinuTheme(config = themeConfig, coverStyle = coverStyle, fastScrollTouchArea = fastScrollTouchArea) {
                val viewModel: DownloadViewModel = hiltViewModel()
                val linkSheet by viewModel.linkSheet.collectAsStateWithLifecycle()
                val navigator = remember { IntentNavigator(this, currentScreen = null) }
                // Opened once - a window recreated keeps the sheet its view model holds - and gone once the sheet is.
                LaunchedEffect(viewModel) {
                    if (savedInstanceState == null) viewModel.open(link)
                    viewModel.linkSheet.first { it == null }
                    finish()
                }
                CompositionLocalProvider(LocalNavigator provides navigator) {
                    linkSheet?.let { LinkSheet(it, viewModel) }
                }
            }
        }
    }
}
