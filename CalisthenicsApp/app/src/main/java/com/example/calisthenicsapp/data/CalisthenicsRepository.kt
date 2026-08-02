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
    
    fun getExercisesForProgram(programId: Long) = dao.getExercisesForProgram(programId)

    fun getLoggedExerciseNames() = dao.getLoggedExerciseNames()
    
    fun getProgressForExercise(exerciseName: String) = dao.getProgressForExercise(exerciseName)
}
