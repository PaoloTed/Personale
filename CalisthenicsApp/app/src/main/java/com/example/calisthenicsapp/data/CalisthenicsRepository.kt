package com.example.calisthenicsapp.data

import com.example.calisthenicsapp.data.dao.CalisthenicsDao
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import kotlinx.coroutines.flow.Flow

class CalisthenicsRepository(private val dao: CalisthenicsDao) {
    val allPrograms: Flow<List<Program>> = dao.getAllPrograms()
    
    suspend fun insertProgramWithExercises(programName: String, exercises: List<WorkoutExercise>) {
        val programId = dao.insertProgram(Program(name = programName))
        val exercisesWithId = exercises.map { it.copy(programId = programId) }
        dao.insertWorkoutExercises(exercisesWithId)
    }

    suspend fun insertProgram(program: Program) = dao.insertProgram(program)

    suspend fun updateProgram(program: Program) = dao.updateProgram(program)
    
    suspend fun deleteProgram(program: Program) = dao.deleteProgram(program)

    suspend fun insertExercise(exercise: WorkoutExercise) = dao.insertWorkoutExercise(exercise)
    
    suspend fun updateExercise(exercise: WorkoutExercise) = dao.updateWorkoutExercise(exercise)
    
    suspend fun deleteExercise(exercise: WorkoutExercise) = dao.deleteWorkoutExercise(exercise)
    
    suspend fun updateExercises(exercises: List<WorkoutExercise>) = dao.insertWorkoutExercises(exercises)
    
    fun getExercisesForProgram(programId: Long) = dao.getExercisesForProgram(programId)

    fun getLoggedExerciseNames() = dao.getLoggedExerciseNames()
    
    fun getProgressForExercise(exerciseName: String) = dao.getProgressForExercise(exerciseName)

    suspend fun clearHistoryAndStats() {
        dao.deleteAllWorkoutHistories()
        dao.deleteAllExerciseLogs()
    }
}
