package com.openclassrooms.vitesse.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.openclassrooms.vitesse.data.local.entity.CandidateEntity

// Déclare la BDD avec la liste des tables et le numéro de version
@Database(entities = [CandidateEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Room génère l'implémentation de cette fonction automatiquement
    abstract fun candidateDao(): CandidateDao
}