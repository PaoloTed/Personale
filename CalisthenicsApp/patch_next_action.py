import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text1 = '_nextActionText.value = "Serie 1 di ${nextEx.sets} di ${nextEx.exerciseName}"'
good_text1 = '_nextActionText.value = "Serie 1 di ${nextEx.sets} di ${nextEx.exerciseName}\\nTarget: ${nextEx.repsTarget} reps"'

bad_text2 = '_nextActionText.value = "Serie ${completedSetNumber + 1} di ${currentEx.sets} di ${currentEx.exerciseName}"'
good_text2 = '_nextActionText.value = "Serie ${completedSetNumber + 1} di ${currentEx.sets} di ${currentEx.exerciseName}\\nTarget: ${currentEx.repsTarget} reps"'

if bad_text1 in content and bad_text2 in content:
    content = content.replace(bad_text1, good_text1)
    content = content.replace(bad_text2, good_text2)
    print("Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
