import base64

file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# find:
# sendToWear("/calisthenics/start_exercise", "|||")
# replace:
# val notesBase64 = android.util.Base64.encodeToString(exercise.notes.toByteArray(), android.util.Base64.NO_WRAP)
# sendToWear("/calisthenics/start_exercise", "||||")

if "sendToWear(\"/calisthenics/start_exercise\", \"\|\|\|\\")" in content:
    content = content.replace(
        "sendToWear(\"/calisthenics/start_exercise\", \"\|\|\|\\")",
        "val notesBase64 = android.util.Base64.encodeToString(exercise.notes.toByteArray(), android.util.Base64.NO_WRAP)\n        sendToWear(\"/calisthenics/start_exercise\", \"\|\|\|\|\\")"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

print("ViewModel patched.")
