package com.example.library

fun String.capitalize(): String =
    replaceFirstChar { it.uppercaseChar() }

fun String.wordCount(): Int =
    trim().split("\\s+".toRegex()).size
