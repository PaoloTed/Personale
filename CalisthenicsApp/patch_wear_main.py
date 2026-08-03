import os

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# 1. Add FLAG_KEEP_SCREEN_ON
if "super.onCreate(savedInstanceState)" in content and "FLAG_KEEP_SCREEN_ON" not in content:
    content = content.replace(
        "super.onCreate(savedInstanceState)",
        "super.onCreate(savedInstanceState)\n        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)"
    )

# 2. Change DarkBackground to Color.Black
content = content.replace("val DarkBackground = Color(0xFF121212)", "val DarkBackground = Color.Black")

# 3. Add currentNotes to MainActivity state
if "var currentExercise by mutableStateOf(\"Nessun esercizio attivo\")" in content and "currentNotes" not in content:
    content = content.replace(
        "var currentExercise by mutableStateOf(\"Nessun esercizio attivo\")",
        "var currentExercise by mutableStateOf(\"Nessun esercizio attivo\")\n    var currentNotes by mutableStateOf(\"\")"
    )

# 4. Parse notes in start_exercise
if "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1" in content:
    content = content.replace(
        "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1\n                    }",
        "totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1\n                        currentNotes = parts.getOrNull(4)?.let { String(android.util.Base64.decode(it, android.util.Base64.DEFAULT)) } ?: \"\"\n                    }"
    )

# 5. Pass currentNotes to WearApp
if "WearApp(" in content and "currentNotes =" not in content and "setContent {" in content:
    content = content.replace(
        "isTimerActive = isTimerActive,",
        "isTimerActive = isTimerActive,\n                    currentNotes = currentNotes,"
    )
if "fun WearApp(" in content and "currentNotes: String," not in content:
    content = content.replace(
        "isTimerActive: Boolean,",
        "isTimerActive: Boolean,\n    currentNotes: String,"
    )

# 6. Add Info button in WearApp UI
# Find the exercise name text: Text(text = currentExercise, color = NeonLime, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
info_button_ui = """
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(text = currentExercise, color = NeonLime, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (currentNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = { showNotesDialog = true }, modifier = Modifier.size(24.dp)) {
                            Icon(androidx.compose.material.icons.Icons.Default.Info, contentDescription = "Info", tint = NeonLime)
                        }
                    }
                }
"""

if "Text(text = currentExercise, color = NeonLime, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)" in content:
    content = content.replace(
        "Text(text = currentExercise, color = NeonLime, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)",
        info_button_ui
    )

# 7. Add Dialog and showNotesDialog state in WearApp
if "val context = LocalContext.current" in content and "showNotesDialog" not in content:
    dialog_ui = """
    var showNotesDialog by remember { mutableStateOf(false) }

    if (showNotesDialog) {
        androidx.wear.compose.material.dialog.Dialog(
            showDialog = showNotesDialog,
            onDismissRequest = { showNotesDialog = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBackground)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("Note", color = NeonLime, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(currentNotes, color = TextWhite, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showNotesDialog = false },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("Chiudi", color = TextWhite, fontSize = 10.sp)
                    }
                }
            }
        }
    }
"""
    content = content.replace(
        "val context = LocalContext.current",
        "val context = LocalContext.current\n" + dialog_ui
    )
    
# 8. Add Info import
if "import androidx.compose.material.icons.Icons" not in content:
    content = content.replace(
        "import androidx.compose.material.icons.filled.PlayArrow",
        "import androidx.compose.material.icons.filled.PlayArrow\nimport androidx.compose.material.icons.filled.Info"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

print("Wear MainActivity patched.")
