package com.example.calisthenicsapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.calisthenicsapp.data.entities.*
import kotlinx.coroutines.flow.Flow

data class ProgramLastWorkout(
    val programId: Long,
    val lastDate: Long
)

data class ExerciseProgress(
    val date: Long,
    val maxReps: Int,
    val maxWeight: Float
)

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
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutExercise(exercise: WorkoutExercise)
    
    @Update
    suspend fun updateWorkoutExercise(exercise: WorkoutExercise)

    @Query("SELECT * FROM workout_exercises WHERE programId = :programId ORDER BY orderIndex ASC")
    fun getExercisesForProgram(programId: Long): Flow<List<WorkoutExercise>>
    
    @Query("SELECT * FROM workout_exercises WHERE programId = :programId ORDER BY orderIndex ASC")
    suspend fun getExercisesForProgramSync(programId: Long): List<WorkoutExercise>
    
    @Delete
    suspend fun deleteProgram(program: Program)
    
    @Update
    suspend fun updateProgram(program: Program)
    
    @Delete
    suspend fun deleteWorkoutExercise(exercise: WorkoutExercise)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutHistory(history: WorkoutHistory): Long
    
    @Query("UPDATE workout_history SET durationSeconds = :duration, notes = :notes WHERE id = :id")
    suspend fun updateWorkoutHistoryDetails(id: Long, duration: Long, notes: String?)
    
    @Query("SELECT * FROM workout_history ORDER BY date DESC")
    fun getAllWorkoutHistories(): Flow<List<WorkoutHistory>>

    @Query("SELECT programId, MAX(date) as lastDate FROM workout_history GROUP BY programId")
    fun getLastWorkoutDates(): Flow<List<ProgramLastWorkout>>

    @Query("SELECT * FROM workout_history ORDER BY date DESC")
    suspend fun getAllWorkoutHistoriesSync(): List<WorkoutHistory>

    @Query("DELETE FROM workout_history")
    suspend fun deleteAllWorkoutHistories()
    
    @Query("DELETE FROM workout_history WHERE id = :id")
    suspend fun deleteWorkoutHistoryById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseLog(log: ExerciseLog): Long
    
    @Query("SELECT * FROM exercise_logs")
    suspend fun getAllExerciseLogsSync(): List<ExerciseLog>

    @Query("DELETE FROM exercise_logs")
    suspend fun deleteAllExerciseLogs()

    @Query("SELECT * FROM exercise_logs WHERE workoutHistoryId = :historyId")
    suspend fun getLogsForHistory(historyId: Long): List<ExerciseLog>

    @Query("""
        SELECT h.date, MAX(l.repsDone) as maxReps, MAX(l.weightUsed) as maxWeight 
        FROM exercise_logs l 
        INNER JOIN workout_history h ON l.workoutHistoryId = h.id 
        WHERE l.exerciseNameSnapshot = :exerciseName 
        GROUP BY h.date 
        ORDER BY h.date ASC
    """)
    fun getProgressForExercise(exerciseName: String): Flow<List<ExerciseProgress>>

    @Query("SELECT DISTINCT exerciseNameSnapshot FROM exercise_logs")
    fun getLoggedExerciseNames(): Flow<List<String>>

    @Query("DELETE FROM workout_history")
    suspend fun clearAllHistory()

    @Query("DELETE FROM exercise_logs")
    suspend fun clearAllLogs()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise)

    @Update
    suspend fun updateSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise)

    @Query("SELECT * FROM saved_exercises ORDER BY name ASC")
    fun getAllSavedExercises(): Flow<List<com.example.calisthenicsapp.data.entities.SavedExercise>>

    @Query("SELECT * FROM saved_exercises WHERE name = :name LIMIT 1")
    fun getSavedExerciseByName(name: String): Flow<com.example.calisthenicsapp.data.entities.SavedExercise?>

}
