package com.example.reclutamiento_desafio3dsm104.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val candidateUid: String,
    val candidateEmail: String,
    val jobId: String,
    val jobTitle: String,
    val company: String,
    val status: String = "Pendiente", // Pendiente, Aprobada, Rechazada
    val applicationDate: Long = System.currentTimeMillis(),
    val observations: String? = null
)
