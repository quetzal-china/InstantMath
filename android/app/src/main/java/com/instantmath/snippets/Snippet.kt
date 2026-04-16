package com.instantmath.snippets

data class Snippet(
    val id: String,
    val label: String,
    val insertText: String,
    val cursorOffset: Int = 0
)

