package com.example.reclutamiento_desafio3dsm104.data.repository

import com.example.reclutamiento_desafio3dsm104.data.local.dao.UserDao
import com.example.reclutamiento_desafio3dsm104.data.local.entities.UserEntity
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userDao: UserDao
) {

    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    suspend fun signUp(email: String, password: String): AuthResult? {
        return firebaseAuth.createUserWithEmailAndPassword(email, password).await()
    }

    suspend fun signIn(email: String, password: String): AuthResult? {
        return firebaseAuth.signInWithEmailAndPassword(email, password).await()
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    suspend fun saveUserProfile(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun getUserProfile(uid: String): UserEntity? {
        return userDao.getUserByUid(uid)
    }
}