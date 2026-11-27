package com.example.mywishlist

object WishRules {
    const val MAX_TITLE = 80
    const val MAX_DESCRIPTION = 2000

    fun cleanTitle(value: String) = value.trim().replace(Regex("\\s+"), " ")
    fun validTitle(value: String) = cleanTitle(value).length in 1..MAX_TITLE
    fun validDescription(value: String) = value.trim().length <= MAX_DESCRIPTION
}
