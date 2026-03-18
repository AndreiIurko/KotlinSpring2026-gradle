package com.example

import com.example.utilities.Formatter
//import com.example.shared.Library

class App {
    val greeting: String
        get() = Formatter.formatGreeting("World")
}

fun main() {
    println(App().greeting)
    //println("Shared library works: ${Library().someLibraryMethod()}")
}
