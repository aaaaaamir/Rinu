package ir.music.rinu.amir.feature.backup

import android.content.Context
import ir.music.rinu.amir.core.common.permission.AppPermission
import ir.music.rinu.amir.core.designsystem.component.toast

/**
 * Whether a restore can go ahead. It finds the backup's songs and videos through storage: without access it finds none,
 * and their places in playlists, history and the rest are left behind for good. Where access is missing, says so and
 * opens where it is given.
 */
fun Context.hasRestoreAccess(): Boolean {
    if (AppPermission.STORAGE.isGranted(this)) return true
    toast(R.string.restore_file_access_needed)
    startActivity(AppPermission.STORAGE.settingsIntent(this))
    return false
}
