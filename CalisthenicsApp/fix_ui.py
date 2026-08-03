import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_ui = """Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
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

good_ui = """Text(
                    text = currentExercise,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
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

if bad_ui in content:
    content = content.replace(bad_ui, good_ui)
    print("UI Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
