import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/ui/workout/WorkoutScreen.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                containerColor = CardBackground,
                title = { Text("Fine Allenamento", color = TextWhite) },
                text = {
                    Column {
                        Text("Vuoi aggiungere delle note per questo allenamento?", color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("Es. Ottime sensazioni sui pull up") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonLime,
                                unfocusedBorderColor = TextGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.finishWorkout(notesText.takeIf { it.isNotBlank() })
                        showFinishDialog = false
                        onFinish()
                    }) {
                        Text("Salva e Termina", color = NeonLime)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFinishDialog = false }) {
                        Text("Annulla", color = TextGray)
                    }
                }
            )
        }"""

good_text = """        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                containerColor = CardBackground,
                title = { Text("Allenamento completato!", color = TextWhite) },
                text = {
                    Column {
                        Text("Vuoi salvarlo?", color = TextWhite, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Aggiungi delle note (opzionale):", color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("Es. Ottime sensazioni...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonLime,
                                unfocusedBorderColor = TextGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.finishWorkout(notesText.takeIf { it.isNotBlank() })
                        showFinishDialog = false
                        onFinish()
                    }) {
                        Text("Si", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        viewModel.discardWorkout()
                        showFinishDialog = false
                        onFinish()
                    }) {
                        Text("No", color = androidx.compose.ui.graphics.Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed WorkoutScreen!")
else:
    print("Not found WorkoutScreen")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

