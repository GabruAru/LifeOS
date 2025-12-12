package com.example.lifeos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lifeos.data.Habit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(
    viewModel: MainViewModel,
    onNavigateToGym: () -> Unit,
    onHabitClick: (Int) -> Unit // <--- NEW PARAMETER
) {
    val habits by viewModel.dashboardHabits.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("LifeOS Dashboard") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "New Habit")
            }
        },
        bottomBar = {
            Button(
                onClick = onNavigateToGym,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
            ) {
                Text("Go to Gym Tracker")
            }
        }
    ) { innerPadding ->
        if (habits.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No habits yet. Tap + to start tracking!")
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(habits) { item ->
                    // PASS BOTH VALUE AND NOTE TO THE CARD
                    Box(modifier = Modifier.clickable { onHabitClick(item.habit.id) }) { // <--- WRAP IN CLICKABLE BOX
                        HabitCard(
                            habit = item.habit,
                            logValue = item.log?.value ?: 0.0,
                            logNote = item.log?.note ?: "",
                            onValueChange = { viewModel.logHabit(item.habit.id, it) },
                            onNoteChange = { viewModel.logHabitNote(item.habit.id, it) }
                        )
                    }
                }
            }
        }

        if (showCreateDialog) {
            CreateHabitDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, type, goal ->
                    viewModel.createHabit(name, type, goal)
                    showCreateDialog = false
                }
            )
        }
    }
}

// --- THE SMART CARD ---
@Composable
fun HabitCard(
    habit: Habit,
    logValue: Double,
    logNote: String,                 // <--- NEW PARAMETER
    onValueChange: (Double) -> Unit,
    onNoteChange: (String) -> Unit   // <--- NEW PARAMETER
) {
    Card(elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(habit.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            when (habit.type) {
                "YES_NO" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = logValue > 0.0,
                            onCheckedChange = { isChecked -> onValueChange(if (isChecked) 1.0 else 0.0) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (logValue > 0.0) "Done" else "Not Done")
                    }
                }
                "COUNTER" -> {
                    Column {
                        LinearProgressIndicator(
                            progress = { (logValue / habit.goalValue).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("${logValue.toInt()} / ${habit.goalValue.toInt()}")
                            Button(onClick = { onValueChange(logValue + 1) }) { Text("+1") }
                        }
                    }
                }
                "SCALE" -> {
                    Column {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Score: ${logValue.toInt()}")
                            Text("/ ${habit.goalValue.toInt()}")
                        }
                        Slider(
                            value = logValue.toFloat(),
                            onValueChange = { onValueChange(it.toDouble()) },
                            valueRange = 0f..habit.goalValue.toFloat(),
                            steps = (habit.goalValue.toInt() - 1).coerceAtLeast(0)
                        )
                    }
                }
                "TEXT" -> { // <--- THE NEW JOURNALING TYPE
                    OutlinedTextField(
                        value = logNote,
                        onValueChange = { onNoteChange(it) },
                        label = { Text("Write here...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3 // Makes it taller by default
                    )
                }
            }
        }
    }
}

// --- THE CREATOR POPUP ---
@Composable
fun CreateHabitDialog(onDismiss: () -> Unit, onCreate: (String, String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("YES_NO") }
    var goal by remember { mutableStateOf("1") }

    // Helper list for readable labels
    val typeOptions = listOf(
        "YES_NO" to "Yes / No (Checkbox)",
        "COUNTER" to "Counter (e.g. Water 0/4)",
        "SCALE" to "Scale (Slider 1-5)",
        "TEXT" to "Journal (Text Notes)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Habit") },
        text = {
            // MAKING IT SCROLLABLE to fix visibility issues
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g. Water)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Select Type:", style = MaterialTheme.typography.titleSmall)

                // The Selection List
                typeOptions.forEach { (id, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp) // Taller touch target
                            .selectable(
                                selected = (type == id),
                                onClick = { type = id },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = (type == id), onClick = null)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }

                // The "Goal" Input - Only shows for Counter/Scale
                if (type == "COUNTER" || type == "SCALE") {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = {
                            Text(if (type == "SCALE") "Max Score (e.g. 5)" else "Daily Goal (e.g. 4)")
                        },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val goalNum = goal.toDoubleOrNull() ?: 1.0
                if (name.isNotBlank()) onCreate(name, type, goalNum)
            }) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}