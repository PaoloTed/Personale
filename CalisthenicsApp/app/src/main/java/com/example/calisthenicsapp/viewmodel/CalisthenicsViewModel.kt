package com.example.calisthenicsapp.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calisthenicsapp.data.AppDatabase
import com.example.calisthenicsapp.data.CalisthenicsRepository
import com.example.calisthenicsapp.data.SettingsRepository
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import com.example.calisthenicsapp.data.entities.WorkoutHistory
import com.example.calisthenicsapp.data.entities.ExerciseLog
import com.example.calisthenicsapp.services.WorkoutTimerService
import com.example.calisthenicsapp.utils.CsvParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent

class CalisthenicsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val dao = AppDatabase.getDatabase(application).calisthenicsDao()
    private val repository = CalisthenicsRepository(dao)
    private val settingsRepository = SettingsRepository(application)
    
    private val messageClient: MessageClient = Wearable.getMessageClient(application)
    private val nodeClient: com.google.android.gms.wearable.NodeClient = Wearable.getNodeClient(application)
    private val weatherRepository = com.example.calisthenicsapp.data.WeatherRepository()
    private val _weatherState = MutableStateFlow(com.example.calisthenicsapp.data.WeatherState())
    val weatherState: StateFlow<com.example.calisthenicsapp.data.WeatherState> = _weatherState.asStateFlow()
    
    private val _wearConnectedNodes = MutableStateFlow<List<String>>(emptyList())

    val savedExercises: StateFlow<List<com.example.calisthenicsapp.data.entities.SavedExercise>> = repository.allSavedExercises.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    
    fun getSavedExerciseByName(name: String): Flow<com.example.calisthenicsapp.data.entities.SavedExercise?> {
        return repository.getSavedExerciseByName(name)
    }
    val lastWorkoutDates: StateFlow<Map<Long, Long>> = repository.getLastWorkoutDates()
        .map { list -> list.associate { it.programId to it.lastDate } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    val programs: StateFlow<List<Program>> = repository.allPrograms
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Settings
    val soundEnabled = settingsRepository.soundEnabled
    val vibrationEnabled = settingsRepository.vibrationEnabled

    fun setSoundEnabled(enabled: Boolean) = settingsRepository.setSoundEnabled(enabled)
    fun setVibrationEnabled(enabled: Boolean) = settingsRepository.setVibrationEnabled(enabled)

    // Global Workout State
    private val _activeProgramId = MutableStateFlow<Long?>(null)
    val activeProgramId: StateFlow<Long?> = _activeProgramId.asStateFlow()
    
    private val _workoutExercises = MutableStateFlow<List<WorkoutExercise>>(emptyList())
    val workoutExercises: StateFlow<List<WorkoutExercise>> = _workoutExercises.asStateFlow()

    private val _currentExerciseIndex = MutableStateFlow(0)
    val currentExerciseIndex: StateFlow<Int> = _currentExerciseIndex.asStateFlow()
    
    private val _currentSetIndex = MutableStateFlow(1)
    val currentSetIndex: StateFlow<Int> = _currentSetIndex.asStateFlow()
    
    private val _nextActionText = MutableStateFlow("Recupero")
    val nextActionText: StateFlow<String> = _nextActionText.asStateFlow()
    
    private val _currentExercise = MutableStateFlow<WorkoutExercise?>(null)

    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _timerActive = MutableStateFlow(false)
    val timerActive: StateFlow<Boolean> = _timerActive.asStateFlow()
    
    // Health Connect State
    private val _todaySteps = MutableStateFlow<Long>(0)
    val todaySteps: StateFlow<Long> = _todaySteps.asStateFlow()
    
    private val _todayCalories = MutableStateFlow<Double>(0.0)
    val todayCalories: StateFlow<Double> = _todayCalories.asStateFlow()

    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        val payload = String(messageEvent.data, java.nio.charset.StandardCharsets.UTF_8)
        when (messageEvent.path) {
            "/calisthenics/set_completed" -> {
                // "reps|weight"
                val parts = payload.split("|")
                if (parts.size == 2) {
                    val reps = parts[0].toIntOrNull() ?: 0
                    val weight = parts[1].toFloatOrNull() ?: 0f
                    _currentExercise.value?.let { ex ->
                        logSet(ex, _currentSetIndex.value, reps, weight) {}
                    }
                }
            }
            "/calisthenics/adjust_timer" -> {
                val delta = payload.toIntOrNull() ?: 0
                adjustTimer(delta)
            }
            "/calisthenics/request_programs" -> {
                viewModelScope.launch {
                    val programsList = programs.value
                    if (programsList.isNotEmpty()) {
                        val payloadStr = programsList.joinToString("|") { "${it.id}:${it.name}" }
                        sendToWear("/calisthenics/programs_list", payloadStr)
                    }
                }
            }
            "/calisthenics/start_program" -> {
                val programId = payload.toLongOrNull() ?: -1L
                if (programId != -1L) {
                    viewModelScope.launch {
                        val program = programs.value.find { it.id == programId }
                        if (program != null) {
                            startWorkoutSession(program)
                        }
                    }
                }
            }
            "/calisthenics/finish_workout" -> {
                val save = payload == "yes"
                viewModelScope.launch {
                    if (save) {
                        finishWorkout()
                    } else {
                        discardWorkout()
                    }
                }
            }
        }
    }

    init {
        messageClient.addListener(messageListener)
        updateWearNodes()
        
        WorkoutTimerService.onAdjustTimer = { delta ->
            adjustTimer(delta)
        }
        
        // Start Global Timer Coroutine
        viewModelScope.launch {
            while (true) {
                if (_timerActive.value && _timerSeconds.value > 0) {
                    delay(1000L)
                    _timerSeconds.value -= 1
                    
                    // Rimosso l'aggiornamento per-secondo per permettere al Chronometer di sistema di funzionare fluido
                    
                    if (_timerSeconds.value == 15) {
                        sendToWear("/calisthenics/timer_warning", "")
                    }

                    if (_timerSeconds.value <= 0) {
                        _timerActive.value = false
                        stopTimerService()
                        sendToWear("/calisthenics/stop_timer", "")
                        sendToWear("/calisthenics/timer_finished", "")
                        playTimerFinishedAlert()
                    }
                } else {
                    delay(100L)
                }
            }
        }
    }

    private fun startTimerService() {
        val context = getApplication<Application>()
        val intent = Intent(context, WorkoutTimerService::class.java).apply {
            action = WorkoutTimerService.ACTION_START_TIMER
            putExtra(WorkoutTimerService.EXTRA_SECONDS, _timerSeconds.value)
            putExtra(WorkoutTimerService.EXTRA_NEXT_ACTION, _nextActionText.value)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    private fun updateTimerService() {
        val context = getApplication<Application>()
        val intent = Intent(context, WorkoutTimerService::class.java).apply {
            action = WorkoutTimerService.ACTION_UPDATE_TIMER
            putExtra(WorkoutTimerService.EXTRA_SECONDS, _timerSeconds.value)
            putExtra(WorkoutTimerService.EXTRA_NEXT_ACTION, _nextActionText.value)
        }
        context.startService(intent)
    }

    private fun stopTimerService() {
        val context = getApplication<Application>()
        val intent = Intent(context, WorkoutTimerService::class.java).apply {
            action = WorkoutTimerService.ACTION_STOP_TIMER
        }
        context.startService(intent)
    }
    
    private fun updateWearNodes() {
        val nodeClient = Wearable.getNodeClient(getApplication<Application>())
        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            _wearConnectedNodes.value = nodes.map { it.id }
        }
    }

    private fun sendToWear(path: String, payload: String) {
        viewModelScope.launch {
            try {
                val nodes = nodeClient.connectedNodes.await()
                val data = payload.toByteArray(java.nio.charset.StandardCharsets.UTF_8)
                nodes.forEach { node ->
                    messageClient.sendMessage(node.id, path, data).await()
                }
            } catch (e: Exception) {}
        }
    }

    override fun onCleared() {
        super.onCleared()
        WorkoutTimerService.onAdjustTimer = null
        stopTimerService()
        messageClient.removeListener(messageListener)
    }
    
    private fun playTimerFinishedAlert() {
        val context = getApplication<Application>()
        if (vibrationEnabled.value) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    val vibrator = vibratorManager.defaultVibrator
                    val effect = VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    vibrator.vibrate(500)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        if (soundEnabled.value) {
            try {
                val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val r = MediaPlayer.create(context, notification)
                r.start()
                r.setOnCompletionListener { it.release() }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun setTimer(seconds: Int) {
        _timerSeconds.value = seconds
        _timerActive.value = true
        startTimerService()
        sendToWear("/calisthenics/start_timer", _nextActionText.value)
    }
    
    fun adjustTimer(delta: Int) {
        _timerSeconds.value = maxOf(0, _timerSeconds.value + delta)
        if (_timerSeconds.value == 0) {
            _timerActive.value = false
            stopTimerService()
            sendToWear("/calisthenics/stop_timer", "")
        } else {
            updateTimerService()
        }
    }
    
    fun stopTimer() {
        _timerSeconds.value = 0
        _timerActive.value = false
        stopTimerService()
        sendToWear("/calisthenics/stop_timer", "")
    }
    
    fun finishWorkout(notes: String? = null) {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                val duration = (System.currentTimeMillis() - currentWorkoutStartTime) / 1000
                dao.updateWorkoutHistoryDetails(currentWorkoutHistoryId, duration, notes)
            }
            _activeProgramId.value = null
            stopTimer()
            currentWorkoutHistoryId = -1L
            sendToWear("/calisthenics/start_exercise", "Nessun esercizio attivo|0")
        }
    }

    fun discardWorkout() {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                dao.deleteWorkoutHistoryById(currentWorkoutHistoryId)
            }
            _activeProgramId.value = null
            stopTimer()
            currentWorkoutHistoryId = -1L
            sendToWear("/calisthenics/start_exercise", "Nessun esercizio attivo|0")
        }
    }
    
    fun setCurrentExerciseForWear(exercise: WorkoutExercise) {
        _currentExercise.value = exercise
        val currentSet = _currentSetIndex.value
        val totalSets = exercise.sets
        val actualNotes = savedExercises.value.find { it.name == exercise.exerciseName }?.notes?.takeIf { it.isNotBlank() } ?: exercise.notes
        val notesBase64 = android.util.Base64.encodeToString(actualNotes.toByteArray(), android.util.Base64.NO_WRAP)
        sendToWear("/calisthenics/start_exercise", "${exercise.exerciseName}|${exercise.repsTarget}|$currentSet|$totalSets|$notesBase64")
    }

    // Health Connect API
    
    fun clearHistoryAndStats() {
        viewModelScope.launch {
            dao.clearAllHistory()
            dao.clearAllLogs()
        }
    }

    fun fetchHealthData() {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val availabilityStatus = HealthConnectClient.getSdkStatus(context)
                if (availabilityStatus == HealthConnectClient.SDK_AVAILABLE) {
                    val healthConnectClient = HealthConnectClient.getOrCreate(context)
                    
                    val permissions = setOf(
                        androidx.health.connect.client.permission.HealthPermission.getReadPermission(StepsRecord::class),
                        androidx.health.connect.client.permission.HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
                    )
                    
                    val granted = healthConnectClient.permissionController.getGrantedPermissions()
                    if (granted.containsAll(permissions)) {
                        val todayStart = ZonedDateTime.now(ZoneId.systemDefault()).truncatedTo(java.time.temporal.ChronoUnit.DAYS).toInstant()
                        val now = Instant.now()
                        val timeRangeFilter = TimeRangeFilter.between(todayStart, now)
                        
                        // Read Steps
                        val stepsRequest = ReadRecordsRequest(
                            recordType = StepsRecord::class,
                            timeRangeFilter = timeRangeFilter
                        )
                        val stepsResponse = healthConnectClient.readRecords(stepsRequest)
                        _todaySteps.value = stepsResponse.records.sumOf { it.count }
                        
                        // Read Calories
                        val caloriesRequest = ReadRecordsRequest(
                            recordType = TotalCaloriesBurnedRecord::class,
                            timeRangeFilter = timeRangeFilter
                        )
                        val caloriesResponse = healthConnectClient.readRecords(caloriesRequest)
                        _todayCalories.value = caloriesResponse.records.sumOf { it.energy.inKilocalories }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Modalità Allenamento DB
    private var currentWorkoutHistoryId: Long = -1L
    private var currentWorkoutStartTime: Long = 0L

    suspend fun startWorkoutSession(program: Program): Long {
        _activeProgramId.value = program.id
        val history = WorkoutHistory(
            programId = program.id,
            date = System.currentTimeMillis(),
            programNameSnapshot = program.name
        )
        currentWorkoutStartTime = System.currentTimeMillis()
        currentWorkoutHistoryId = dao.insertWorkoutHistory(history)
        
        // Initialize state
        val exercises = dao.getExercisesForProgramSync(program.id)
        _workoutExercises.value = exercises
        _currentExerciseIndex.value = 0
        _currentSetIndex.value = 1
        _nextActionText.value = "Inizio Allenamento"
        if (exercises.isNotEmpty()) {
            _currentExercise.value = exercises.first()
            setCurrentExerciseForWear(exercises.first())
        }
        
        return currentWorkoutHistoryId
    }

    fun advanceWorkoutState(completedExerciseId: Long, completedSetNumber: Int) {
        val exercises = _workoutExercises.value
        val currentIndex = exercises.indexOfFirst { it.id == completedExerciseId }
        
        if (currentIndex != -1) {
            val currentEx = exercises[currentIndex]
            
            // Se abbiamo finito tutte le serie di questo esercizio
            if (completedSetNumber >= currentEx.sets) {
                val nextIndex = currentIndex + 1
                if (nextIndex < exercises.size) {
                    val nextEx = exercises[nextIndex]
                    _currentExerciseIndex.value = nextIndex
                    _currentSetIndex.value = 1
                    _currentExercise.value = nextEx
                    _nextActionText.value = "Serie 1 di ${nextEx.sets} di ${nextEx.exerciseName}\nTarget: ${nextEx.repsTarget} reps"
                    setCurrentExerciseForWear(nextEx)
                } else {
                    _nextActionText.value = "Allenamento Completato!"
                    sendToWear("/calisthenics/start_exercise", "Finito!|0|0|0|")
                    sendToWear("/calisthenics/stop_timer", "")
                }
            } else {
                _currentExerciseIndex.value = currentIndex
                _currentSetIndex.value = completedSetNumber + 1
                _currentExercise.value = currentEx
                _nextActionText.value = "Serie ${completedSetNumber + 1} di ${currentEx.sets} di ${currentEx.exerciseName}\nTarget: ${currentEx.repsTarget} reps"
                setCurrentExerciseForWear(currentEx)
            }
        }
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
            
            advanceWorkoutState(exercise.id, setNumber)
            if (_nextActionText.value != "Allenamento Completato!") {
                setTimer(exercise.restTimeSeconds)
            }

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

    // Metodi CRUD esistenti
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
    
    fun getAllWorkoutHistories() = dao.getAllWorkoutHistories() // We need this in DAO

    fun createProgram(name: String, notes: String) {
        viewModelScope.launch {
            repository.insertProgram(Program(name = name, notes = notes))
        }
    }
    
    fun updateProgram(program: Program) {
        viewModelScope.launch {
            repository.updateProgram(program)
        }
    }
    
    fun deleteProgram(program: Program) {
        viewModelScope.launch {
            repository.deleteProgram(program)
        }
    }

    fun addExerciseToProgram(
        programId: Long,
        exerciseName: String,
        sets: Int,
        repsTarget: Int,
        weightTarget: Float,
        restTimeSeconds: Int,
        orderIndex: Int = 0,
        muscleGroup: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val exercise = WorkoutExercise(
                programId = programId,
                exerciseName = exerciseName,
                sets = sets,
                repsTarget = repsTarget,
                weightTarget = weightTarget,
                restTimeSeconds = restTimeSeconds,
                orderIndex = orderIndex,
                muscleGroup = muscleGroup,
                notes = notes
            )
            repository.insertExercise(exercise)
        }
    }
    
    fun updateExercise(exercise: WorkoutExercise) {
        viewModelScope.launch {
            repository.updateExercise(exercise)
        }
    }
    
    fun deleteExercise(exercise: WorkoutExercise) {
        viewModelScope.launch {
            repository.deleteExercise(exercise)
        }
    }
    
    fun reorderExercises(exercises: List<WorkoutExercise>) {
        viewModelScope.launch {
            val updated = exercises.mapIndexed { index, ex -> 
                ex.copy(orderIndex = index)
            }
            repository.updateExercises(updated)
        }
    }
    
    fun exportDataToCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.bufferedWriter().use { writer ->
                        writer.write("Data,Programma,Esercizio,Serie,Reps,Peso\n")
                        
                        val histories = dao.getAllWorkoutHistoriesSync() // Requires DAO update
                        val allLogs = dao.getAllExerciseLogsSync() // Requires DAO update
                        
                        val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                            .withZone(java.time.ZoneId.systemDefault())

                        for (history in histories) {
                            val logs = allLogs.filter { it.workoutHistoryId == history.id }
                            val dateStr = formatter.format(java.time.Instant.ofEpochMilli(history.date))
                            
                            for (log in logs) {
                                writer.write("$dateStr,${history.programNameSnapshot},${log.exerciseNameSnapshot},${log.setNumber},${log.repsDone},${log.weightUsed}\n")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    fun fetchWeather(context: android.content.Context) {
        _weatherState.value = _weatherState.value.copy(isLoading = true)
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            val fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    viewModelScope.launch {
                        val weather = weatherRepository.fetchWeather(location.latitude, location.longitude)
                        _weatherState.value = weather
                    }
                } else {
                    _weatherState.value = _weatherState.value.copy(isLoading = false, error = "Posizione non disponibile")
                }
            }.addOnFailureListener {
                _weatherState.value = _weatherState.value.copy(isLoading = false, error = "Errore posizione")
            }
        } else {
            _weatherState.value = _weatherState.value.copy(isLoading = false, error = "Permesso negato")
        }
    }

    fun insertSavedExercise(name: String, muscleGroup: String, notes: String = "") { 
        viewModelScope.launch { 
            repository.insertSavedExercise(com.example.calisthenicsapp.data.entities.SavedExercise(name, muscleGroup, notes)) 
        } 
    }

    fun updateSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise) {
        viewModelScope.launch {
            repository.updateSavedExercise(exercise)
        }
    }
}
