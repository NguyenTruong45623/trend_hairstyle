package mfa.ai.trend_hairstyles.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TraditionalHistoryDao {
    @Query("SELECT * FROM history ORDER BY id DESC")
    fun getAll(): Flow<List<TraditionalHistoryEntity>>

    @Query("SELECT * FROM history ORDER BY id DESC LIMIT 1")
    fun getLastedImage(): TraditionalHistoryEntity

    @Query("SELECT * FROM history WHERE id = :id")
    fun getImage(id: Int): TraditionalHistoryEntity

    @Insert
    fun insert(detectHistoryEntity: TraditionalHistoryEntity)

    @Delete
    fun delete(detectHistoryEntity: TraditionalHistoryEntity)
}