package com.example.workoutapp.ui.create_workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.workoutapp.data.local.entity.ExerciseEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkoutScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateWorkoutViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) } // 0 = details, 1 = exercises
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val availableExercises by viewModel.availableExercises.collectAsState()
    val selectedExercises by viewModel.selectedExercises.collectAsState()
    val success by viewModel.success.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(success) {
        if (success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Routine", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        if (step == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Workout Name (e.g., Push Day)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { step = 1 },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank()
                ) {
                    Text("Next: Add Exercises")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Select Exercises", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${selectedExercises.size} added", color = Color.Gray)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableExercises) { exercise ->
                        ExerciseSelectionRow(
                            exercise = exercise,
                            onAdd = { viewModel.addExercise(exercise.id, sets = 3, reps = 12, weight = null) }
                        )
                    }
                }

                Button(
                    onClick = { viewModel.saveWorkoutPlan(name, description) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedExercises.isNotEmpty() && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Save Workout Routine")
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseSelectionRow(exercise: ExerciseEntity, onAdd: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F8FA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(exercise.name, fontWeight = FontWeight.SemiBold)
                Text(exercise.muscleGroup, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text("+ Add", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold)
        }
    }
}
