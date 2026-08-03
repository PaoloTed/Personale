import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/programs/ProgramsListScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """                items(programs, key = { it.id }) { program ->
                    ProgramCardSwipeable(
                        program = program,
                        lastDate = lastWorkoutDates[program.id],
                        onClick = { onProgramClick(program) },
                        onDelete = { viewModel.deleteProgram(program) }
                    )
                }"""

good_text = """                items(programs, key = { it.id }) { program ->
                    ProgramCardSwipeable(
                        program = program,
                        lastDate = lastWorkoutDates[program.id],
                        onClick = { onProgramClick(program) },
                        onEdit = { newName -> viewModel.updateProgram(program.copy(name = newName)) },
                        onDelete = { viewModel.deleteProgram(program) }
                    )
                }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed invocation!")
else:
    print("Not found invocation")

bad_text2 = """fun ProgramCardSwipeable(program: Program, lastDate: Long?, onClick: () -> Unit, onDelete: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {"""

good_text2 = """fun ProgramCardSwipeable(program: Program, lastDate: Long?, onClick: () -> Unit, onEdit: (String) -> Unit, onDelete: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editNameText by remember { mutableStateOf(program.name) }

    if (showDeleteDialog) {"""

if bad_text2 in content:
    content = content.replace(bad_text2, good_text2)
    print("Fixed ProgramCardSwipeable signature!")
else:
    print("Not found ProgramCardSwipeable signature")

bad_text3 = """            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annulla", color = NeonLime) }
            }
        )
    }

    val dismissState = rememberDismissState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                DismissValue.DismissedToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showDeleteDialog = true
                    false
                }
                DismissValue.DismissedToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    // TODO: Edit flow
                    false
                }
                else -> false
            }
        }
    )"""

good_text3 = """            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annulla", color = NeonLime) }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CardBackground,
            title = { Text("Rinomina Allenamento", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = editNameText,
                    onValueChange = { editNameText = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = TextGray
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editNameText.isNotBlank()) {
                            onEdit(editNameText)
                        }
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground)
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Annulla", color = NeonLime) }
            }
        )
    }

    val dismissState = rememberDismissState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                DismissValue.DismissedToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showDeleteDialog = true
                    false
                }
                DismissValue.DismissedToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    editNameText = program.name
                    showEditDialog = true
                    false
                }
                else -> false
            }
        }
    )"""

if bad_text3 in content:
    content = content.replace(bad_text3, good_text3)
    print("Fixed Edit Dialog!")
else:
    print("Not found Edit Dialog")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

