package com.cyberguardian.app.di

import android.content.Context
import androidx.room.Room
import com.cyberguardian.app.data.local.dao.BullyingEventDao
import com.cyberguardian.app.data.local.database.CyberGuardianDatabase
import com.cyberguardian.app.data.remote.api.CloudLLMApi
import com.cyberguardian.app.data.repository.BullyingEventRepositoryImpl
import com.cyberguardian.app.data.repository.PreferencesRepositoryImpl
import com.cyberguardian.app.domain.repository.BullyingEventRepository
import com.cyberguardian.app.domain.repository.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CyberGuardianDatabase {
        return Room.databaseBuilder(
            context,
            CyberGuardianDatabase::class.java,
            "cyber_guardian_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideBullyingEventDao(database: CyberGuardianDatabase): BullyingEventDao {
        return database.bullyingEventDao()
    }

    @Provides
    @Singleton
    fun provideBullyingEventRepository(dao: BullyingEventDao): BullyingEventRepository {
        return BullyingEventRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(@ApplicationContext context: Context): PreferencesRepository {
        return PreferencesRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideCloudLLMApi(retrofit: Retrofit): CloudLLMApi {
        return retrofit.create(CloudLLMApi::class.java)
    }
}
