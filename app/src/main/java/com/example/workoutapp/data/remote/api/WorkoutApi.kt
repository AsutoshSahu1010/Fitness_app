package com.example.workoutapp.data.remote.api

import com.example.workoutapp.data.local.entity.ExerciseEntity
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class CreateWorkoutPlanRequest(
    val name: String,
    val description: String?,
    val exercises: List<CreateWorkoutPlanExerciseRequest>
)

data class CreateWorkoutPlanExerciseRequest(
    val exerciseId: String,
    val order: Int,
    val targetSets: Int,
    val targetReps: Int?,
    val targetWeight: Float?
)

data class WorkoutPlanResponse(
    val id: String,
    val name: String,
    val description: String?
)

interface WorkoutApi {
    @GET("workouts/exercises")
    suspend fun getExercises(): List<ExerciseEntity>

    @POST("workouts/plans")
    suspend fun createWorkoutPlan(@Body request: CreateWorkoutPlanRequest): WorkoutPlanResponse
    
    @GET("workouts/plans")
    suspend fun getWorkoutPlans(): List<WorkoutPlanResponse>
}
