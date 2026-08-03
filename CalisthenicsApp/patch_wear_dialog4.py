import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """    fun WearApp(
        isTimerActive: Boolean,
        currentNotes: String,
        currentExercise: String,
        repsDone: Int,
        currentSet: Int,
        totalSets: Int,
        nextActionText: String,
        programsList: List<Pair<Long, String>>,
        onRepsChanged: (Int) -> Unit,
        onSetCompleted: () -> Unit,
        onTimerAdjust: (Int) -> Unit,
        onProgramSelected: (Long) -> Unit
    ) {"""

good_text = """    fun WearApp(
        isTimerActive: Boolean,
        currentNotes: String,
        currentExercise: String,
        repsDone: Int,
        currentSet: Int,
        totalSets: Int,
        nextActionText: String,
        programsList: List<Pair<Long, String>>,
        onRepsChanged: (Int) -> Unit,
        onSetCompleted: () -> Unit,
        onTimerAdjust: (Int) -> Unit,
        onProgramSelected: (Long) -> Unit,
        onWorkoutFinished: (Boolean) -> Unit
    ) {"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed WearApp signature!")
else:
    print("Not found WearApp signature")

bad_text2 = """                onTimerAdjust = { sendTimerAdjust(it) },
                onProgramSelected = { id ->
                    sendMessageToPhone("/calisthenics/start_program", id.toString().toByteArray(StandardCharsets.UTF_8))
                }
            )
        }
    }"""

good_text2 = """                onTimerAdjust = { sendTimerAdjust(it) },
                onProgramSelected = { id ->
                    sendMessageToPhone("/calisthenics/start_program", id.toString().toByteArray(StandardCharsets.UTF_8))
                },
                onWorkoutFinished = { save ->
                    val payload = if (save) "yes" else "no"
                    sendMessageToPhone("/calisthenics/finish_workout", payload.toByteArray(StandardCharsets.UTF_8))
                    currentExercise = "Nessun esercizio attivo"
                    sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                }
            )
        }
    }"""

if bad_text2 in content:
    content = content.replace(bad_text2, good_text2)
    print("Fixed WearApp invocation!")
else:
    print("Not found WearApp invocation")

bad_text3 = """                    Button(
                        onClick = {
                            val nodeClient = Wearable.getNodeClient(context)
                            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                                nodes.forEach { node ->
                                    Wearable.getMessageClient(context).sendMessage(node.id, "/calisthenics/finish_workout", "yes".toByteArray(StandardCharsets.UTF_8))
                                }
                            }
                            currentExercise = "Nessun esercizio attivo"
                            sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                        },
                        colors = ButtonDefaults.buttonColors(backgroundColor = NeonLime, contentColor = DarkBackground)
                    ) {
                        Text("Si", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val nodeClient = Wearable.getNodeClient(context)
                            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                                nodes.forEach { node ->
                                    Wearable.getMessageClient(context).sendMessage(node.id, "/calisthenics/finish_workout", "no".toByteArray(StandardCharsets.UTF_8))
                                }
                            }
                            currentExercise = "Nessun esercizio attivo"
                            sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                        },"""

good_text3 = """                    Button(
                        onClick = { onWorkoutFinished(true) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = NeonLime, contentColor = DarkBackground)
                    ) {
                        Text("Si", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onWorkoutFinished(false) },"""

if bad_text3 in content:
    content = content.replace(bad_text3, good_text3)
    print("Fixed buttons!")
else:
    print("Not found buttons")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

