package com.example.calisthenicsapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "exercise_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutHistory::class,
            parentColumns = ["id"],
            childColumns = ["workoutHistoryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WorkoutExercise::class,
            parentColumns = ["id"],
            childColumns = ["workoutExerciseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class ExerciseLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutHistoryId: Long,
    val workoutExerciseId: Long?,
    val exerciseNameSnapshot: String,
    val setNumber: Int,
    val repsDone: Int,
    val weightUsed: Float,
    val muscleGroupSnapshot: String = "Altro"
)
