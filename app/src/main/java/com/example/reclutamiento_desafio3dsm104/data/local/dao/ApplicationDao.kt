package com.example.reclutamiento_desafio3dsm104.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity

@Dao
interface ApplicationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertApplication(application: ApplicationEntity): Long

    @Query("SELECT * FROM applications WHERE candidateUid = :uid")
    suspend fun getApplicationsByCandidate(uid: String): List<ApplicationEntity>

    @Query("SELECT * FROM applications")
    suspend fun getAllApplications(): List<ApplicationEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM applications WHERE candidateUid = :uid AND jobId = :jobId)")
    suspend fun hasAlreadyApplied(uid: String, jobId: String): Boolean

    @Update
    suspend fun updateApplication(application: ApplicationEntity): Int
}
