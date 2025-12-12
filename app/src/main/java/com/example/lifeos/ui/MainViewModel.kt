package com.example.lifeos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeos.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val dao = database.workoutDao()
    private val lifeDao = database.lifeDao()

    // 1. Get Exercises
    val allExercises = dao.getAllExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Add Exercise
    fun addExercise(name: String, muscle: String, type: String) {
        viewModelScope.launch {
            dao.insertExercise(Exercise(name = name, muscleGroup = muscle, type = type))
        }
    }

    // 3. Log Set (THE FIX IS HERE)
    fun logSet(exerciseId: Int, weight: Double, reps: Int) {
        viewModelScope.launch {
            // 1. Create a dummy session (we will improve this later)
            val now = System.currentTimeMillis()
            val session = WorkoutSession(startTime = now)
            val validSessionId = dao.insertSession(session)

            // 2. Save the Set with the TIMESTAMP
            val set = WorkoutSet(
                sessionId = validSessionId.toInt(),
                exerciseId = exerciseId,
                setNumber = 1,
                weight = weight.toFloat(),
                reps = reps,
                timestamp = now // <--- SAVE TIME HERE
            )
            dao.insertSet(set)
        }
    }

    fun getExerciseHistory(exerciseId: Int): kotlinx.coroutines.flow.Flow<List<WorkoutSet>> {
        return dao.getHistoryForExercise(exerciseId)
    }

    fun deleteSet(set: WorkoutSet) {
        viewModelScope.launch {
            dao.deleteSet(set)
        }
    }

    // --- NEW: HABIT LOGIC ---

    // 1. Get Today's Date ID (e.g., "2025-12-09")
    private val todayDateId: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // 1. Get List of Habits + Today's Data
    val dashboardHabits = lifeDao.getAllHabitsWithTodayData(todayDateId)
        .map { map ->
            map.map { entry -> HabitWithTodayLog(entry.key, entry.value) }
                .sortedBy { it.habit.name }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Create New Habit Definition
    fun createHabit(name: String, type: String, goal: Double) {
        viewModelScope.launch {
            lifeDao.insertHabit(Habit(name = name, type = type, goalValue = goal))
        }
    }

    // 3. Log a Value for Today
    fun logHabit(habitId: Int, value: Double) {
        viewModelScope.launch {
            val log = HabitLog(
                date = todayDateId,
                habitId = habitId,
                value = value
            )
            lifeDao.insertLog(log)
        }
    }

    fun logHabitNote(habitId: Int, text: String) {
        viewModelScope.launch {
            val log = HabitLog(
                date = todayDateId,
                habitId = habitId,
                value = 1.0, // We mark it as "Active" (1.0) since you wrote something
                note = text  // <--- SAVE TEXT HERE
            )
            lifeDao.insertLog(log)
        }
    }

    // 5. Get details for the History Screen
    fun getHabit(id: Int) = lifeDao.getHabitById(id)
    fun getHabitHistory(id: Int) = lifeDao.getHabitHistory(id)

    // 6. Update an OLD log (Fixing mistakes)
    fun updatePastLog(log: HabitLog) {
        viewModelScope.launch {
            lifeDao.insertLog(log)
        }
    }
    // 7. Delete actions
    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { lifeDao.deleteHabit(habit) }
    }

    fun deleteHabitLog(log: HabitLog) {
        viewModelScope.launch { lifeDao.deleteLog(log) }
    }

}