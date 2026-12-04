package ir.music.rinu.amir.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import ir.music.rinu.amir.core.database.entity.OnlineHeatmapEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OnlineHeatmapDao {

    @Query("SELECT * FROM online_heatmaps WHERE trackId = :trackId")
    fun observe(trackId: Long): Flow<OnlineHeatmapEntity?>
}
