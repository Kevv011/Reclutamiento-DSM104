package com.example.reclutamiento_desafio3dsm104.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.reclutamiento_desafio3dsm104.R
import com.example.reclutamiento_desafio3dsm104.data.local.database.AppDatabase
import com.example.reclutamiento_desafio3dsm104.data.local.entities.UserEntity
import com.example.reclutamiento_desafio3dsm104.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AuthRepository
    
    private val _currentUser = MutableLiveData<FirebaseUser?>()
    val currentUser: LiveData<FirebaseUser?> = _currentUser

    private val _userProfile = MutableLiveData<UserEntity?>()
    val userProfile: LiveData<UserEntity?> = _userProfile

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        repository = AuthRepository(userDao = userDao)
        _currentUser.value = repository.getCurrentUser()
        
        _currentUser.value?.let {
            viewModelScope.launch {
                fetchUserProfile(it.uid)
            }
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    private suspend fun fetchUserProfile(uid: String) {
        val profile = repository.getUserProfile(uid)
        if (profile == null) {
            val firebaseUser = repository.getCurrentUser()
            if (firebaseUser != null && firebaseUser.uid == uid) {
                val defaultProfile = UserEntity(
                    uid = uid,
                    name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "Usuario",
                    email = firebaseUser.email ?: "",
                    role = "Candidato"
                )
                repository.saveUserProfile(defaultProfile)
                _userProfile.value = defaultProfile
            } else {
                _userProfile.value = null
            }
        } else {
            _userProfile.value = profile
        }
    }

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = repository.signIn(email, password)
                result?.user?.let {
                    _currentUser.value = it
                    fetchUserProfile(it.uid)
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val context = getApplication<Application>().applicationContext
                _authState.value = AuthState.Error(e.message ?: context.getString(R.string.login_failed))
            }
        }
    }

    fun register(email: String, password: String, role: String, name: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = repository.signUp(email, password)
                result?.user?.let { user ->
                    val profile = UserEntity(uid = user.uid, name = name, email = email, role = role)
                    repository.saveUserProfile(profile)
                    _currentUser.value = user
                    _userProfile.value = profile
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val context = getApplication<Application>().applicationContext
                _authState.value = AuthState.Error(e.message ?: context.getString(R.string.registration_failed))
            }
        }
    }

    fun logout() {
        repository.signOut()
        _currentUser.value = null
        _userProfile.value = null
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}