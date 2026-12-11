package com.example.minipiano.data

import androidx.lifecycle.LiveData

class GameRepository(private val dao: GameResultDao) {

    val best: LiveData<GameResult?> = dao.getBest()

    fun results(sortByScore: Boolean, timbre: Int): LiveData<List<GameResult>> =
        if (sortByScore) dao.getByScore(timbre) else dao.getByDate(timbre)

    suspend fun add(result: GameResult) = dao.insert(result)

    suspend fun clear() = dao.clear()
}