file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# 1. Update setCurrentExerciseForWear to use global notes
if "val notesBase64 = android.util.Base64.encodeToString(exercise.notes.toByteArray(), android.util.Base64.NO_WRAP)" in content:
    content = content.replace(
        "val notesBase64 = android.util.Base64.encodeToString(exercise.notes.toByteArray(), android.util.Base64.NO_WRAP)",
        "val actualNotes = savedExercises.value.find { it.name == exercise.exerciseName }?.notes?.takeIf { it.isNotBlank() } ?: exercise.notes\n        val notesBase64 = android.util.Base64.encodeToString(actualNotes.toByteArray(), android.util.Base64.NO_WRAP)"
    )

# 2. Add setCurrentExerciseForWear in startWorkoutSession
if "_currentExercise.value = exercises.first()\n        }" in content:
    content = content.replace(
        "_currentExercise.value = exercises.first()\n        }",
        "_currentExercise.value = exercises.first()\n            setCurrentExerciseForWear(exercises.first())\n        }"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
