filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\ui\programs\ProgramsListScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

weather_widget = '''
@Composable
fun WeatherWidget(weatherState: com.example.calisthenicsapp.data.WeatherState) {
    if (weatherState.isLoading) {
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonBlue)
            }
        }
        return
    }

    if (weatherState.error != null) {
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NeonLime),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${weatherState.temperature}°C",
                    style = MaterialTheme.typography.headlineLarge,
                    color = DarkBackground,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (weatherState.isRaining) "Pioggia" else if (weatherState.isDay) "Soleggiato" else "Sereno",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Tramonto: ${weatherState.sunsetTime}",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Probabilità pioggia: ${weatherState.rainProbability}%",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
'''
if 'fun WeatherWidget' not in content:
    content += '\n' + weather_widget

content = content.replace(
    'val todayCalories by viewModel.todayCalories.collectAsState()',
    'val todayCalories by viewModel.todayCalories.collectAsState()\n    val weatherState by viewModel.weatherState.collectAsState()'
)

content = content.replace(
    'val haptic = LocalHapticFeedback.current',
    'val context = androidx.compose.ui.platform.LocalContext.current\n    val haptic = LocalHapticFeedback.current'
)

launcher_code = '''
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.fetchWeather(context)
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.fetchHealthData()
        locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
    }
'''
old_launched = '''
    LaunchedEffect(Unit) {
        viewModel.fetchHealthData()
    }
'''
content = content.replace(old_launched.strip(), launcher_code.strip())

widget_usage = '''
        item {
            HeaderSection(onImportClick = { csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values")) })
        }
        
        item {
            WeatherWidget(weatherState)
        }
'''
content = content.replace(
    'item {\n            HeaderSection(onImportClick = { csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values")) })\n        }',
    widget_usage.strip()
)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
