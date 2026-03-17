package com.example

import com.example.utilities.formatGreeting

class App {
    val greeting: String
        get() = formatGreeting("World")
}

fun main() {
    println(App().greeting)
}
