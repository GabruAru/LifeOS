package com.example.lifeos.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// 1. The Exercise (e.g., "Bench Press")
@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val muscleGroup: String, // Chest, Back, Legs
    val type: String         // Barbell, Dumbbell, Machine
)

// 2. The Workout Session (e.g., "Monday Morning Lift")
@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startTime: Long,          // Time in milliseconds
    val endTime: Long? = null,    // Null if workout is still active
    val note: String? = null
)

@Entity(
    tableName = "workout_sets",
    // ... keep existing foreign keys and indices ...
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"]
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val exerciseId: Int,
    val setNumber: Int,
    val weight: Float,
    val reps: Int,
    val rpe: Int? = null,

    // NEW FIELD: When did this set happen?
    val timestamp: Long = System.currentTimeMillis()
)

// --- NEW HABIT ENGINE ---

// 1. The Definition (The "Menu") - e.g., "Water", "Type: Counter"
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String,        // "YES_NO", "COUNTER", "SCALE"
    val goalValue: Double = 0.0
)

// 2. The Log (The "History") - e.g., "2025-12-10", "Water", "3 Liters"
@Entity(
    tableName = "habit_logs",
    primaryKeys = ["date", "habitId"], // One entry per habit per day
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class HabitLog(
    val date: String,        // "YYYY-MM-DD"
    val habitId: Int,
    val value: Double,       // 1.0 (Yes), 3.0 (Liters), 4.0 (Severity)
    val note: String? = null
)