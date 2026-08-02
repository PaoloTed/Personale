package com.example.calisthenicsapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.calisthenicsapp.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CalisthenicsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: Program): Long

    @Query("SELECT * FROM programs")
    fun getAllPrograms(): Flow<List<Program>>
    
    @Query("SELECT * FROM programs WHERE id = :id")
    suspend fun getProgramById(id: Long): Program?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutExercises(exercises: List<WorkoutExercise>)
    
    @Update
    suspend fun updateWorkoutExercise(exercise: WorkoutExercise)

    @Query("SELECT * FROM workout_exercises WHERE programId = :programId")
    fun getExercisesForProgram(programId: Long): Flow<List<WorkoutExercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutHistory(history: WorkoutHistory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseLog(log: ExerciseLog): Long
    
    @Query("SELECT * FROM exercise_logs WHERE workoutHistoryId = :historyId")
    suspend fun getLogsForHistory(historyId: Long): List<ExerciseLog>
}
