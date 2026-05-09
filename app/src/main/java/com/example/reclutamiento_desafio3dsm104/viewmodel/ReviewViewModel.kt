package com.example.reclutamiento_desafio3dsm104.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.reclutamiento_desafio3dsm104.data.local.dao.ApplicationDao
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import kotlinx.coroutines.launch

class ReviewViewModel(private val applicationDao: ApplicationDao) : ViewModel() {

    private val _applications = MutableLiveData<List<ApplicationEntity>>()
    val applications: LiveData<List<ApplicationEntity>> = _applications

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _actionResult = MutableLiveData<Result<Unit>>()
    val actionResult: LiveData<Result<Unit>> = _actionResult

    fun fetchAllApplications() {
        _loading.value = true
        viewModelScope.launch {
            try {
                _applications.value = applicationDao.getAllApplications()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateStatus(application: ApplicationEntity, newStatus: String, observations: String) {
        viewModelScope.launch {
            try {
                val updatedApp = application.copy(status = newStatus, observations = observations)
                applicationDao.updateApplication(updatedApp)
                _actionResult.value = Result.success(Unit)
                fetchAllApplications() // Refresh list
            } catch (e: Exception) {
                _actionResult.value = Result.failure(e)
            }
        }
    }

    class Factory(private val applicationDao: ApplicationDao) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ReviewViewModel(applicationDao) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
