package com.example.lifeos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    viewModel: MainViewModel,
    onExerciseClick: (Int) -> Unit // <--- NEW: We accept a click action here
) {
    val exercises by viewModel.allExercises.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("LifeOS Gym Tracker") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Exercise")
            }
        }
    ) { innerPadding ->
        if (exercises.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No exercises yet. Tap + to add one!")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(exercises) { exercise ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { onExerciseClick(exercise.id) }, // <--- NEW: Trigger the click!
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "${exercise.muscleGroup} • ${exercise.type}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        if (showDialog) {
            AddExerciseDialog(
                onDismiss = { showDialog = false },
                onConfirm = { name, muscle ->
                    viewModel.addExercise(name, muscle, "Weight")
                    showDialog = false
                }
            )
        }
    }
}

// Keep your AddExerciseDialog code at the bottom (or copy it from previous steps)
@Composable
fun AddExerciseDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Exercise") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = muscle, onValueChange = { muscle = it }, label = { Text("Muscle Group") })
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name, muscle) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}