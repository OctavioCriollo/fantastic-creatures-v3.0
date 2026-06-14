package com.mythica.creatures.data.local

import androidx.room.TypeConverter

class Converters {
    // Newline delimiter; ability phrases are single-line, so this round-trips safely.
    private val delimiter = "\n"

    @TypeConverter
    fun fromList(value: List<String>): String = value.joinToString(delimiter)

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(delimiter)
}
