package com.example.minipiano.data

object MelodyRules {

    const val MAX_NAME = 30

    fun isValidName(name: String): Boolean = name.trim().length in 1..MAX_NAME

    fun filterByName(melodies: List<Melody>, query: String): List<Melody> {
        val q = query.trim()
        return if (q.isEmpty()) melodies
        else melodies.filter { it.name.contains(q, ignoreCase = true) }
    }
}