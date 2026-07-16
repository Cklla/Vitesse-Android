package com.openclassrooms.vitesse.data.repository

import com.openclassrooms.vitesse.data.local.database.CandidateDao
import com.openclassrooms.vitesse.data.remote.api.CurrencyApiService
import com.openclassrooms.vitesse.data.remote.dto.CurrencyResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CandidateRepositoryTest {

    private val dao = mockk<CandidateDao>()
    private val currencyApiService = mockk<CurrencyApiService>()

    private lateinit var repository: CandidateRepository

    @Before
    fun setup() {
        repository = CandidateRepository(dao, currencyApiService)
    }

    @Test
    fun getEurToGbpRate_retourne_le_taux_quand_lapi_repond() = runTest {
        // GIVEN : l'API renvoie une réponse contenant le taux GBP
        coEvery { currencyApiService.getEurRates() } returns CurrencyResponseDto(rates = mapOf("GBP" to 0.85))

        // WHEN : on demande le taux de conversion
        val rate = repository.getEurToGbpRate()

        // THEN : le taux GBP est bien récupéré
        assertEquals(0.85, rate)
    }

    @Test
    fun getEurToGbpRate_retourne_null_en_cas_derreur_reseau() = runTest {
        // GIVEN : l'appel à l'API échoue (pas de connexion par exemple)
        coEvery { currencyApiService.getEurRates() } throws RuntimeException("Pas de connexion")

        // WHEN : on demande la taux de conversion
        val rate = repository.getEurToGbpRate()

        // THEN : aucune exception ne remonte, le taux est simplement null
        assertNull(rate)
    }
}