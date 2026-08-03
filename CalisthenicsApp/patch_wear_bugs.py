file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# 1. Fix setNumber mockato per ora
if "logSet(ex, 1 /* setNumber mockato per ora */, reps, weight) {}" in content:
    content = content.replace(
        "logSet(ex, 1 /* setNumber mockato per ora */, reps, weight) {}",
        "logSet(ex, _currentSetIndex.value, reps, weight) {}"
    )

# 2. Fix Lazily to Eagerly for savedExercises
if "repository.allSavedExercises.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())" in content:
    content = content.replace(
        "repository.allSavedExercises.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())",
        "repository.allSavedExercises.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
