import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/workout/WorkoutScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """    val currentExerciseIndex by viewModel.currentExerciseIndex.collectAsState()
    val currentSetIndex by viewModel.currentSetIndex.collectAsState()
    val nextActionText by viewModel.nextActionText.collectAsState()

    Scaffold("""

good_text = """    val currentExerciseIndex by viewModel.currentExerciseIndex.collectAsState()
    val currentSetIndex by viewModel.currentSetIndex.collectAsState()
    val nextActionText by viewModel.nextActionText.collectAsState()

    LaunchedEffect(nextActionText) {
        if (nextActionText == "Allenamento Completato!") {
            showFinishDialog = true
        }
    }

    Scaffold("""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed WorkoutScreen LaunchedEffect!")
else:
    print("Not found WorkoutScreen LaunchedEffect")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

