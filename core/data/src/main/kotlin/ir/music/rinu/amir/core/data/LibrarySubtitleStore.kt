package ir.music.rinu.amir.core.data

import android.content.Context
import ir.music.rinu.amir.core.database.dao.VideoSubtitleDao
import ir.music.rinu.amir.core.database.entity.toDomain
import ir.music.rinu.amir.core.database.entity.toEntity
import ir.music.rinu.amir.core.model.VideoSubtitle
import ir.music.rinu.amir.core.model.VideoSubtitleStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** The library's videos' subtitles: what was chosen in its database, attached files in the app's own storage. */
@Singleton
class LibrarySubtitleStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: VideoSubtitleDao,
) : VideoSubtitleStore {

    override val directory: File get() = File(context.filesDir, "subtitles").apply { mkdirs() }

    override suspend fun read(videoId: Long): VideoSubtitle = dao.get(videoId)?.toDomain() ?: VideoSubtitle()

    override suspend fun write(videoId: Long, subtitle: VideoSubtitle) = dao.upsert(subtitle.toEntity(videoId))

    /** Lets go of everything kept for the videos [videoIds], which the user has deleted. */
    suspend fun forget(videoIds: Collection<Long>) {
        videoIds.chunked(MAX_BIND_ARGS).forEach { dao.deleteByIds(it) }
        videoIds.forEach(::deleteFiles)
    }

    private companion object {
        const val MAX_BIND_ARGS = 900
    }
}
