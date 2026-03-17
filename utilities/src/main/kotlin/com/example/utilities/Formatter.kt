package com.example.utilities

import com.example.library.capitalize
import com.example.library.wordCount

fun formatGreeting(name: String): String {
    val capitalized = name.capitalize()
    return "Hello, $capitalized! Your name has ${name.wordCount()} word(s)."
}
