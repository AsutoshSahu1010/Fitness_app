package com.example.workoutapp.ui.create_workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutapp.data.local.entity.ExerciseEntity
import com.example.workoutapp.data.remote.api.CreateWorkoutPlanExerciseRequest
import com.example.workoutapp.data.remote.api.CreateWorkoutPlanRequest
import com.example.workoutapp.data.remote.api.WorkoutApi
import com.example.workoutapp.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateWorkoutViewModel @Inject constructor(
    private val workoutApi: WorkoutApi,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _availableExercises = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    val availableExercises = _availableExercises.asStateFlow()

    private val _selectedExercises = MutableStateFlow<List<CreateWorkoutPlanExerciseRequest>>(emptyList())
    val selectedExercises = _selectedExercises.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _success = MutableStateFlow(false)
    val success = _success.asStateFlow()

    init {
        loadExercises()
    }

    private fun loadExercises() {
        viewModelScope.launch {
            workoutRepository.getExercises()
                .catch { /* ignored for simplicity */ }
                .collect { data ->
                    _availableExercises.value = data
                }
        }
    }

    fun addExercise(exerciseId: String, sets: Int, reps: Int, weight: Float?) {
        val currentList = _selectedExercises.value.toMutableList()
        currentList.add(
            CreateWorkoutPlanExerciseRequest(
                exerciseId = exerciseId,
                order = currentList.size,
                targetSets = sets,
                targetReps = reps,
                targetWeight = weight
            )
        )
        _selectedExercises.value = currentList
    }

    fun saveWorkoutPlan(name: String, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                workoutApi.createWorkoutPlan(
                    CreateWorkoutPlanRequest(
                        name = name,
                        description = description,
                        exercises = _selectedExercises.value
                    )
                )
                _success.value = true
            } catch (e: Exception) {
                // handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
