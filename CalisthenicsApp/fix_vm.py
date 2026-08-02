import os
import shutil

filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\viewmodel\CalisthenicsViewModel.kt'

shutil.copyfile('CalisthenicsViewModel_backup.kt', filepath)

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Imports
if 'import kotlinx.coroutines.tasks.await' not in content:
    content = content.replace('import kotlinx.coroutines.launch', 'import kotlinx.coroutines.launch\nimport kotlinx.coroutines.tasks.await\nimport kotlinx.coroutines.flow.asStateFlow')

# 2. NodeClient & Weather
if 'private val nodeClient' not in content:
    content = content.replace(
        'private val messageClient: MessageClient = Wearable.getMessageClient(application)',
        '''private val messageClient: MessageClient = Wearable.getMessageClient(application)
    private val nodeClient: com.google.android.gms.wearable.NodeClient = Wearable.getNodeClient(application)
    private val weatherRepository = com.example.calisthenicsapp.data.WeatherRepository()
    private val _weatherState = MutableStateFlow(com.example.calisthenicsapp.data.WeatherState())
    val weatherState: StateFlow<com.example.calisthenicsapp.data.WeatherState> = _weatherState.asStateFlow()'''
    )

# 3. startWorkoutSession (to track start time)
if 'private var currentWorkoutStartTime' not in content:
    content = content.replace(
        'private var currentWorkoutHistoryId: Long = -1L',
        'private var currentWorkoutHistoryId: Long = -1L\n    private var currentWorkoutStartTime: Long = 0L'
    )
    content = content.replace(
        'currentWorkoutHistoryId = dao.insertWorkoutHistory(history)',
        'currentWorkoutStartTime = System.currentTimeMillis()\n        currentWorkoutHistoryId = dao.insertWorkoutHistory(history)'
    )

# 4. finishWorkout (to accept notes and update)
old_finish = '''    fun finishWorkout() {
        _activeProgramId.value = null
        stopTimer()
        currentWorkoutHistoryId = -1L
        sendToWear("/calisthenics/start_exercise", "Finito!|0")
    }'''

new_finish = '''    fun finishWorkout(notes: String? = null) {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                val duration = (System.currentTimeMillis() - currentWorkoutStartTime) / 1000
                dao.updateWorkoutHistoryNotesAndDuration(currentWorkoutHistoryId, notes, duration)
            }
            _activeProgramId.value = null
            stopTimer()
            currentWorkoutHistoryId = -1L
            sendToWear("/calisthenics/start_exercise", "Finito!|0")
        }
    }'''
content = content.replace(old_finish, new_finish)

# 5. addExerciseToProgram
old_add = '''    fun addExerciseToProgram(
        programId: Long,
        exerciseName: String,
        sets: Int,
        repsTarget: Int,
        weightTarget: Float,
        restTimeSeconds: Int
    ) {'''
new_add = '''    fun addExerciseToProgram(
        programId: Long,
        exerciseName: String,
        sets: Int,
        repsTarget: Int,
        weightTarget: Float,
        restTimeSeconds: Int,
        muscleGroup: String = ""
    ) {'''
content = content.replace(old_add, new_add)

old_add_body = '''            val ex = WorkoutExercise(
                programId = programId,
                exerciseName = exerciseName,
                sets = sets,
                repsTarget = repsTarget,
                weightTarget = weightTarget,
                restTimeSeconds = restTimeSeconds
            )'''
new_add_body = '''            val ex = WorkoutExercise(
                programId = programId,
                exerciseName = exerciseName,
                sets = sets,
                repsTarget = repsTarget,
                weightTarget = weightTarget,
                restTimeSeconds = restTimeSeconds,
                muscleGroup = muscleGroup
            )'''
content = content.replace(old_add_body, new_add_body)

# 6. clearHistoryAndStats
if 'fun clearHistoryAndStats()' not in content:
    clear_methods = '''
    fun clearHistoryAndStats() {
        viewModelScope.launch {
            dao.clearAllHistory()
            dao.clearAllLogs()
        }
    }
'''
    content = content.replace('fun fetchHealthData() {', clear_methods + '\n    fun fetchHealthData() {')

# 7. sendToWear await
old_send = '''    private fun sendToWear(path: String, payload: String) {
        val data = payload.toByteArray(java.nio.charset.StandardCharsets.UTF_8)
        _wearConnectedNodes.value.forEach { nodeId ->
            messageClient.sendMessage(nodeId, path, data)
        }
    }'''
new_send = '''    private fun sendToWear(path: String, payload: String) {
        viewModelScope.launch {
            try {
                val nodes = nodeClient.connectedNodes.await()
                val data = payload.toByteArray(java.nio.charset.StandardCharsets.UTF_8)
                nodes.forEach { node ->
                    messageClient.sendMessage(node.id, path, data).await()
                }
            } catch (e: Exception) {}
        }
    }'''
content = content.replace(old_send, new_send)

# 8. fetchWeather
if 'fun fetchWeather(' not in content:
    fetch_weather = '''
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
'''
    content = content.rsplit('}', 1)[0] + fetch_weather + '\n}'

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)

print("Done")
