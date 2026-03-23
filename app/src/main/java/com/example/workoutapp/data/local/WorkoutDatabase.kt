package com.example.workoutapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.workoutapp.data.local.dao.WorkoutDao
import com.example.workoutapp.data.local.entity.ExerciseEntity
import com.example.workoutapp.data.local.entity.WorkoutPlanEntity

@Database(
    entities = [ExerciseEntity::class, WorkoutPlanEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WorkoutDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
}
