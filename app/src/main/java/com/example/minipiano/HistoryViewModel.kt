package com.example.minipiano

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.minipiano.data.AppDatabase
import com.example.minipiano.data.GameRepository
import com.example.minipiano.data.GameResult
import kotlinx.coroutines.launch

class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.get(app).gameResultDao())

    // пара: сортировать по счёту?, фильтр по тембру (-1 = все)
    private val query = MutableLiveData(Pair(false, -1))

    val results: LiveData<List<GameResult>> =
        query.switchMap { (byScore, timbre) -> repo.results(byScore, timbre) }

    val best: LiveData<GameResult?> = repo.best

    fun setSort(byScore: Boolean) {
        query.value = Pair(byScore, query.value!!.second)
    }

    fun setTimbre(timbre: Int) {
        query.value = Pair(query.value!!.first, timbre)
    }

    fun clear() {
        viewModelScope.launch { repo.clear() }
    }
}