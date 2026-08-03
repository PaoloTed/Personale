package com.example.calisthenicsapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "workout_exercises",
    foreignKeys = [
        ForeignKey(
            entity = Program::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WorkoutExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val exerciseName: String,
    val sets: Int,
    val repsTarget: Int,
    val weightTarget: Float = 0f,
    val restTimeSeconds: Int = 90,
    val orderIndex: Int = 0,
    val muscleGroup: String = "Altro",
    val notes: String = ""
)
