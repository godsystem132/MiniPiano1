package com.example.minipiano.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface GameResultDao {

    @Insert
    suspend fun insert(result: GameResult)

    // timbre = -1 означает «любой тембр»
    @Query("SELECT * FROM game_results WHERE (:timbre = -1 OR timbre = :timbre) ORDER BY date DESC")
    fun getByDate(timbre: Int): LiveData<List<GameResult>>

    @Query("SELECT * FROM game_results WHERE (:timbre = -1 OR timbre = :timbre) ORDER BY score DESC, date DESC")
    fun getByScore(timbre: Int): LiveData<List<GameResult>>

    @Query("SELECT * FROM game_results ORDER BY score DESC, date DESC LIMIT 1")
    fun getBest(): LiveData<GameResult?>

    @Query("DELETE FROM game_results")
    suspend fun clear()
}