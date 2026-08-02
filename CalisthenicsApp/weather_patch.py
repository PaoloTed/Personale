import os
filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\viewmodel\CalisthenicsViewModel.kt'

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Add WeatherRepository property
if 'weatherRepository' not in content:
    content = content.replace(
        'private val settingsRepository = SettingsRepository(application)',
        'private val settingsRepository = SettingsRepository(application)\n    private val weatherRepository = com.example.calisthenicsapp.data.WeatherRepository()\n    private val _weatherState = kotlinx.coroutines.flow.MutableStateFlow(com.example.calisthenicsapp.data.WeatherState())\n    val weatherState: kotlinx.coroutines.flow.StateFlow<com.example.calisthenicsapp.data.WeatherState> = _weatherState.asStateFlow()'
    )

if 'import kotlinx.coroutines.flow.asStateFlow' not in content:
    content = content.replace('import kotlinx.coroutines.flow.StateFlow', 'import kotlinx.coroutines.flow.StateFlow\nimport kotlinx.coroutines.flow.asStateFlow')

# Add fetchWeather method
if 'fetchWeather' not in content:
    fetch_method = '''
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
    content = content.rsplit('}', 1)[0] + fetch_method + '\n}'

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
