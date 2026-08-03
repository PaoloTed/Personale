import os

# 1. SavedExercise.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/entities/SavedExercise.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "val notes: String = \"\"" not in content:
    content = content.replace(
        "val muscleGroup: String",
        "val muscleGroup: String,\n    val notes: String = \"\""
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

# 2. WorkoutExercise.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/entities/WorkoutExercise.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "val notes: String = \"\"" not in content:
    content = content.replace(
        "val muscleGroup: String = \"Altro\"",
        "val muscleGroup: String = \"Altro\",\n    val notes: String = \"\""
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

# 3. AppDatabase.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/AppDatabase.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "MIGRATION_4_5" not in content:
    content = content.replace("version = 4", "version = 5")
    migration = \"\"\"
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE saved_exercises ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE workout_exercises ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
            }
        }
\"\"\"
    content = content.replace("val MIGRATION_3_4 =", migration + "\n        val MIGRATION_3_4 =")
    content = content.replace("MIGRATION_3_4)", "MIGRATION_3_4, MIGRATION_4_5)")
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

# 4. CalisthenicsDao.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/dao/CalisthenicsDao.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "updateSavedExercise(" not in content:
    content = content.replace(
        "suspend fun insertSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise)",
        "suspend fun insertSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise)\n\n    @Update\n    suspend fun updateSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise)"
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

# 5. CalisthenicsRepository.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/data/CalisthenicsRepository.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "updateSavedExercise(" not in content:
    content = content.replace(
        "suspend fun insertSavedExercise(exercise: SavedExercise) = dao.insertSavedExercise(exercise)",
        "suspend fun insertSavedExercise(exercise: SavedExercise) = dao.insertSavedExercise(exercise)\n    suspend fun updateSavedExercise(exercise: SavedExercise) = dao.updateSavedExercise(exercise)"
    )
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
        
# 6. CalisthenicsViewModel.kt
file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
if "updateSavedExercise(" not in content:
    content = content.replace(
        "fun insertSavedExercise(name: String, muscleGroup: String) {",
        "fun insertSavedExercise(name: String, muscleGroup: String, notes: String = \"\") { \n        viewModelScope.launch { \n            repository.insertSavedExercise(com.example.calisthenicsapp.data.entities.SavedExercise(name, muscleGroup, notes)) \n        } \n    }\n\n    fun updateSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise) {\n        viewModelScope.launch {\n            repository.updateSavedExercise(exercise)\n        }\n    }\n\n    // dummy replace for insertSavedExercise(name"
    )
    # Fix the dummy replace above by a proper replace:
    
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()
    
# We will just rewrite the insertSavedExercise function correctly.
content = content.replace(
\"\"\"    fun insertSavedExercise(name: String, muscleGroup: String) { 
        viewModelScope.launch { 
            repository.insertSavedExercise(com.example.calisthenicsapp.data.entities.SavedExercise(name, muscleGroup)) 
        } 
    }\"\"\",
\"\"\"    fun insertSavedExercise(name: String, muscleGroup: String, notes: String = "") { 
        viewModelScope.launch { 
            repository.insertSavedExercise(com.example.calisthenicsapp.data.entities.SavedExercise(name, muscleGroup, notes)) 
        } 
    }

    fun updateSavedExercise(exercise: com.example.calisthenicsapp.data.entities.SavedExercise) {
        viewModelScope.launch {
            repository.updateSavedExercise(exercise)
        }
    }\"\"\"
)

if "notes: String =" not in content.replace("notes: String = \"\"", ""):
    # Update addExerciseToProgram
    content = content.replace(
        "muscleGroup: String = \"Altro\"",
        "muscleGroup: String = \"Altro\", notes: String = \"\""
    )
    content = content.replace(
        "muscleGroup = muscleGroup",
        "muscleGroup = muscleGroup, notes = notes"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

print("DB layer patched successfully.")
