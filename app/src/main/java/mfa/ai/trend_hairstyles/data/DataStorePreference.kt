package mfa.ai.trend_hairstyles.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject


interface DataStorePreferenceRepository {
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

class DataStorePreferenceSource @Inject constructor(
    private val dataStorePreference: DataStore<Preferences>
) : DataStorePreferenceRepository{
    override suspend fun setTotalCountGenerator(number: Int) {
        dataStorePreference.edit {
            it[KEY_TOTAL_COUNT] = number
        }
    }

    override fun getTotalCountGenerator(): Flow<Int> {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map {
                it[KEY_TOTAL_COUNT] ?: 4
            }
    }

    override suspend fun setUsedKeyGenerator(key: String) {
        dataStorePreference.edit {
            it[KEY_USED_GENERATOR] = key
        }
    }

    override suspend fun getUsedKeyGenerator(): String {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_USED_GENERATOR] ?: "" }
            .firstOrNull() ?: ""
    }

    override suspend fun setNextKeyGenerator(key: String) {
        dataStorePreference.edit {
            it[KEY_NEXT_GENERATOR] = key
        }
    }

    override suspend fun getNextKeyGenerator(): Flow<String> {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_NEXT_GENERATOR] ?: "" }
    }

    override suspend fun setIsOnboardingCompleted(isCompleted: Boolean) {
        dataStorePreference.edit {
            it[KEY_ONBOADRING_COMPLETED] = isCompleted
        }
    }

    override suspend fun getIsOnboardingCompleted(): Flow<Boolean> {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_ONBOADRING_COMPLETED] ?: false }
    }

    override suspend fun setTemplate(template: Int) {
        dataStorePreference.edit {
            it[KEY_TEMPLATE] = template.toString()
        }
    }

    override suspend fun getTemplate(): Flow<Int> {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_TEMPLATE]?.toInt() ?: 0 }
    }

    override suspend fun setIsSyncToday(date: String) {
        dataStorePreference.edit {
            it[KEY_IS_SYNC_TODAY] = date
        }
    }

    override suspend fun isSyncToday(): String {
        return dataStorePreference.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_IS_SYNC_TODAY] ?: "" }
            .firstOrNull() ?: ""
    }

    private companion object {
        val KEY_TOTAL_COUNT = intPreferencesKey("number_generator")
        val KEY_USED_GENERATOR = stringPreferencesKey("used_key_generator")
        val KEY_NEXT_GENERATOR = stringPreferencesKey("next_key_generator")
        val KEY_ONBOADRING_COMPLETED = booleanPreferencesKey("is_no_onboarding")
        val KEY_IS_SYNC_TODAY = stringPreferencesKey("sync_today_string")
        val KEY_TEMPLATE = stringPreferencesKey("template")
    }
}