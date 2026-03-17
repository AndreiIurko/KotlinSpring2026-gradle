package com.example.utilities;

import com.example.library.StringUtilsKt;

public class Formatter {

    public static String formatGreeting(String name) {
        String capitalized = StringUtilsKt.capitalize(name);
        int words = StringUtilsKt.wordCount(name);
        return "Hello, " + capitalized + "! Your name has " + words + " word(s).";
    }
}
