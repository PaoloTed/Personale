import re

file_viewmodel = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_viewmodel, "r", encoding="utf-8") as f:
    content_vm = f.read()

# 1. Remove setTimer from set_completed
if "logSet(ex, _currentSetIndex.value, reps, weight) {}\n                        setTimer(ex.restTimeSeconds)" in content_vm:
    content_vm = content_vm.replace(
        "logSet(ex, _currentSetIndex.value, reps, weight) {}\n                        setTimer(ex.restTimeSeconds)",
        "logSet(ex, _currentSetIndex.value, reps, weight) {}"
    )

# 2. Add Finito and stop_timer to advanceWorkoutState
if "_nextActionText.value = \"Allenamento Completato!\"\n                }" in content_vm:
    content_vm = content_vm.replace(
        "_nextActionText.value = \"Allenamento Completato!\"\n                }",
        "_nextActionText.value = \"Allenamento Completato!\"\n                    sendToWear(\"/calisthenics/start_exercise\", \"Finito!|0|0|0|\")\n                    sendToWear(\"/calisthenics/stop_timer\", \"\")\n                }"
    )

# 3. Add setTimer to logSet
if "advanceWorkoutState(exercise.id, setNumber)" in content_vm:
    content_vm = content_vm.replace(
        "advanceWorkoutState(exercise.id, setNumber)\n\n            // Aggiornamento progressione",
        "advanceWorkoutState(exercise.id, setNumber)\n            if (_nextActionText.value != \"Allenamento Completato!\") {\n                setTimer(exercise.restTimeSeconds)\n            }\n\n            // Aggiornamento progressione"
    )

with open(file_viewmodel, "w", encoding="utf-8") as f:
    f.write(content_vm)

file_workout = "app/src/main/java/com/example/calisthenicsapp/ui/workout/WorkoutScreen.kt"
with open(file_workout, "r", encoding="utf-8") as f:
    content_wo = f.read()

# 4. Remove setTimer from WorkoutScreen
if "viewModel.setTimer(exercise.restTimeSeconds)" in content_wo:
    content_wo = content_wo.replace(
        "viewModel.setTimer(exercise.restTimeSeconds)",
        "// Timer is now handled automatically by logSet"
    )

with open(file_workout, "w", encoding="utf-8") as f:
    f.write(content_wo)

file_wear = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_wear, "r", encoding="utf-8") as f:
    content_wear = f.read()

# 5. Add isTimerActive = false to start_exercise in Wear app
if "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1" in content_wear:
    content_wear = content_wear.replace(
        "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1\n                        currentNotes",
        "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1\n                        isTimerActive = false\n                        currentNotes"
    )

with open(file_wear, "w", encoding="utf-8") as f:
    f.write(content_wear)

print("Patch applied successfully.")
