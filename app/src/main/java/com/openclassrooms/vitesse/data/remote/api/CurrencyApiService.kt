package com.openclassrooms.vitesse.data.remote.api

import com.openclassrooms.vitesse.data.remote.dto.CurrencyResponseDto
import retrofit2.http.GET

interface CurrencyApiService {

    // Récupère les taux de conversion depuis l'euro (EUR) vers toutes les autres devises
    @GET("v6/latest/EUR")
    suspend fun getEurRates(): CurrencyResponseDto
}

