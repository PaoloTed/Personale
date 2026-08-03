import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """Text(
                    text = currentExercise,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )"""

good_text = """Text(
                    text = currentExercise,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                if (currentNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    androidx.wear.compose.material.Button(
                        onClick = { showNotesDialog = true },
                        modifier = Modifier.height(24.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("Note ??", color = NeonLime, fontSize = 12.sp)
                    }
                }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

