package com.callbackdev.passo.core.designsystem.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

/**
 * This sentence with its articles as Italian writes them before a number said with a vowel:
 * «l’80%», «dall’8 dic», «all’11 ott», where a resource can only hold «il», «dal», «al» and a place
 * for the number. Any other language is left as it is. For the sentences that put a number, a
 * share or a date right after an article.
 */
@Composable
fun String.elided(): String = elided(LocalConfiguration.current.locales[0])

/** [elided], for a text built away from the screen. */
fun String.elided(locale: Locale): String = if (locale.language != ITALIAN) {
    this
} else {
    BEFORE_A_VOWEL.replace(this) { found ->
        val (article) = found.destructured
        // «il» is «l’»; the others keep their own vowel and double the letter: «al», «all’».
        if (article.equals("il", ignoreCase = true)) {
            if (article[0].isUpperCase()) "L’" else "l’"
        } else {
            article + "l’"
        }
    }
}

private const val ITALIAN = "it"

/**
 * An article and its space before one, eight, eleven, eighty and what begins like them (otto,
 * ottanta, ottocento, ottomila; undici, undicimila); not 1.200, which is «mille», nor 18 or 110.
 */
private val BEFORE_A_VOWEL =
    Regex("\\b([Ii]l|[Aa]l|[Dd]al|[Dd]el|[Nn]el|[Ss]ul)[ \\u00A0](?=8|11(?!\\d)|1(?![\\d.]))")
