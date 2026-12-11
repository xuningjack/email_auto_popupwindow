package com.example.emailpopup.domain

/**
 * Suffixes carried over from the original popup. Order is part of the UI:
 * the list is shown in this sequence, not sorted.
 */
object EmailSuffixes {
    val common: List<String> = listOf(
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
    )
}

/**
 * Builds full addresses from [input] once it contains `@`.
 *
 * The local part is everything before the first `@` and keeps the user's
 * casing. Matching is case-insensitive so OEM keyboards that capitalize the
 * first letter still find `gmail.com`. An address that already equals a
 * candidate is omitted, which closes the list after a selection.
 */
fun suggestEmails(
    input: String,
    suffixes: List<String> = EmailSuffixes.common,
): List<String> {
    if ('@' !in input) return emptyList()
    val localPart = input.substringBefore('@')
    return suffixes.mapNotNull { suffix ->
        val candidate = localPart + suffix
        if (candidate.contains(input, ignoreCase = true) &&
            !candidate.equals(input, ignoreCase = true)
        ) {
            candidate
        } else {
            null
        }
    }
}
