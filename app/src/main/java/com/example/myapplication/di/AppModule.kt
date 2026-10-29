package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.ObstacleDao
import com.example.myapplication.util.RoutingEngine
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "navease.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideObstacleDao(database: AppDatabase): ObstacleDao {
        return database.obstacleDao()
    }

    @Provides
    @Singleton
    fun provideRoutingEngine(): RoutingEngine {
        return RoutingEngine()
    }
}
