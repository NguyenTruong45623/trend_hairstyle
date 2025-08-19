package mfa.ai.trend_hairstyles.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TraditionalHistoryEntity::class], version = 1, exportSchema = false)
abstract class TraditionalDatabase: RoomDatabase() {
    abstract fun historyDao(): TraditionalHistoryDao
}
