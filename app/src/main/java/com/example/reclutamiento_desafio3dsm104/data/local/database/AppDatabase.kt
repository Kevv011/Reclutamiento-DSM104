package com.example.reclutamiento_desafio3dsm104.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.reclutamiento_desafio3dsm104.data.local.dao.ApplicationDao
import com.example.reclutamiento_desafio3dsm104.data.local.dao.UserDao
import com.example.reclutamiento_desafio3dsm104.data.local.entities.ApplicationEntity
import com.example.reclutamiento_desafio3dsm104.data.local.entities.UserEntity

@Database(entities = [UserEntity::class, ApplicationEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun applicationDao(): ApplicationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recruitment_database"
                )
                .setJournalMode(JournalMode.TRUNCATE) // Fix for some SELinux IO issues
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}