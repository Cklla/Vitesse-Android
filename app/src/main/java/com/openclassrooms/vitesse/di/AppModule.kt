package com.openclassrooms.vitesse.di

import android.content.Context
import androidx.room.Room
import com.openclassrooms.vitesse.data.local.database.AppDatabase
import com.openclassrooms.vitesse.data.local.database.CandidateDao
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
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
    fun provideCandidateRepository(dao: CandidateDao): CandidateRepository {
        return CandidateRepository(dao)
    }
}