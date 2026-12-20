package com.whatif.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

/**
 * Shared reflection-free JSON serializer configured for Room TypeConverters (Stage B entities).
 */
object DatabaseJson {
    val instance: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
}

class StringListConverter {
    @TypeConverter
    fun fromStringList(value: List<String>): String =
        DatabaseJson.instance.encodeToString(value)

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else DatabaseJson.instance.decodeFromString(raw)
}

