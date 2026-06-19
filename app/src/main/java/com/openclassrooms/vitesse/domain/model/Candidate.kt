package com.openclassrooms.vitesse.domain.model

// Modèle métier utilisé par l'UI et les ViewModels
data class Candidate(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val phone: String? = null,
    val email: String? = null,
    val dateOfBirth: Long? = null,
    val salaryExpectation: Int? = null,
    val notes: String? = null,
    val photoUri: String? = null,
    val isFavorite: Boolean = false
)
