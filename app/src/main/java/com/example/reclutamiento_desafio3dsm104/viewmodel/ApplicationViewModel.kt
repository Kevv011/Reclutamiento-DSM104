package com.example.reclutamiento_desafio3dsm104.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.data.repository.JobRepository
import kotlinx.coroutines.launch

class ApplicationViewModel(private val repository: JobRepository) : ViewModel() {

    private val _myApplications = MutableLiveData<List<ApplicationEntity>>()
    val myApplications: LiveData<List<ApplicationEntity>> = _myApplications

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun fetchMyApplications(uid: String) {
        _loading.value = true
        viewModelScope.launch {
            try {
                val apps = repository.getApplicationsByCandidate(uid)
                _myApplications.value = apps
                _loading.value = false
            } catch (e: Exception) {
                _loading.value = false
                _myApplications.value = emptyList()
            }
        }
    }

    class Factory(private val repository: JobRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ApplicationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ApplicationViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
