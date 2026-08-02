package com.example.calisthenicsapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_history")
data class WorkoutHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val programNameSnapshot: String,
    val date: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0,
    val notes: String? = null
)
