package com.rendox.grocerygenius.data.search

import java.text.Normalizer
import java.util.Locale

private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()

fun String.normalizeForSearch(): String {
    val decomposed = Normalizer.normalize(this, Normalizer.Form.NFD)
    return DIACRITICS_REGEX.replace(decomposed, "").lowercase(Locale.ROOT)
}
