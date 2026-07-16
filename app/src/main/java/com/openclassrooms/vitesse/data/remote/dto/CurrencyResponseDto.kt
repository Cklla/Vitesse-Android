package com.openclassrooms.vitesse.data.remote.dto


// Représente la réponse JSON de l'API open.er-api.com
// On ne garde que le champ "rates", les autres champs du JSON sont ignorés
data class CurrencyResponseDto(
    val rates: Map<String, Double>
)
