package com.example.workoutapp.data.repository

import com.example.workoutapp.data.local.dao.WorkoutDao
import com.example.workoutapp.data.local.entity.ExerciseEntity
import com.example.workoutapp.data.remote.api.WorkoutApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val workoutDao: WorkoutDao,
    private val workoutApi: WorkoutApi
) {

    // Offline-first strategy
    fun getExercises(): Flow<List<ExerciseEntity>> = flow {
        // 1. Emit cached data first
        var cached = workoutDao.getAllExercises().first()
        if (cached.isNotEmpty()) {
            emit(cached)
        }

        // 2. Fetch from network
        try {
            val remoteExercises = workoutApi.getExercises()
            // 3. Cache it
            workoutDao.insertExercises(remoteExercises)
            // 4. Emit fresh data
            cached = workoutDao.getAllExercises().first()
            emit(cached)
        } catch (e: Exception) {
            // If network fails, and we already emitted cache, the user still sees cached data
            // Could emit a resource state here (Success/Error/Loading)
            if (cached.isEmpty()) {
                throw e
            }
        }
    }
}
