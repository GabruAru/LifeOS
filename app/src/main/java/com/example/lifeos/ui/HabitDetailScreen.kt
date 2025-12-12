package com.example.lifeos.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lifeos.data.Habit
import com.example.lifeos.data.HabitLog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    viewModel: MainViewModel,
    habitId: Int,
    onBack: () -> Unit
) {
    val habit by viewModel.getHabit(habitId).collectAsState(initial = null)
    val history by viewModel.getHabitHistory(habitId).collectAsState(initial = emptyList())

    var logToEdit by remember { mutableStateOf<HabitLog?>(null) }
    var showDeleteHabitDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(habit?.name ?: "Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                // --- NEW: DELETE HABIT BUTTON ---
                actions = {
                    IconButton(onClick = { showDeleteHabitDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Habit", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {

            // 1. TREND CHART (Same as before)
            if (habit != null && history.isNotEmpty() && (habit!!.type == "COUNTER" || habit!!.type == "SCALE")) {
                Text("Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    SimpleLineChart(history = history, maxGoal = habit!!.goalValue)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 2. HISTORY LIST
            Text("History Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (history.isEmpty()) {
                Text("No history yet.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(history) { log ->
                        HistoryCard(habit = habit, log = log, onClick = { logToEdit = log })
                    }
                }
            }
        }

        // --- DIALOG 1: EDIT / DELETE LOG ---
        if (logToEdit != null && habit != null) {
            EditLogDialog(
                habit = habit!!,
                log = logToEdit!!,
                onDismiss = { logToEdit = null },
                onSave = { newValue, newNote ->
                    viewModel.updatePastLog(logToEdit!!.copy(value = newValue, note = newNote))
                    logToEdit = null
                },
                onDelete = {
                    viewModel.deleteHabitLog(logToEdit!!)
                    logToEdit = null
                }
            )
        }

        // --- DIALOG 2: CONFIRM DELETE HABIT ---
        if (showDeleteHabitDialog && habit != null) {
            AlertDialog(
                onDismissRequest = { showDeleteHabitDialog = false },
                title = { Text("Delete '${habit!!.name}'?") },
                text = { Text("This will delete all history for this habit. This cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteHabit(habit!!)
                            showDeleteHabitDialog = false
                            onBack() // Go back to dashboard after deleting
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Delete") }
                },
                dismissButton = { TextButton(onClick = { showDeleteHabitDialog = false }) { Text("Cancel") } }
            )
        }
    }
}

// --- UPDATED EDIT DIALOG (Now with Delete Button) ---
@Composable
fun EditLogDialog(
    habit: Habit,
    log: HabitLog,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
    onDelete: () -> Unit // <--- NEW CALLBACK
) {
    var valueStr by remember { mutableStateOf(log.value.toString()) }
    var noteStr by remember { mutableStateOf(log.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Entry") },
        text = {
            Column {
                if (habit.type != "TEXT") {
                    OutlinedTextField(
                        value = valueStr, onValueChange = { valueStr = it },
                        label = { Text("Value") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = noteStr, onValueChange = { noteStr = it }, label = { Text("Note") })
            }
        },
        confirmButton = {
            Row {
                // DELETE BUTTON
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Delete")
                }
                Spacer(modifier = Modifier.width(8.dp))
                // SAVE BUTTON
                Button(onClick = { onSave(valueStr.toDoubleOrNull() ?: log.value, noteStr) }) {
                    Text("Save")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

// ... (SimpleLineChart and HistoryCard remain exactly the same as previous step) ...
// (For brevity, I assume you kept them in the file. If you need them pasted again, let me know!)
// PASTE THE SimpleLineChart and HistoryCard functions here if you replaced the whole file.
@Composable
fun SimpleLineChart(history: List<HabitLog>, maxGoal: Double) {
    if (history.size < 2) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Need more data to graph", style = MaterialTheme.typography.bodySmall)
        }
        return
    }
    val dataPoints = history.take(14).reversed()
    val lineColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val maxY = maxOf(maxGoal.toFloat(), dataPoints.maxOf { it.value.toFloat() })
        val widthPerPoint = size.width / (dataPoints.size - 1)
        val heightPerValue = size.height / maxY

        val path = Path()
        dataPoints.forEachIndexed { index, log ->
            val x = index * widthPerPoint
            val y = size.height - (log.value.toFloat() * heightPerValue)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
fun HistoryCard(habit: Habit?, log: HabitLog, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(log.date, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                val valueText = when (habit?.type) {
                    "YES_NO" -> if (log.value > 0) "Completed" else "Missed"
                    "COUNTER" -> "${log.value.toInt()} / ${habit.goalValue.toInt()}"
                    "SCALE" -> "Score: ${log.value.toInt()}/5"
                    "TEXT" -> log.note ?: "..."
                    else -> "${log.value}"
                }
                Text(valueText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (habit?.type != "TEXT" && !log.note.isNullOrBlank()) {
                    Text("Note: ${log.note}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
        }
    }
}