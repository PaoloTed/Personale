package com.example.calisthenicsapp.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("calisthenics_settings", Context.MODE_PRIVATE)

    private val _soundEnabled = MutableStateFlow(prefs.getBoolean("sound_enabled", true))
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(prefs.getBoolean("vibration_enabled", true))
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
        _soundEnabled.value = enabled
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("vibration_enabled", enabled).apply()
        _vibrationEnabled.value = enabled
    }

    // --- Persistenza Stato Allenamento ---

    fun saveWorkoutState(
        isWorkoutActive: Boolean,
        programId: Long,
        historyId: Long,
        exerciseIndex: Int,
        setIndex: Int,
        timerActive: Boolean,
        timerTargetMillis: Long
    ) {
        prefs.edit()
            .putBoolean("workout_active", isWorkoutActive)
            .putLong("workout_program_id", programId)
            .putLong("workout_history_id", historyId)
            .putInt("workout_exercise_index", exerciseIndex)
            .putInt("workout_set_index", setIndex)
            .putBoolean("workout_timer_active", timerActive)
            .putLong("workout_timer_target", timerTargetMillis)
            .apply()
    }

    fun clearWorkoutState() {
        prefs.edit()
            .remove("workout_active")
            .remove("workout_program_id")
            .remove("workout_history_id")
            .remove("workout_exercise_index")
            .remove("workout_set_index")
            .remove("workout_timer_active")
            .remove("workout_timer_target")
            .apply()
    }

    fun isWorkoutActive(): Boolean = prefs.getBoolean("workout_active", false)
    fun getWorkoutProgramId(): Long = prefs.getLong("workout_program_id", -1L)
    fun getWorkoutHistoryId(): Long = prefs.getLong("workout_history_id", -1L)
    fun getWorkoutExerciseIndex(): Int = prefs.getInt("workout_exercise_index", 0)
    fun getWorkoutSetIndex(): Int = prefs.getInt("workout_set_index", 0)
    fun isWorkoutTimerActive(): Boolean = prefs.getBoolean("workout_timer_active", false)
    fun getWorkoutTimerTarget(): Long = prefs.getLong("workout_timer_target", 0L)
}
