package com.example.minipiano.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MelodyDao {

    @Insert
    suspend fun insert(melody: Melody)

    @Query("SELECT * FROM melodies ORDER BY date DESC")
    fun getAll(): LiveData<List<Melody>>

    @Delete
    suspend fun delete(melody: Melody)
}