package com.example.calisthenicsapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calisthenicsapp.data.AppDatabase
import com.example.calisthenicsapp.data.CalisthenicsRepository
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.utils.CsvParser
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalisthenicsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).calisthenicsDao()
    private val repository = CalisthenicsRepository(dao)

    val programs: StateFlow<List<Program>> = repository.allPrograms
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun importCsv(uri: Uri) {
        viewModelScope.launch {
            val parsedPrograms = CsvParser.parseCsv(getApplication(), uri)
            parsedPrograms.forEach { parsed ->
                repository.insertProgramWithExercises(parsed.name, parsed.exercises)
            }
        }
    }
}
