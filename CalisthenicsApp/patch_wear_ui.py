import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Replace Timer text
old_timer_text = """if (nextActionText.isNotEmpty()) {
                    Text(
                        text = nextActionText, 
                        color = Color.LightGray, 
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }"""

new_timer_text = """if (nextActionText.isNotEmpty()) {
                    Text(
                        text = "Prossimo:\\n\", 
                        color = Color.White, 
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 16.sp,
                        maxLines = 4
                    )
                }"""

if old_timer_text in content:
    content = content.replace(old_timer_text, new_timer_text)

# Replace Exercise title text
old_exercise_title = """Text(
                    text = currentExercise,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )"""

new_exercise_title = """Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = currentExercise,
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (currentNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        androidx.wear.compose.material.Button(
                            onClick = { showNotesDialog = true },
                            modifier = Modifier.size(28.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                        ) {
                            Text("i", color = NeonLime, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }"""

if old_exercise_title in content:
    content = content.replace(old_exercise_title, new_exercise_title)

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

print("Wear UI patched")
