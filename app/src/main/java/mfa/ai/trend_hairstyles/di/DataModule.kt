package mfa.ai.trend_hairstyles.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import mfa.ai.trend_hairstyles.data.TraditionalDatabase
import mfa.ai.trend_hairstyles.data.remote.AiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDataStorePreference(
        @ApplicationContext applicationContext: Context
    ) : DataStore<Preferences> {
        return applicationContext.dataStore
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext applicationContext: Context,
    ): TraditionalDatabase {
        return  Room.databaseBuilder(
            applicationContext,
            TraditionalDatabase::class.java,
            "shrimp-database"
        )
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration(dropAllTables = true)
            .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideExampleDao(database: TraditionalDatabase) = database.historyDao()

    @Provides
    @Singleton
    fun provideRetrofit(): AiService {
        val interceptor = HttpLoggingInterceptor()
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        val client: OkHttpClient = OkHttpClient.Builder().addInterceptor(interceptor).build()

        return  Retrofit.Builder().baseUrl("https://generativelanguage.googleapis.com/v1beta/models/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AiService::class.java)

    }
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()

    }

}