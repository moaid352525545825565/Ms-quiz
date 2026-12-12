package com.example

import com.example.data.AnswerMatcher
import com.example.data.QuestionBank
import com.example.model.AppLang
import com.example.model.CategoryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun answerMatcher_normalizesArabicAndEnglish() {
        assertTrue(AnswerMatcher.matchesNormal("الرياض", "رياض"))
        assertTrue(AnswerMatcher.matchesNormal("إبراهيم", "ابراهيم"))
        assertTrue(AnswerMatcher.matchesNormal("٢٠٦", "206"))
        assertFalse(AnswerMatcher.matchesNormal("200", "206"))
    }

    @Test
    fun answerMatcher_openEndedTiersWork() {
        val tiers = listOf(
            listOf("صلاح", "محرز"),
            listOf("النني", "زياش"),
            listOf("تريزيغيه"),
            listOf("الخزري")
        )
        assertEquals(1, AnswerMatcher.openEndedTier("محمد صلاح", tiers))
        assertEquals(4, AnswerMatcher.openEndedTier("الخزري", tiers))
        assertEquals(0, AnswerMatcher.openEndedTier("لا أحد", tiers))
    }

    @Test
    fun questionBank_picksExactRoundCount() {
        val pool = QuestionBank.getPoolForCategory(CategoryId.MIX, AppLang.AR, emptyList())
        val picked = QuestionBank.pickQuestions(pool, count = 10, isTypingMode = false, goatCountSetting = -1, lang = AppLang.AR)
        assertEquals(10, picked.size)
        assertTrue(picked.none { it.isOpenEnded })
    }
}
