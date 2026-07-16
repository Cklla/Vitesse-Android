package com.openclassrooms.vitesse.data.repository

import com.openclassrooms.vitesse.data.local.database.CandidateDao
import com.openclassrooms.vitesse.data.local.entity.CandidateEntity
import com.openclassrooms.vitesse.data.remote.api.CurrencyApiService
import com.openclassrooms.vitesse.domain.model.Candidate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CandidateRepository(
    private val candidateDao: CandidateDao,
    private val currencyApiService: CurrencyApiService
) {
    // Convertit une CandidateEntity en Candidate (modèle métier)
    private fun CandidateEntity.toCandidate() = Candidate(
        id = id,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        dateOfBirth = dateOfBirth,
        salaryExpectation = salaryExpectation,
        notes = notes,
        photoUri = photoUri,
        isFavorite = isFavorite
    )

    // Convertit un Candidate en CandidateEntity (pour le BDD)
    private fun Candidate.toEntity() = CandidateEntity(
        id = id,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        dateOfBirth = dateOfBirth,
        salaryExpectation = salaryExpectation,
        notes = notes,
        photoUri = photoUri,
        isFavorite = isFavorite
    )

    fun getAllCandidates(): Flow<List<Candidate>> =
        candidateDao.getAllCandidates().map { list -> list.map { it.toCandidate() } }

    fun getFavoriteCandidates(): Flow<List<Candidate>> =
        candidateDao.getFavoriteCandidates().map { list -> list.map { it.toCandidate() } }

    fun getCandidateById(id: Long): Flow<Candidate?> =
        candidateDao.getCandidateById(id).map { it?.toCandidate() }

    suspend fun insertCandidate(candidate: Candidate) =
        candidateDao.insertCandidate(candidate.toEntity())

    suspend fun updateCandidate(candidate: Candidate) =
        candidateDao.updateCandidate(candidate.toEntity())

    suspend fun deleteCandidate(candidate: Candidate) =
        candidateDao.deleteCandidate(candidate.toEntity())

    // Récupère le taux de conversion EUR -> GPB depuis l'API
    suspend fun getEurToGbpRate(): Double? {
        return try {
            val response = currencyApiService.getEurRates()
            response.rates["GBP"]
        } catch (e: Exception) {
            null
        }
    }
}