import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """fun WearApp(
    isTimerActive: Boolean,
    currentNotes: String,
    currentExercise: String,
    repsDone: Int,
    currentSet: Int,
    totalSets: Int,
    nextActionText: String,
    programsList: List<Pair<Long, String>>,
    onRepsChanged: (Int) -> Unit,
    onSetCompleted: () -> Unit,
    onTimerAdjust: (Int) -> Unit,
    onProgramSelected: (Long) -> Unit
) {"""

good_text = """fun WearApp(
    isTimerActive: Boolean,
    currentNotes: String,
    currentExercise: String,
    repsDone: Int,
    currentSet: Int,
    totalSets: Int,
    nextActionText: String,
    programsList: List<Pair<Long, String>>,
    onRepsChanged: (Int) -> Unit,
    onSetCompleted: () -> Unit,
    onTimerAdjust: (Int) -> Unit,
    onProgramSelected: (Long) -> Unit,
    onWorkoutFinished: (Boolean) -> Unit
) {"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed WearApp signature!")
else:
    print("Not found WearApp signature")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

