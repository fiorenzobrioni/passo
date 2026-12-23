package com.callbackdev.passo.core.designsystem

import com.callbackdev.passo.core.designsystem.format.elided
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.Locale

/** The Italian article before a number said with a vowel. */
class ElisionTest {
    private fun italian(text: String) = text.elided(Locale.ITALY)

    @Test
    fun `before one, eight, eleven and the eighties the article is taken apart`() {
        assertThat(italian("Il 80% dei giorni contati")).isEqualTo("L’80% dei giorni contati")
        assertThat(italian("Negli ultimi 7 giorni, il 8% in più")).isEqualTo("Negli ultimi 7 giorni, l’8% in più")
        assertThat(italian("Fermata al 85% dell’obiettivo.")).isEqualTo("Fermata all’85% dell’obiettivo.")
        assertThat(italian("dal 8\u00A0dic al 11\u00A0gen")).isEqualTo("dall’8\u00A0dic all’11\u00A0gen")
        assertThat(italian("Raggiunta il 1 mar")).isEqualTo("Raggiunta l’1 mar")
        assertThat(italian("più lunghe del 11%")).isEqualTo("più lunghe dell’11%")
    }

    @Test
    fun `before any other number it stays whole`() {
        for (text in listOf(
            "il 18%",
            "dal 10 dic",
            "al 110%",
            "il 1.200",
            "Dal 28 feb al 3 mar",
            "nel 2026",
            "al 7%",
        )) {
            assertThat(italian(text)).isEqualTo(text)
        }
    }

    @Test
    fun `another language is left as it is`() {
        assertThat("al 8".elided(Locale.ENGLISH)).isEqualTo("al 8")
    }
}
