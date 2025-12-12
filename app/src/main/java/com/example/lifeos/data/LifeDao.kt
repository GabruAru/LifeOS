package com.example.lifeos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// Helper class to pass data to UI
data class HabitWithTodayLog(
    val habit: Habit,
    val log: HabitLog? // Null if you haven't done it today
)

@Dao
interface LifeDao {

    @Insert
    suspend fun insertHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HabitLog)

    // This Magic Query gets the habit info AND today's log side-by-side
    @Transaction
    @Query("""
        SELECT * FROM habits 
        LEFT JOIN habit_logs ON habits.id = habit_logs.habitId AND habit_logs.date = :todayDate
    """)
    fun getAllHabitsWithTodayData(todayDate: String): Flow<Map<Habit, HabitLog?>>


    // Get the definition (e.g. "Water", "Goal: 4")
    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: Int): Flow<Habit>

    // Get the history (e.g. Yesterday's logs)
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY date DESC")
    fun getHabitHistory(habitId: Int): Flow<List<HabitLog>>


    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Delete
    suspend fun deleteLog(log: HabitLog)
}