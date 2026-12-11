package com.example.minipiano.data

import androidx.lifecycle.LiveData

class MelodyRepository(private val dao: MelodyDao) {

    val all: LiveData<List<Melody>> = dao.getAll()

    suspend fun add(melody: Melody) = dao.insert(melody)

    suspend fun delete(melody: Melody) = dao.delete(melody)
}