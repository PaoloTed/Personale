import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """        } else if (currentExercise == "Finito!") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp).fillMaxSize()
            ) {
                Text(
                    text = "Allenamento Completato!",
                    color = NeonLime,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    val nodeClient = Wearable.getNodeClient(context)
                    nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                        nodes.forEach { node ->
                            Wearable.getMessageClient(context).sendMessage(node.id, "/calisthenics/finish_workout", ByteArray(0))
                        }
                    }
                    currentExercise = "Nessun esercizio attivo"
                    sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                }) {
                    Text("Termina")
                }
            }
        }"""

good_text = """        } else if (currentExercise == "Finito!") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp).fillMaxSize()
            ) {
                Text(
                    text = "Allenamento Completato!\nVuoi salvarlo?",
                    color = NeonLime,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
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
                        },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red, contentColor = Color.White)
                    ) {
                        Text("No", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed Wear UI!")
else:
    print("Not found Wear UI")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

