package ir.music.rinu.amir.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ir.music.rinu.amir.core.database.dao.AddedDateDao
import ir.music.rinu.amir.core.database.dao.FileYearDao
import ir.music.rinu.amir.core.database.dao.HeldLyricsDao
import ir.music.rinu.amir.core.database.dao.AlbumDao
import ir.music.rinu.amir.core.database.dao.ArrangementDao
import ir.music.rinu.amir.core.database.dao.ArtistDao
import ir.music.rinu.amir.core.database.dao.BackupDao
import ir.music.rinu.amir.core.database.dao.DownloadDao
import ir.music.rinu.amir.core.database.dao.FavoriteCollectionDao
import ir.music.rinu.amir.core.database.dao.GenreDao
import ir.music.rinu.amir.core.database.dao.LyricsIndexDao
import ir.music.rinu.amir.core.database.dao.LyricsOffsetDao
import ir.music.rinu.amir.core.database.dao.MediaHashDao
import ir.music.rinu.amir.core.database.dao.OnlineHeatmapDao
import ir.music.rinu.amir.core.database.dao.PlayStatsDao
import ir.music.rinu.amir.core.database.dao.PlaylistDao
import ir.music.rinu.amir.core.database.dao.QueueItemDao
import ir.music.rinu.amir.core.database.dao.ReplayHeatmapDao
import ir.music.rinu.amir.core.database.dao.ResumePositionDao
import ir.music.rinu.amir.core.database.dao.TrackDao
import ir.music.rinu.amir.core.database.dao.TrackMoveDao
import ir.music.rinu.amir.core.database.dao.VideoBookmarkDao
import ir.music.rinu.amir.core.database.dao.VideoChapterDao
import ir.music.rinu.amir.core.database.dao.VideoExtrasDao
import ir.music.rinu.amir.core.database.dao.VideoSubtitleDao
import ir.music.rinu.amir.core.database.dao.WatchedVideoDao
import ir.music.rinu.amir.core.database.entity.AddedDateEntity
import ir.music.rinu.amir.core.database.entity.FileYearEntity
import ir.music.rinu.amir.core.database.entity.HeldLyricsEntity
import ir.music.rinu.amir.core.database.entity.AlbumEntity
import ir.music.rinu.amir.core.database.entity.ArrangementEntity
import ir.music.rinu.amir.core.database.entity.ArtistEntity
import ir.music.rinu.amir.core.database.entity.DownloadCommandEntity
import ir.music.rinu.amir.core.database.entity.DownloadCommandShortcutEntity
import ir.music.rinu.amir.core.database.entity.DownloadEntity
import ir.music.rinu.amir.core.database.entity.DownloadWatchEntity
import ir.music.rinu.amir.core.database.entity.FavoriteCollectionEntity
import ir.music.rinu.amir.core.database.entity.GenreEntity
import ir.music.rinu.amir.core.database.entity.LyricsIndexEntity
import ir.music.rinu.amir.core.database.entity.LyricsOffsetEntity
import ir.music.rinu.amir.core.database.entity.MediaHashEntity
import ir.music.rinu.amir.core.database.entity.ListenEntity
import ir.music.rinu.amir.core.database.entity.OnlineHeatmapEntity
import ir.music.rinu.amir.core.database.entity.PlayStatsEntity
import ir.music.rinu.amir.core.database.entity.PlaylistEntity
import ir.music.rinu.amir.core.database.entity.PlaylistTrackEntity
import ir.music.rinu.amir.core.database.entity.QueueItemEntity
import ir.music.rinu.amir.core.database.entity.ReplayHeatmapEntity
import ir.music.rinu.amir.core.database.entity.ResumePositionEntity
import ir.music.rinu.amir.core.database.entity.TrackEntity
import ir.music.rinu.amir.core.database.entity.VideoBookmarkEntity
import ir.music.rinu.amir.core.database.entity.VideoChapterEntity
import ir.music.rinu.amir.core.database.entity.VideoExtraReadEntity
import ir.music.rinu.amir.core.database.entity.VideoSubtitleEntity
import ir.music.rinu.amir.core.database.entity.WatchedVideoEntity

@Database(
    entities = [
        TrackEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        GenreEntity::class,
        QueueItemEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        PlayStatsEntity::class,
        ResumePositionEntity::class,
        ArrangementEntity::class,
        FavoriteCollectionEntity::class,
        LyricsIndexEntity::class,
        MediaHashEntity::class,
        VideoSubtitleEntity::class,
        AddedDateEntity::class,
        HeldLyricsEntity::class,
        FileYearEntity::class,
        ReplayHeatmapEntity::class,
        DownloadEntity::class,
        OnlineHeatmapEntity::class,
        VideoChapterEntity::class,
        VideoExtraReadEntity::class,
        DownloadCommandEntity::class,
        DownloadCommandShortcutEntity::class,
        DownloadWatchEntity::class,
        VideoBookmarkEntity::class,
        WatchedVideoEntity::class,
        ListenEntity::class,
        LyricsOffsetEntity::class,
    ],
    version = 45,
    exportSchema = true,
)
@TypeConverters(CoverArtUrisConverter::class, ArtistIdsConverter::class)
abstract class RinuDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun genreDao(): GenreDao
    abstract fun queueItemDao(): QueueItemDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playStatsDao(): PlayStatsDao
    abstract fun resumePositionDao(): ResumePositionDao
    abstract fun arrangementDao(): ArrangementDao
    abstract fun favoriteCollectionDao(): FavoriteCollectionDao
    abstract fun lyricsIndexDao(): LyricsIndexDao
    abstract fun lyricsOffsetDao(): LyricsOffsetDao
    abstract fun trackMoveDao(): TrackMoveDao

    abstract fun mediaHashDao(): MediaHashDao
    abstract fun backupDao(): BackupDao
    abstract fun videoSubtitleDao(): VideoSubtitleDao
    abstract fun addedDateDao(): AddedDateDao
    abstract fun heldLyricsDao(): HeldLyricsDao
    abstract fun fileYearDao(): FileYearDao
    abstract fun replayHeatmapDao(): ReplayHeatmapDao
    abstract fun downloadDao(): DownloadDao
    abstract fun onlineHeatmapDao(): OnlineHeatmapDao
    abstract fun videoChapterDao(): VideoChapterDao
    abstract fun videoExtrasDao(): VideoExtrasDao
    abstract fun videoBookmarkDao(): VideoBookmarkDao
    abstract fun watchedVideoDao(): WatchedVideoDao

    companion object {
        const val FILE_NAME = "rinu.db"
    }
}
