import os
filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\viewmodel\CalisthenicsViewModel.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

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
}
'''
if 'fun fetchWeather' not in content:
    content = content.rsplit('}', 1)[0] + fetch_method
with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
