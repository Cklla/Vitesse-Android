package com.openclassrooms.vitesse.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.openclassrooms.vitesse.data.local.entity.CandidateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CandidateDao {
    // Récupère tous les candidats, trié par nom (retourne un Flow)
    @Query("SELECT * FROM candidate ORDER BY lastName ASC")
    fun getAllCandidates(): Flow<List<CandidateEntity>>

    // Récupère uniquement les candidats favoris
    @Query("SELECT * FROM candidate WHERE isFavorite = 1 ORDER BY lastName ASC")
    fun getFavoriteCandidates(): Flow<List<CandidateEntity>>

    // Récupère un seul candidat par son id
    @Query("SELECT * FROM candidate WHERE id = :id")
    fun getCandidateById(id: Long): Flow<CandidateEntity?>

    // Insère un candidat (remplace en cas de conflit d'id)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandidate(candidate: CandidateEntity)

    // Met à jour un candidat existant
    @Update
    suspend fun updateCandidate(candidate: CandidateEntity)

    // Supprime un candidat
    @Delete
    suspend fun deleteCandidate(candidate: CandidateEntity)
}