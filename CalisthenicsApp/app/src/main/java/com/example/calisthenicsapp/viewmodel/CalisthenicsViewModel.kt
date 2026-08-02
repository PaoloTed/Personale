package com.example.calisthenicsapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calisthenicsapp.data.AppDatabase
import com.example.calisthenicsapp.data.CalisthenicsRepository
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import com.example.calisthenicsapp.data.entities.WorkoutHistory
import com.example.calisthenicsapp.data.entities.ExerciseLog
import com.example.calisthenicsapp.utils.CsvParser
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

class CalisthenicsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).calisthenicsDao()
    private val repository = CalisthenicsRepository(dao)

    val programs: StateFlow<List<Program>> = repository.allPrograms
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun importCsv(uri: Uri) {
        viewModelScope.launch {
            val parsedPrograms = CsvParser.parseCsv(getApplication(), uri)
            parsedPrograms.forEach { parsed ->
                repository.insertProgramWithExercises(parsed.name, parsed.exercises)
            }
        }
    }

    fun getExercisesForProgram(programId: Long): Flow<List<WorkoutExercise>> {
        return repository.getExercisesForProgram(programId)
    }

    fun getLoggedExerciseNames() = repository.getLoggedExerciseNames()
    
    fun getProgressForExercise(exerciseName: String) = repository.getProgressForExercise(exerciseName)

    // Modalità Allenamento
    private var currentWorkoutHistoryId: Long = -1L

    suspend fun startWorkoutSession(program: Program): Long {
        val history = WorkoutHistory(
            programId = program.id,
            programNameSnapshot = program.name
        )
        currentWorkoutHistoryId = dao.insertWorkoutHistory(history)
        return currentWorkoutHistoryId
    }

    fun logSet(
        exercise: WorkoutExercise,
        setNumber: Int,
        repsDone: Int,
        weightUsed: Float,
        onTargetUpdated: () -> Unit
    ) {
        viewModelScope.launch {
            if (currentWorkoutHistoryId == -1L) return@launch
            
            val log = ExerciseLog(
                workoutHistoryId = currentWorkoutHistoryId,
                workoutExerciseId = exercise.id,
                exerciseNameSnapshot = exercise.exerciseName,
                setNumber = setNumber,
                repsDone = repsDone,
                weightUsed = weightUsed
            )
            dao.insertExerciseLog(log)

            // Aggiornamento progressione
            var needsUpdate = false
            var newRepsTarget = exercise.repsTarget
            var newWeightTarget = exercise.weightTarget

            if (repsDone > exercise.repsTarget) {
                newRepsTarget = repsDone
                needsUpdate = true
            }
            if (weightUsed > exercise.weightTarget) {
                newWeightTarget = weightUsed
                needsUpdate = true
            }

            if (needsUpdate) {
                val updatedExercise = exercise.copy(
                    repsTarget = newRepsTarget,
                    weightTarget = newWeightTarget
                )
                dao.updateWorkoutExercise(updatedExercise)
                onTargetUpdated()
            }
        }
    }
}
