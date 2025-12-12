package com.example.lifeos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // --- EXERCISES ---
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun getAllExercises(): Flow<List<Exercise>> // Flow updates UI automatically when data changes

    @Insert
    suspend fun insertExercise(exercise: Exercise)

    // --- SESSIONS ---
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long // Returns the new ID

    @Query("UPDATE workout_sessions SET endTime = :endTime WHERE id = :sessionId")
    suspend fun finishSession(sessionId: Int, endTime: Long)

    // --- SETS ---
    @Insert
    suspend fun insertSet(set: WorkoutSet)

    // THE "GHOST" FEATURE: Get the last time we did this exercise
    @Query("""
        SELECT * FROM workout_sets 
        WHERE exerciseId = :exerciseId 
        ORDER BY id DESC LIMIT 1
    """)
    suspend fun getLastSetForExercise(exerciseId: Int): WorkoutSet?

    // HISTORY: Get all sets for a specific session
    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY setNumber ASC")
    fun getSetsForSession(sessionId: Int): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY id DESC")
    fun getHistoryForExercise(exerciseId: Int): Flow<List<WorkoutSet>>

    // DELETE A MISTAKE
    @Delete
    suspend fun deleteSet(set: WorkoutSet)
}