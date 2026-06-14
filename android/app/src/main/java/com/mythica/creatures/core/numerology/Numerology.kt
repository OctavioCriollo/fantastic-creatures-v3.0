package com.mythica.creatures.core.numerology

import java.time.LocalDate
import kotlin.math.absoluteValue

/**
 * The heart of Mythica.
 *
 * In the original FastAPI project the "life number" and "name number" were computed and then
 * thrown away — they never influenced the creature. Here they are the genome: every trait of the
 * creature is *derived* from them deterministically, so the same person always awakens the same
 * companion (a real sense of destiny), while different people get meaningfully different ones.
 */
object Numerology {

    /** Reduce to a single digit 1..9, preserving the classic "master numbers" feel. */
    private fun reduce(value: Int): Int {
        var n = value.absoluteValue
        while (n > 9) {
            n = n.toString().sumOf { it - '0' }
        }
        return if (n == 0) 9 else n
    }

    /** Sum of all digits of the birth date, reduced — the "Life Path" number. */
    fun lifeNumber(birthDate: LocalDate): Int {
        val digits = birthDate.toString().filter { it.isDigit() }.sumOf { it - '0' }
        return reduce(digits)
    }

    /** Pythagorean-flavoured value of the name, reduced — the "Expression" number. */
    fun nameNumber(name: String): Int {
        val sum = name.lowercase()
            .filter { it.isLetter() }
            .sumOf { ((it.code - 'a'.code).mod(9)) + 1 }
        return reduce(if (sum == 0) 1 else sum)
    }

    /**
     * A stable 12-character sigil unique to (name, birthDate). Used as the creature's verifiable
     * identity and as the deterministic seed for procedural generation. Replaces the original's
     * fragile global "wheel" of 499 numbers and its joke QR code.
     */
    fun sigil(name: String, birthDate: LocalDate): String {
        val basis = "${name.trim().lowercase()}|$birthDate"
        var hash = 1125899906842597L // FNV-ish large prime
        for (c in basis) {
            hash = 31L * hash + c.code
        }
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val builder = StringBuilder()
        var h = hash.absoluteValue
        repeat(12) {
            builder.append(alphabet[(h % alphabet.length).toInt()])
            h /= alphabet.length
            if (h == 0L) h = (hash.absoluteValue / 7) + it + 1
        }
        return builder.toString()
    }

    /** Deterministic seed for procedural art / trait selection. */
    fun seed(name: String, birthDate: LocalDate): Long {
        var hash = -3750763034362895579L // FNV offset basis
        for (c in "${name.trim().lowercase()}|$birthDate") {
            hash = hash xor c.code.toLong()
            hash *= 1099511628211L
        }
        return hash
    }
}
