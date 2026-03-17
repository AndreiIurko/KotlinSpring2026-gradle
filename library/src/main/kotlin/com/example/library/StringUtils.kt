package com.example.library

import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("com.example.library.StringUtils")

fun String.capitalize(): String =
    replaceFirstChar { it.uppercaseChar() }
        .also { logger.debug("capitalize: '{}' -> '{}'", this, it) }

fun String.wordCount(): Int =
    trim().split("\\s+".toRegex()).size
        .also { logger.debug("wordCount: '{}' -> {}", this, it) }
