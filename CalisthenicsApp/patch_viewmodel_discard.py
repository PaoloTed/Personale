import sys

file_path = "app/src/main/java/com/example/calisthenicsapp/viewmodel/CalisthenicsViewModel.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

bad_text = """            "/calisthenics/start_program" -> {
                val programId = payload.toLongOrNull() ?: -1L
                if (programId != -1L) {
                    viewModelScope.launch {
                        val program = programs.value.find { it.id == programId }
                        if (program != null) {
                            startWorkoutSession(program)
                        }
                    }
                }
            }
        }
    }"""

good_text = """            "/calisthenics/start_program" -> {
                val programId = payload.toLongOrNull() ?: -1L
                if (programId != -1L) {
                    viewModelScope.launch {
                        val program = programs.value.find { it.id == programId }
                        if (program != null) {
                            startWorkoutSession(program)
                        }
                    }
                }
            }
            "/calisthenics/finish_workout" -> {
                val save = payload == "yes"
                viewModelScope.launch {
                    if (save) {
                        finishWorkout()
                    } else {
                        discardWorkout()
                    }
                }
            }
        }
    }"""

if bad_text in content:
    content = content.replace(bad_text, good_text)
    print("Fixed messageListener!")
else:
    print("Not found messageListener")

bad_text2 = """    fun finishWorkout(notes: String? = null) {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                val duration = (System.currentTimeMillis() - currentWorkoutStartTime) / 1000
                dao.updateWorkoutHistoryDetails(currentWorkoutHistoryId, duration, notes)
                _activeProgramId.value = null
                stopTimerService()
                currentWorkoutHistoryId = -1L
                sendToWear("/calisthenics/start_exercise", "Finito!|0|0|0|")
            }
        }
    }"""

good_text2 = """    fun finishWorkout(notes: String? = null) {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                val duration = (System.currentTimeMillis() - currentWorkoutStartTime) / 1000
                dao.updateWorkoutHistoryDetails(currentWorkoutHistoryId, duration, notes)
                _activeProgramId.value = null
                stopTimerService()
                currentWorkoutHistoryId = -1L
                sendToWear("/calisthenics/start_exercise", "Finito!|0|0|0|")
            }
        }
    }

    fun discardWorkout() {
        viewModelScope.launch {
            if (currentWorkoutHistoryId != -1L) {
                dao.deleteWorkoutHistoryById(currentWorkoutHistoryId)
                _activeProgramId.value = null
                stopTimerService()
                currentWorkoutHistoryId = -1L
                sendToWear("/calisthenics/start_exercise", "Finito!|0|0|0|")
            }
        }
    }"""

if bad_text2 in content:
    content = content.replace(bad_text2, good_text2)
    print("Fixed discardWorkout!")
else:
    print("Not found finishWorkout")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)

