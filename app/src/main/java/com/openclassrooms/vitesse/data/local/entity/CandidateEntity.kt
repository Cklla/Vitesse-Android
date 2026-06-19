package com.openclassrooms.vitesse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "candidate")
data class CandidateEntity(

    @PrimaryKey(autoGenerate = true)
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
