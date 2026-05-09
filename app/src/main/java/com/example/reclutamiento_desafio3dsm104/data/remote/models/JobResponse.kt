package com.example.reclutamiento_desafio3dsm104.data.remote.models

import com.google.gson.annotations.SerializedName

data class JobResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("puesto") val title: String,
    @SerializedName("empresa") val company: String,
    @SerializedName("descripcion") val description: String,
    @SerializedName("salario") val salary: Int,
    @SerializedName("location") val location: String? = "Remoto",
    @SerializedName("type") val type: String? = "Tiempo Completo",
    @SerializedName("createdAt") val createdAt: String? = null
)
