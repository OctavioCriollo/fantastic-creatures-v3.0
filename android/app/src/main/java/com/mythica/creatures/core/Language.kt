package com.mythica.creatures.core

/** Content/UI language. Drives both UI strings and AI/procedural content generation. */
enum class Language(val code: String, val ttsTag: String) {
    ES("es", "es-ES"),
    EN("en", "en-US");

    companion object {
        fun fromCode(code: String?): Language = entries.firstOrNull { it.code == code } ?: ES
    }
}
