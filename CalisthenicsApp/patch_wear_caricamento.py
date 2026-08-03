import sys

file_path = "wear/src/main/java/com/example/calisthenicsapp/wear/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """    private fun sendSetCompleted(reps: Int) {
        // Invia messaggio al telefono
        val data = "$reps|0.0".toByteArray(StandardCharsets.UTF_8)
        sendMessageToPhone("/calisthenics/set_completed", data)
        // Simuliamo l'avvio del timer locale in attesa che il telefono confermi
        isTimerActive = true
    }"""

good_text = """    private fun sendSetCompleted(reps: Int) {
        // Invia messaggio al telefono
        val data = "$reps|0.0".toByteArray(StandardCharsets.UTF_8)
        sendMessageToPhone("/calisthenics/set_completed", data)
        // Simuliamo l'avvio del timer locale in attesa che il telefono confermi
        nextActionText = "Caricamento..."
        isTimerActive = true
    }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

