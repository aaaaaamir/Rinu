package ir.music.rinu.amir.core.database.di

import android.content.Context
import androidx.room.Room
import ir.music.rinu.amir.core.database.MIGRATION_4_5
import ir.music.rinu.amir.core.database.MIGRATION_5_6
import ir.music.rinu.amir.core.database.MIGRATION_6_7
import ir.music.rinu.amir.core.database.MIGRATION_7_8
import ir.music.rinu.amir.core.database.MIGRATION_8_9
import ir.music.rinu.amir.core.database.MIGRATION_9_10
import ir.music.rinu.amir.core.database.MIGRATION_10_11
import ir.music.rinu.amir.core.database.MIGRATION_11_12
import ir.music.rinu.amir.core.database.MIGRATION_12_13
import ir.music.rinu.amir.core.database.MIGRATION_13_14
import ir.music.rinu.amir.core.database.MIGRATION_14_15
import ir.music.rinu.amir.core.database.MIGRATION_15_16
import ir.music.rinu.amir.core.database.MIGRATION_16_17
import ir.music.rinu.amir.core.database.MIGRATION_17_18
import ir.music.rinu.amir.core.database.MIGRATION_18_19
import ir.music.rinu.amir.core.database.MIGRATION_19_20
import ir.music.rinu.amir.core.database.MIGRATION_20_21
import ir.music.rinu.amir.core.database.MIGRATION_21_22
import ir.music.rinu.amir.core.database.MIGRATION_22_23
import ir.music.rinu.amir.core.database.MIGRATION_23_24
import ir.music.rinu.amir.core.database.MIGRATION_24_25
import ir.music.rinu.amir.core.database.MIGRATION_25_26
import ir.music.rinu.amir.core.database.MIGRATION_26_27
import ir.music.rinu.amir.core.database.MIGRATION_27_28
import ir.music.rinu.amir.core.database.MIGRATION_28_29
import ir.music.rinu.amir.core.database.MIGRATION_29_30
import ir.music.rinu.amir.core.database.MIGRATION_30_31
import ir.music.rinu.amir.core.database.MIGRATION_31_32
import ir.music.rinu.amir.core.database.MIGRATION_32_33
import ir.music.rinu.amir.core.database.MIGRATION_33_34
import ir.music.rinu.amir.core.database.MIGRATION_34_35
import ir.music.rinu.amir.core.database.MIGRATION_35_36
import ir.music.rinu.amir.core.database.MIGRATION_36_37
import ir.music.rinu.amir.core.database.MIGRATION_37_38
import ir.music.rinu.amir.core.database.MIGRATION_38_39
import ir.music.rinu.amir.core.database.MIGRATION_39_40
import ir.music.rinu.amir.core.database.MIGRATION_40_41
import ir.music.rinu.amir.core.database.MIGRATION_41_42
import ir.music.rinu.amir.core.database.MIGRATION_42_43
import ir.music.rinu.amir.core.database.MIGRATION_43_44
import ir.music.rinu.amir.core.database.MIGRATION_44_45
import ir.music.rinu.amir.core.database.SeedBuiltInPlaylists
import ir.music.rinu.amir.core.database.RinuDatabase
import ir.music.rinu.amir.core.database.dao.AddedDateDao
import ir.music.rinu.amir.core.database.dao.DownloadDao
import ir.music.rinu.amir.core.database.dao.FileYearDao
import ir.music.rinu.amir.core.database.dao.OnlineHeatmapDao
import ir.music.rinu.amir.core.database.dao.VideoBookmarkDao
import ir.music.rinu.amir.core.database.dao.WatchedVideoDao
import ir.music.rinu.amir.core.database.dao.VideoChapterDao
import ir.music.rinu.amir.core.database.dao.VideoExtrasDao
import ir.music.rinu.amir.core.database.dao.ReplayHeatmapDao
import ir.music.rinu.amir.core.database.dao.HeldLyricsDao
import ir.music.rinu.amir.core.database.dao.AlbumDao
import ir.music.rinu.amir.core.database.dao.ArrangementDao
import ir.music.rinu.amir.core.database.dao.ArtistDao
import ir.music.rinu.amir.core.database.dao.BackupDao
import ir.music.rinu.amir.core.database.dao.FavoriteCollectionDao
import ir.music.rinu.amir.core.database.dao.GenreDao
import ir.music.rinu.amir.core.database.dao.LyricsIndexDao
import ir.music.rinu.amir.core.database.dao.LyricsOffsetDao
import ir.music.rinu.amir.core.database.dao.MediaHashDao
import ir.music.rinu.amir.core.database.dao.PlayStatsDao
import ir.music.rinu.amir.core.database.dao.PlaylistDao
import ir.music.rinu.amir.core.database.dao.QueueItemDao
import ir.music.rinu.amir.core.database.dao.ResumePositionDao
import ir.music.rinu.amir.core.database.dao.TrackDao
import ir.music.rinu.amir.core.database.dao.TrackMoveDao
import ir.music.rinu.amir.core.database.dao.VideoSubtitleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideRinuDatabase(@ApplicationContext context: Context): RinuDatabase =
        Room.databaseBuilder(context, RinuDatabase::class.java, RinuDatabase.FILE_NAME)
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22, MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27, MIGRATION_27_28, MIGRATION_28_29, MIGRATION_29_30, MIGRATION_30_31, MIGRATION_31_32, MIGRATION_32_33, MIGRATION_33_34, MIGRATION_34_35, MIGRATION_35_36, MIGRATION_36_37, MIGRATION_37_38, MIGRATION_38_39, MIGRATION_39_40, MIGRATION_40_41, MIGRATION_41_42, MIGRATION_42_43, MIGRATION_43_44, MIGRATION_44_45)
            // Seeds Favorites on a fresh install; MIGRATION_4_5 does the same for an existing one.
            .addCallback(SeedBuiltInPlaylists)
            // Still a net for a version pair no migration covers. Real migrations take precedence
            // when they exist, so from v4 onward playlists and play counts survive an upgrade.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideTrackDao(database: RinuDatabase): TrackDao = database.trackDao()

    @Provides
    fun providePlaylistDao(database: RinuDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun providePlayStatsDao(database: RinuDatabase): PlayStatsDao = database.playStatsDao()

    @Provides
    fun provideAlbumDao(database: RinuDatabase): AlbumDao = database.albumDao()

    @Provides
    fun provideArtistDao(database: RinuDatabase): ArtistDao = database.artistDao()

    @Provides
    fun provideGenreDao(database: RinuDatabase): GenreDao = database.genreDao()

    @Provides
    fun provideQueueItemDao(database: RinuDatabase): QueueItemDao = database.queueItemDao()

    @Provides
    fun provideResumePositionDao(database: RinuDatabase): ResumePositionDao = database.resumePositionDao()

    @Provides
    fun provideArrangementDao(database: RinuDatabase): ArrangementDao = database.arrangementDao()

    @Provides
    fun provideFavoriteCollectionDao(database: RinuDatabase): FavoriteCollectionDao = database.favoriteCollectionDao()

    @Provides
    fun provideLyricsIndexDao(database: RinuDatabase): LyricsIndexDao = database.lyricsIndexDao()

    @Provides
    fun provideTrackMoveDao(database: RinuDatabase): TrackMoveDao = database.trackMoveDao()

    @Provides
    fun provideMediaHashDao(database: RinuDatabase): MediaHashDao = database.mediaHashDao()

    @Provides
    fun provideBackupDao(database: RinuDatabase): BackupDao = database.backupDao()

    @Provides
    fun provideVideoSubtitleDao(database: RinuDatabase): VideoSubtitleDao = database.videoSubtitleDao()

    @Provides
    fun provideAddedDateDao(database: RinuDatabase): AddedDateDao = database.addedDateDao()

    @Provides
    fun provideHeldLyricsDao(database: RinuDatabase): HeldLyricsDao = database.heldLyricsDao()

    @Provides
    fun provideFileYearDao(database: RinuDatabase): FileYearDao = database.fileYearDao()

    @Provides
    fun provideReplayHeatmapDao(database: RinuDatabase): ReplayHeatmapDao = database.replayHeatmapDao()

    @Provides
    fun provideDownloadDao(database: RinuDatabase): DownloadDao = database.downloadDao()

    @Provides
    fun provideOnlineHeatmapDao(database: RinuDatabase): OnlineHeatmapDao = database.onlineHeatmapDao()

    @Provides
    fun provideVideoChapterDao(database: RinuDatabase): VideoChapterDao = database.videoChapterDao()

    @Provides
    fun provideVideoExtrasDao(database: RinuDatabase): VideoExtrasDao = database.videoExtrasDao()

    @Provides
    fun provideVideoBookmarkDao(database: RinuDatabase): VideoBookmarkDao = database.videoBookmarkDao()

    @Provides
    fun provideLyricsOffsetDao(database: RinuDatabase): LyricsOffsetDao = database.lyricsOffsetDao()

    @Provides
    fun provideWatchedVideoDao(database: RinuDatabase): WatchedVideoDao = database.watchedVideoDao()
}
