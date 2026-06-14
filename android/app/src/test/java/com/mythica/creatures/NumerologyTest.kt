package com.mythica.creatures

import com.mythica.creatures.core.numerology.Numerology
import com.mythica.creatures.domain.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NumerologyTest {

    @Test
    fun lifeNumber_isStableAndSingleDigit() {
        val date = LocalDate.of(2018, 4, 23)
        val n = Numerology.lifeNumber(date)
        assertTrue("life number must be 1..9", n in 1..9)
        // deterministic
        assertEquals(n, Numerology.lifeNumber(date))
    }

    @Test
    fun nameNumber_isStableAndSingleDigit() {
        val n = Numerology.nameNumber("Octavio")
        assertTrue(n in 1..9)
        assertEquals(n, Numerology.nameNumber("Octavio"))
    }

    @Test
    fun sigil_isDeterministicPerIdentity() {
        val a = Numerology.sigil("Octavio", LocalDate.of(2018, 4, 23))
        val b = Numerology.sigil("Octavio", LocalDate.of(2018, 4, 23))
        val c = Numerology.sigil("Ana", LocalDate.of(2018, 4, 23))
        assertEquals("same identity → same sigil", a, b)
        assertNotEquals("different identity → different sigil", a, c)
        assertEquals("sigil length is fixed", 12, a.length)
    }

    @Test
    fun seed_isDeterministicPerIdentity() {
        val s1 = Numerology.seed("Octavio", LocalDate.of(2018, 4, 23))
        val s2 = Numerology.seed("Octavio", LocalDate.of(2018, 4, 23))
        assertEquals(s1, s2)
    }

    @Test
    fun rarity_perfectResonanceIsMythic() {
        // equal life and name numbers → perfect resonance → Mythic
        assertEquals(Rarity.MYTHIC, Rarity.fromGenome(5, 5))
    }

    @Test
    fun rarity_harmonicSumNine() {
        assertEquals(Rarity.LEGENDARY, Rarity.fromGenome(4, 5))
    }
}
