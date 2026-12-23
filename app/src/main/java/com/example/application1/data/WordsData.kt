package com.example.application1.data

const val MAX_NO_OF_WORDS = 10
const val SCORE_INCREASE = 20

val allWords: Set<String> = setOf(
    "android", "kotlin", "tutorial", "code", "app",
    "program", "developer", "studio", "compose", "viewmodel",
    "activity", "fragment", "coroutine", "flow", "retrofit"
)

fun getUnscrambledWord(scrambledWord: String): String {
    val sortedScrambled = scrambledWord.toCharArray().sorted()
    return allWords.firstOrNull { it.toCharArray().sorted() == sortedScrambled } ?: ""
}