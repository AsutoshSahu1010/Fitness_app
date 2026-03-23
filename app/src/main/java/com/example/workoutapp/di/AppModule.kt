package com.example.workoutapp.di

import android.app.Application
import androidx.room.Room
import com.example.workoutapp.data.local.WorkoutDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWorkoutDatabase(app: Application): WorkoutDatabase {
        return Room.databaseBuilder(
            app,
            WorkoutDatabase::class.java,
            "workout_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideWorkoutDao(db: WorkoutDatabase) = db.workoutDao()
}
