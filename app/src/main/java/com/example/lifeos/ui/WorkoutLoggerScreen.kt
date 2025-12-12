package com.example.lifeos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutLoggerScreen(
    viewModel: MainViewModel,
    exerciseId: Int,
    onBack: () -> Unit
) {
    val allExercises by viewModel.allExercises.collectAsState()
    val exercise = allExercises.find { it.id == exerciseId }
    val history by viewModel.getExerciseHistory(exerciseId).collectAsState(initial = emptyList())

    // GHOST LOGIC
    val lastSet = history.firstOrNull()
    val ghostWeight = lastSet?.weight?.toString() ?: ""
    val ghostReps = lastSet?.reps?.toString() ?: ""

    // GROUPING LOGIC: Map the list into "Date String" -> "List of Sets"
    val groupedHistory = remember(history) {
        history.groupBy { formatDate(it.timestamp) }
    }

    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise?.name ?: "Logging") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {

            // --- INPUT CARD (Same as before) ---
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lastSet != null) "Beat Last: ${ghostWeight}kg x ${ghostReps}" else "New Exercise",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        OutlinedTextField(
                            value = weight, onValueChange = { weight = it },
                            label = { Text("Kg") }, placeholder = { Text(ghostWeight) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = reps, onValueChange = { reps = it },
                            label = { Text("Reps") }, placeholder = { Text(ghostReps) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val w = weight.toDoubleOrNull()
                            val r = reps.toIntOrNull()
                            if (w != null && r != null) {
                                viewModel.logSet(exerciseId, w, r)
                                reps = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, null)
                        Text("Log Set")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- GROUPED HISTORY LIST ---
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                // We iterate over the Groups (Dates)
                groupedHistory.forEach { (dateString, setsInGroup) ->

                    // 1. The Date Header
                    item {
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    // 2. The Sets for that Date
                    items(setsInGroup) { set ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp) // Adjusted padding
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // The Numbers (Left Side)
                                Column {
                                    Text("${set.weight}kg", fontWeight = FontWeight.Bold)
                                    Text("${set.reps} reps", style = MaterialTheme.typography.bodySmall)
                                }

                                // The Delete Button (Right Side)
                                IconButton(onClick = { viewModel.deleteSet(set) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Set",
                                        tint = MaterialTheme.colorScheme.error // Red color for danger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper to format the Long timestamp into "Today", "Yesterday", or "12 Dec"
fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val oneDay = 24 * 60 * 60 * 1000

    return when {
        diff < oneDay -> "Today"
        diff < (oneDay * 2) -> "Yesterday"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
    }
}