package dev.margbug.mydouyin.tv.ui

import dev.margbug.mydouyin.tv.core.SuggestResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchInitialsTest {
    @Test
    fun chineseTitlesMatchByPinyinInitials() {
        assertEquals("st", SearchInitials.initials("三体"))
        assertEquals("lldq", SearchInitials.initials("流浪地球"))
        assertTrue(SearchInitials.matches("ST", "三体"))
        assertTrue("substring, not only prefix", SearchInitials.matches("dq", "流浪地球"))
        assertFalse(SearchInitials.matches("ww", "三体"))
        assertTrue(SearchInitials.matches("st2", "三体 2"))
        assertTrue("plain text still matches", SearchInitials.matches("fri", "Friends"))
    }

    @Test
    fun candidatesMatchInitialsAndLiteralTextFromTheSystemInputField() {
        val idle = SearchUi().withSuggest(SuggestResponse(hot = listOf("三体", "流浪地球", "狂飙"), recent = listOf("繁花")))
        assertEquals(listOf("繁花", "三体", "流浪地球", "狂飙"), idle.candidates())
        val typed = idle.copy(text = "S").withSuggest(SuggestResponse(suggestions = listOf("三体动画", "三体"), recent = listOf("繁花")))
        assertEquals(listOf("三体动画", "三体"), typed.candidates())
        assertEquals(listOf("三体", "流浪地球", "狂飙"), typed.suggest.hot)
        assertEquals(listOf("流浪地球"), idle.copy(text = "地球").candidates())
    }
}
