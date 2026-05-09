package com.example.reclutamiento_desafio3dsm104.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.data.remote.models.JobResponse
import com.example.reclutamiento_desafio3dsm104.data.repository.JobRepository
import kotlinx.coroutines.launch

class JobViewModel(private val repository: JobRepository) : ViewModel() {

    private val _jobs = MutableLiveData<List<JobResponse>>()
    val jobs: LiveData<List<JobResponse>> = _jobs

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _applicationResult = MutableLiveData<Result<Long>>()
    val applicationResult: LiveData<Result<Long>> = _applicationResult

    private val _appliedJobIds = MutableLiveData<Set<String>>(emptySet())
    val appliedJobIds: LiveData<Set<String>> = _appliedJobIds

    fun fetchJobs() {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val response = repository.getJobs()
                _jobs.value = response
                _loading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
                _loading.value = false
            }
        }
    }

    fun fetchAppliedJobs(uid: String) {
        viewModelScope.launch {
            try {
                val apps = repository.getApplicationsByCandidate(uid)
                _appliedJobIds.value = apps.map { it.jobId }.toSet()
            } catch (e: Exception) {
                _appliedJobIds.value = emptySet()
            }
        }
    }

    fun applyToJob(uid: String, email: String, job: JobResponse) {
        viewModelScope.launch {
            try {
                val isDuplicate = repository.checkDuplicateApplication(uid, job.id.toString())
                if (isDuplicate) {
                    _applicationResult.value = Result.failure(Exception("You have already applied for this position"))
                    return@launch
                }

                val application = ApplicationEntity(
                    candidateUid = uid,
                    candidateEmail = email,
                    jobId = job.id.toString(),
                    jobTitle = job.title,
                    company = job.company
                )
                val id = repository.applyToJob(application)
                _applicationResult.value = Result.success(id)
                
                // Update applied IDs locally
                val currentIds = _appliedJobIds.value.orEmpty().toMutableSet()
                currentIds.add(job.id.toString())
                _appliedJobIds.value = currentIds
            } catch (e: Exception) {
                _applicationResult.value = Result.failure(e)
            }
        }
    }

    class Factory(private val repository: JobRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JobViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return JobViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
