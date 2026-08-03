import os

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/programs/ProgramsListScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# 1. Add AddProgramDialog state
if "showAddProgramDialog" not in content:
    content = content.replace(
        "val programs by viewModel.getAllPrograms().collectAsState(initial = emptyList())",
        "val programs by viewModel.getAllPrograms().collectAsState(initial = emptyList())\n    var showAddProgramDialog by remember { mutableStateOf(false) }"
    )

# 2. Update FAB onClick
if "showAddProgramDialog = true" not in content:
    content = content.replace(
        "FloatingActionButton(onClick = { /* TODO: Crea programma manuale */ }, containerColor = NeonLime)",
        "FloatingActionButton(onClick = { showAddProgramDialog = true }, containerColor = NeonLime)"
    )

# 3. Add AddProgramDialog Composable call inside Scaffold or Column
if "AddProgramDialog" not in content:
    dialog_code = \"\"\"
    if (showAddProgramDialog) {
        var programName by remember { mutableStateOf("") }
        var programNotes by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showAddProgramDialog = false },
            containerColor = CardBackground,
            title = { Text("Nuovo Allenamento", color = TextWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = programName,
                        onValueChange = { programName = it },
                        label = { Text("Nome Allenamento", color = TextGray) },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                    OutlinedTextField(
                        value = programNotes,
                        onValueChange = { programNotes = it },
                        label = { Text("Note (opzionale)", color = TextGray) },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (programName.isNotBlank()) {
                            viewModel.insertProgram(programName)
                        }
                        showAddProgramDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground)
                ) {
                    Text("Crea")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProgramDialog = false }) {
                    Text("Annulla", color = NeonLime)
                }
            }
        )
    }
\"\"\"
    content = content.replace(
        "Scaffold(\n        containerColor = DarkBackground",
        dialog_code + "\n    Scaffold(\n        containerColor = DarkBackground"
    )

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

print("ProgramsListScreen patched.")
