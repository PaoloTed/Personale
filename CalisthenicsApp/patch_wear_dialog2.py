import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

start_str = """        } else if (currentExercise == "Finito!") {"""
end_str = """            }
        } else {"""

if start_str in content and end_str in content:
    start_idx = content.find(start_str)
    end_idx = content.find(end_str, start_idx)
    
    bad_text = content[start_idx:end_idx]
    good_text = """        } else if (currentExercise == "Finito!") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp).fillMaxSize()
            ) {
                Text(
                    text = "Allenamento Completato!\\nVuoi salvarlo?",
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
                        },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red, contentColor = Color.White)
                    ) {
                        Text("No", fontWeight = FontWeight.Bold)
                    }
                }"""
    
    content = content.replace(bad_text, good_text)
    print("Fixed Wear UI!")
else:
    print("Not found Wear UI")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

