package com.example.reclutamiento_desafio3dsm104.data.remote.api

import com.example.reclutamiento_desafio3dsm104.data.remote.models.JobResponse
import retrofit2.http.GET

interface JobApiService {
    @GET("jobs")
    suspend fun getJobs(): List<JobResponse>
}
