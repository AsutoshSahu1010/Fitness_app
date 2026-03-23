package com.example.workoutapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val category: String,
    val muscleGroup: String,
    val equipment: String?,
    val videoUrl: String?
)
