import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """                    Button(
                        onClick = {
                            val nodeClient = Wearable.getNodeClient(context)
                            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                                nodes.forEach { node ->
                                    Wearable.getMessageClient(context).sendMessage(node.id, "/calisthenics/finish_workout", "yes".toByteArray(StandardCharsets.UTF_8))
                                }
                            }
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
                            sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                        },"""

good_text = """                    Button(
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

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed Wear UI state reset!")
else:
    print("Not found Wear UI")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

