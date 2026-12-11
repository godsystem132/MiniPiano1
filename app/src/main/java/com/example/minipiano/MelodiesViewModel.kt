package com.example.minipiano

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.minipiano.data.AppDatabase
import com.example.minipiano.data.Melody
import com.example.minipiano.data.MelodyRepository
import com.example.minipiano.data.MelodyRules
import kotlinx.coroutines.launch

class MelodiesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MelodyRepository(AppDatabase.get(app).melodyDao())
    private val query = MutableLiveData("")

    val melodies: LiveData<List<Melody>> = query.switchMap { q ->
        repo.all.map { list -> MelodyRules.filterByName(list, q) }
    }

    fun setQuery(text: String) {
        query.value = text
    }

    fun delete(melody: Melody) {
        viewModelScope.launch { repo.delete(melody) }
    }
}