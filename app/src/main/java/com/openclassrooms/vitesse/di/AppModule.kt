package com.openclassrooms.vitesse.di

import android.content.Context
import androidx.room.Room
import com.openclassrooms.vitesse.data.local.database.AppDatabase
import com.openclassrooms.vitesse.data.local.database.CandidateDao
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import com.openclassrooms.vitesse.data.remote.api.CurrencyApiService
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

// @Module indique à Hilt que ce fichier contient des recettes de fabrication
@Module
// @InstallIn dit à Hilt que ces recettes sont dispo pendant toute la vie de l'app
@InstallIn(SingletonComponent::class)
object AppModule {

    // @Provides dit à Hilt comment fabriquer un AppDatabase
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "vitesse_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCandidateDao(database: AppDatabase): CandidateDao {
        return database.candidateDao()
    }

    @Provides
    @Singleton
    fun provideCandidateRepository(
        dao: CandidateDao,
        currencyApiService: CurrencyApiService
    ): CandidateRepository {
        return CandidateRepository(dao, currencyApiService)
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideCurrencyApiService(retrofit: Retrofit): CurrencyApiService {
        return retrofit.create(CurrencyApiService::class.java)
    }
}