package mfa.ai.trend_hairstyles.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface TraditionalRepository {

    suspend fun saveHistory(detectHistoryEntity: TraditionalHistoryEntity)
    suspend fun getAllHistory() : Flow<List<TraditionalHistoryEntity>>

    suspend fun getLastedHistory() : TraditionalHistoryEntity
    suspend fun deleteHistory(detectHistoryEntity: TraditionalHistoryEntity)
    suspend fun getHistory(id: Int) : TraditionalHistoryEntity

    suspend fun setTotalCountGenerator(number: Int)
    fun getTotalCountGenerator() : Flow<Int>

    suspend fun setUsedKeyGenerator(key: String)
    suspend fun getUsedKeyGenerator() : String

    suspend fun setNextKeyGenerator(key: String)
    suspend fun getNextKeyGenerator() : Flow<String>

    suspend fun setIsOnboardingCompleted(isCompleted: Boolean)
    suspend fun getIsOnboardingCompleted() : Flow<Boolean>

    suspend fun setTemplate(template: Int)
    suspend fun getTemplate() : Flow<Int>

    suspend fun setIsSyncToday(date: String)
    suspend fun isSyncToday(): String
}

class TraditionalRepositoryImpl  @Inject constructor(val historyDao: TraditionalHistoryDao, val dataStorePreferenceRepository: DataStorePreferenceRepository) : TraditionalRepository {
    override suspend fun saveHistory(detectHistoryEntity: TraditionalHistoryEntity) {
        historyDao.insert(detectHistoryEntity)
    }

    override suspend fun getAllHistory(): Flow<List<TraditionalHistoryEntity>> {
        return  historyDao.getAll()
    }

    override suspend fun getLastedHistory(): TraditionalHistoryEntity {
        return historyDao.getLastedImage()
    }

    override suspend fun deleteHistory(detectHistoryEntity: TraditionalHistoryEntity) {
        historyDao.delete(detectHistoryEntity)
    }

    override suspend fun getHistory(id: Int): TraditionalHistoryEntity {
        return historyDao.getImage(id)
    }

    override suspend fun setTotalCountGenerator(number: Int) {
        dataStorePreferenceRepository.setTotalCountGenerator(number)
    }

    override fun getTotalCountGenerator(): Flow<Int> {
        return  dataStorePreferenceRepository.getTotalCountGenerator()
    }

    override suspend fun setUsedKeyGenerator(key: String) {
        dataStorePreferenceRepository.setUsedKeyGenerator(key)
    }

    override suspend fun getUsedKeyGenerator(): String {
        return dataStorePreferenceRepository.getUsedKeyGenerator()
    }

    override suspend fun setNextKeyGenerator(key: String) {
        dataStorePreferenceRepository.setNextKeyGenerator(key)
    }

    override suspend fun getNextKeyGenerator(): Flow<String> {
        return dataStorePreferenceRepository.getNextKeyGenerator()
    }

    override suspend fun setIsOnboardingCompleted(isCompleted: Boolean) {
        dataStorePreferenceRepository.setIsOnboardingCompleted(isCompleted)
    }

    override suspend fun getIsOnboardingCompleted(): Flow<Boolean> {
        return dataStorePreferenceRepository.getIsOnboardingCompleted()
    }

    override suspend fun setTemplate(template: Int) {
        dataStorePreferenceRepository.setTemplate(template)
    }

    override suspend fun getTemplate(): Flow<Int> {
        return dataStorePreferenceRepository.getTemplate()
    }

    override suspend fun setIsSyncToday(date: String) {
        dataStorePreferenceRepository.setIsSyncToday(date)
    }

    override suspend fun isSyncToday(): String {
        return dataStorePreferenceRepository.isSyncToday()
    }

}