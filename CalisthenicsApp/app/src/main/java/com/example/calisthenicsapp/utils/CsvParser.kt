package com.example.calisthenicsapp.utils

import android.content.Context
import android.net.Uri
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import java.io.BufferedReader
import java.io.InputStreamReader

data class ParsedProgram(val name: String, val exercises: List<WorkoutExercise>)

object CsvParser {
    fun parseCsv(context: Context, uri: Uri): List<ParsedProgram> {
        val programsMap = mutableMapOf<String, MutableList<WorkoutExercise>>()
        
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val reader = BufferedReader(InputStreamReader(inputStream!!))
            
            var line = reader.readLine()
            if (line != null && line.contains("Programma", ignoreCase = true)) {
                line = reader.readLine()
            }
            
            while (line != null) {
                if (line.isNotBlank()) {
                    val tokens = line.split(",")
                    if (tokens.size >= 6) {
                        val programName = tokens[0].trim()
                        val exerciseName = tokens[1].trim()
                        val sets = tokens[2].trim().toIntOrNull() ?: 0
                        val reps = tokens[3].trim().toIntOrNull() ?: 0
                        val weight = tokens[4].trim().toFloatOrNull() ?: 0f
                        val rest = tokens[5].trim().toIntOrNull() ?: 0
                        
                        val workoutEx = WorkoutExercise(
                            programId = 0,
                            exerciseName = exerciseName,
                            sets = sets,
                            repsTarget = reps,
                            weightTarget = weight,
                            restTimeSeconds = rest
                        )
                        
                        if (!programsMap.containsKey(programName)) {
                            programsMap[programName] = mutableListOf()
                        }
                        programsMap[programName]?.add(workoutEx)
                    }
                }
                line = reader.readLine()
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return programsMap.map { ParsedProgram(it.key, it.value) }
    }
}
