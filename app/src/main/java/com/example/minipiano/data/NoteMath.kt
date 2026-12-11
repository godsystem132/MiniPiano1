package com.example.minipiano.data

import kotlin.math.pow

object NoteMath {

    // во сколько раз ускорить «До», чтобы получить ноту на нужное число полутонов выше
    fun rate(semitones: Int): Float = 2.0.pow(semitones / 12.0).toFloat()
}