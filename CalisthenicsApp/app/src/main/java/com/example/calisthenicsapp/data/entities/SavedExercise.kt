package com.example.calisthenicsapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_exercises")
data class SavedExercise(
    @PrimaryKey val name: String,
    val muscleGroup: String = "Altro",
    val notes: String = ""
)
