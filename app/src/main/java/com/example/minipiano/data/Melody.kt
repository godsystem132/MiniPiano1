package com.example.minipiano.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "melodies")
data class Melody(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val date: Long,
    val notes: String,
    val noteCount: Int
)