file_wear = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_wear, "r", encoding="utf-8") as f:
    content_wear = f.read()

if "isTimerActive = false\n                        currentNotes" in content_wear:
    content_wear = content_wear.replace(
        "isTimerActive = false\n                        currentNotes",
        "currentNotes"
    )

with open(file_wear, "w", encoding="utf-8") as f:
    f.write(content_wear)
print("Reverted isTimerActive = false")
