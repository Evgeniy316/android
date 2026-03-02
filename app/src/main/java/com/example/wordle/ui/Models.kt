package com.example.wordle.ui

enum class LetterState { DEFAULT, CORRECT, PRESENT, ABSENT }

data class Cell(
    val char: Char = ' ',
    val state: LetterState = LetterState.DEFAULT
)