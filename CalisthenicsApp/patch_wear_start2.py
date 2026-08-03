import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """            "/calisthenics/request_programs" -> {
                viewModelScope.launch {
                    val programs = repository.allPrograms.value
                    if (programs.isNotEmpty()) {
                        val payloadStr = programs.joinToString("|") { "${it.id}:${it.name}" }
                        sendToWear("/calisthenics/programs_list", payloadStr)
                    }
                }
            }
            "/calisthenics/start_program" -> {
                val programId = payload.toLongOrNull() ?: -1L
                if (programId != -1L) {
                    viewModelScope.launch {
                        val program = repository.allPrograms.value.find { it.id == programId }
                        if (program != null) {
                            startWorkoutSession(program)
                        }
                    }
                }
            }"""

good_text = """            "/calisthenics/request_programs" -> {
                viewModelScope.launch {
                    val programsList = programs.value
                    if (programsList.isNotEmpty()) {
                        val payloadStr = programsList.joinToString("|") { "${it.id}:${it.name}" }
                        sendToWear("/calisthenics/programs_list", payloadStr)
                    }
                }
            }
            "/calisthenics/start_program" -> {
                val programId = payload.toLongOrNull() ?: -1L
                if (programId != -1L) {
                    viewModelScope.launch {
                        val program = programs.value.find { it.id == programId }
                        if (program != null) {
                            startWorkoutSession(program)
                        }
                    }
                }
            }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed!")
else:
    print("Not found")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

