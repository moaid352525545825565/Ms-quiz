package com.example.data

import java.text.Normalizer

object AnswerMatcher {
    private val arabicDigitsRegex = Regex("[٠-٩]")
    private val diacriticsAndTatweelRegex = Regex("[\\u064B-\\u0652\\u0640]")
    private val diacriticsTatweelSpacesRegex = Regex("[\\u064B-\\u0652\\u0640\\s]")
    private val combiningMarksRegex = Regex("\\p{M}+")

    fun normalize(input: String): String {
        var s = arabicDigitsRegex.replace(input) { match ->
            (match.value[0].code - 1632).toString()
        }
        s = s.lowercase()
        s = diacriticsAndTatweelRegex.replace(s, "")
        s = s.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        s = s.replace('ة', 'ه')
        s = s.replace('ى', 'ي')
        s = s.replace(Regex("\\s+"), "")
        if (s.startsWith("ال")) {
            s = s.removePrefix("ال")
        }
        // Strip Latin accents
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
        s = combiningMarksRegex.replace(s, "")
        return s
    }

    fun matchesNormal(attempt: String, correct: String): Boolean {
        val a = normalize(attempt)
        val c = normalize(correct)
        if (a.isEmpty()) return false
        if (a == c) return true
        if (c.any { it.isDigit() }) return false
        for (i in 0..(a.length - 3)) {
            if (c.contains(a.substring(i, i + 3))) return true
        }
        return false
    }

    fun matchesStrict(attempt: String, correct: String, strictMode: Int): Boolean {
        return if (strictMode == 1) {
            val f: (String) -> String = { diacriticsTatweelSpacesRegex.replace(it, "") }
            f(attempt) == f(correct)
        } else {
            normalize(attempt) == normalize(correct)
        }
    }

    fun openEndedTier(attempt: String, tiers: List<List<String>>): Int {
        val a = normalize(attempt)
        if (a.length < 3) return 0
        val flattened = tiers.flatMapIndexed { idx, list ->
            list.map { normalize(it) to (idx + 1) }
        }
        flattened.firstOrNull { (norm, _) -> norm == a }?.let { return it.second }
        flattened.firstOrNull { (norm, _) -> norm.contains(a) || a.contains(norm) }?.let { return it.second }
        for (i in 0..(a.length - 3)) {
            val sub = a.substring(i, i + 3)
            flattened.firstOrNull { (norm, _) -> norm.contains(sub) }?.let { return it.second }
        }
        return 0
    }
}
