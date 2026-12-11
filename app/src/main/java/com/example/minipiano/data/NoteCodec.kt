package com.example.minipiano.data

data class RecordedNote(
    val semitones: Int,
    val delayMs: Long,
    val holdMs: Long = 350L
)

object NoteCodec {
    fun encode(notes: List<RecordedNote>): String =
        notes.joinToString(";") { "${it.semitones}:${it.delayMs}:${it.holdMs}" }

    fun decode(raw: String): List<RecordedNote> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { token ->
            val parts = token.split(":")
            val semitones = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val delayMs = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
            val holdMs = parts.getOrNull(2)?.toLongOrNull()?.coerceAtLeast(40L) ?: 350L
            RecordedNote(semitones, delayMs, holdMs)
        }
    }
}
