package com.example.emailpopup.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailSuggestionTest {

    @Test
    fun keepsTheOriginalSuffixCatalogInOrder() {
        assertEquals(
            listOf(
                "@sina.com",
                "@163.com",
                "@qq.com",
                "@126.com",
                "@vip.sina.com",
                "@sina.cn",
                "@hotmail.com",
                "@gmail.com",
                "@sohu.com",
                "@139.com",
                "@wo.com.cn",
                "@189.cn",
                "@21cn.com",
            ),
            EmailSuffixes.common,
        )
    }

    @Test
    fun staysClosedUntilAtSign() {
        assertTrue(suggestEmails("").isEmpty())
        assertTrue(suggestEmails("jack").isEmpty())
    }

    @Test
    fun listsEverySuffixAfterAtSignAndKeepsLocalPart() {
        assertEquals(
            EmailSuffixes.common.map { "Jack$it" },
            suggestEmails("Jack@"),
        )
    }

    @Test
    fun filtersByTheTypedDomainPrefix() {
        assertEquals(listOf("jack@gmail.com"), suggestEmails("jack@g"))
        assertEquals(
            listOf("jack@163.com", "jack@126.com", "jack@139.com", "jack@189.cn"),
            suggestEmails("jack@1"),
        )
        assertEquals(
            listOf("a@sina.com", "a@sina.cn"),
            suggestEmails("a@sina"),
        )
        assertEquals(listOf("a@vip.sina.com"), suggestEmails("a@vip"))
    }

    @Test
    fun hidesTheListWhenTheAddressAlreadyMatches() {
        assertTrue(suggestEmails("jack@gmail.com").isEmpty())
        assertTrue(suggestEmails("jack@GMAIL.COM").isEmpty())
    }

    @Test
    fun matchesDomainCaseInsensitively() {
        assertEquals(listOf("Jack@gmail.com"), suggestEmails("Jack@GM"))
    }

    @Test
    fun ignoresTextAfterASecondAtSign() {
        assertTrue(suggestEmails("a@b@c").isEmpty())
    }
}
