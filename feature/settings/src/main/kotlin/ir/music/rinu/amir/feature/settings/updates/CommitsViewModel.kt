package ir.music.rinu.amir.feature.settings.updates

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.music.rinu.amir.core.common.network.NetworkMonitor
import ir.music.rinu.amir.feature.settings.remote.RemoteList
import ir.music.rinu.amir.feature.update.github.Commit
import ir.music.rinu.amir.feature.update.github.Commits
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The development branch's recent commits - see [RemoteList]. */
@HiltViewModel
class CommitsViewModel @Inject constructor(
    @ApplicationContext context: Context,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    val commits: RemoteList<Commit> = RemoteList(
        scope = viewModelScope,
        networkMonitor = networkMonitor,
        cached = { Commits.cached(context) },
        fetch = { force -> Commits.recent(context, force) },
    )
}
