import os

filepath = r'c:\Users\Paolo Tedesco\OneDrive - Assa Abloy Inc\Desktop\Universita\Personale\Allenamento\Personale\CalisthenicsApp\app\src\main\java\com\example\calisthenicsapp\ui\programs\ProgramDetailScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Add imports for autocomplete and RadarChart
imports_to_add = """
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.IconButton
import com.example.calisthenicsapp.ui.components.RadarChart
import com.example.calisthenicsapp.data.entities.SavedExercise
"""
if "import androidx.compose.material3.ExposedDropdownMenuBox" not in content:
    content = content.replace('import androidx.compose.material3.*', 'import androidx.compose.material3.*\n' + imports_to_add)

# Change AddExerciseDialog signature
old_dialog_sig = """fun AddExerciseDialog(
    initialExercise: WorkoutExercise? = null,
    onDismiss: () -> Unit, 
    onConfirm: (name: String, sets: Int, reps: Int, weight: Float, rest: Int, muscleGroup: String) -> Unit
)"""
new_dialog_sig = """fun AddExerciseDialog(
    initialExercise: WorkoutExercise? = null,
    savedExercises: List<SavedExercise>,
    onDismiss: () -> Unit, 
    onConfirm: (name: String, sets: Int, reps: Int, weight: Float, rest: Int, muscleGroup: String) -> Unit,
    onSaveExercise: (String, String) -> Unit
)"""
content = content.replace(old_dialog_sig, new_dialog_sig)

# Change AddExerciseDialog UI
old_dialog_ui = """                CustomTextField("Nome Esercizio", name) { name = it }"""
new_dialog_ui = """                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Esercizio", color = TextGray) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        trailingIcon = {
                            val isExisting = savedExercises.any { it.name.equals(name, ignoreCase = true) }
                            if (name.isNotBlank() && !isExisting) {
                                IconButton(onClick = { onSaveExercise(name, muscleGroup) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Salva", tint = NeonLime)
                                }
                            } else {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            }
                        }
                    )
                    if (savedExercises.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            val filtered = savedExercises.filter { it.name.contains(name, ignoreCase = true) }
                            filtered.forEach { savedEx ->
                                DropdownMenuItem(
                                    text = { Text(savedEx.name) },
                                    onClick = {
                                        name = savedEx.name
                                        muscleGroup = savedEx.muscleGroup
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }"""
content = content.replace(old_dialog_ui, new_dialog_ui)

# Pass savedExercises and Radar Chart in ProgramDetailScreen
old_screen_sig = """    val exercisesFlow by viewModel.getExercisesForProgram(programId).collectAsState(initial = emptyList())"""
new_screen_sig = """    val exercisesFlow by viewModel.getExercisesForProgram(programId).collectAsState(initial = emptyList())
    val savedExercises by viewModel.savedExercises.collectAsState()"""
content = content.replace(old_screen_sig, new_screen_sig)

# Add Radar Chart inside LazyColumn
old_lazy = """            LazyColumn(
                state = listState,"""
new_lazy = """            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Radar Chart
                if (exercises.isNotEmpty()) {
                    item {
                        val muscleData = exercises.groupBy { it.muscleGroup }
                                                  .mapValues { it.value.size.toFloat() }
                        // Ensure all basic groups are present even if 0
                        val allGroups = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Altro")
                        val fullData = allGroups.associateWith { muscleData[it] ?: 0f }
                        val maxVal = fullData.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
                        
                        RadarChart(
                            data = fullData,
                            modifier = Modifier.fillMaxWidth().height(250.dp),
                            maxValue = maxVal
                        )
                    }
                }
                
                itemsIndexed(exercises, key = { _, ex -> ex.id }) {"""

# Because the LazyColumn signature and items Indexed are split differently in the current file, I will replace the exact chunk:
old_lazy_chunk = """            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(exercises, key = { _, ex -> ex.id }) {"""
content = content.replace(old_lazy_chunk, new_lazy)

# Update the call to AddExerciseDialog
old_dialog_call = """        AddExerciseDialog(
            initialExercise = exerciseToEdit,
            onDismiss = { showAddExerciseDialog = false; exerciseToEdit = null },
            onConfirm = { n, s, r, w, re, mg ->"""
new_dialog_call = """        AddExerciseDialog(
            initialExercise = exerciseToEdit,
            savedExercises = savedExercises,
            onDismiss = { showAddExerciseDialog = false; exerciseToEdit = null },
            onConfirm = { n, s, r, w, re, mg ->"""
content = content.replace(old_dialog_call, new_dialog_call)

# Add onSaveExercise callback
old_dialog_call_end = """                showAddExerciseDialog = false
                exerciseToEdit = null
            }
        )"""
new_dialog_call_end = """                showAddExerciseDialog = false
                exerciseToEdit = null
            },
            onSaveExercise = { n, mg -> viewModel.insertSavedExercise(n, mg) }
        )"""
content = content.replace(old_dialog_call_end, new_dialog_call_end)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Patch applied to ProgramDetailScreen.kt")
