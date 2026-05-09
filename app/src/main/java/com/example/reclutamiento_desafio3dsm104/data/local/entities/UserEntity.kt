package com.example.reclutamiento_desafio3dsm104.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val yearsExperience: String? = null,
    val academicTitle: String? = null
)