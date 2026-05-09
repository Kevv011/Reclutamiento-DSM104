package com.example.reclutamiento_desafio3dsm104.data.repository

import com.example.reclutamiento_desafio3dsm104.data.local.dao.ApplicationDao
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.data.remote.api.JobApiService
import com.example.reclutamiento_desafio3dsm104.data.remote.models.JobResponse

class JobRepository(
    private val apiService: JobApiService,
    private val applicationDao: ApplicationDao
) {
    suspend fun getJobs(): List<JobResponse> {
        return apiService.getJobs()
    }

    suspend fun applyToJob(application: ApplicationEntity): Long {
        return applicationDao.insertApplication(application)
    }

    suspend fun checkDuplicateApplication(uid: String, jobId: String): Boolean {
        return applicationDao.hasAlreadyApplied(uid, jobId)
    }

    suspend fun getApplicationsByCandidate(uid: String): List<ApplicationEntity> {
        return applicationDao.getApplicationsByCandidate(uid)
    }
}
