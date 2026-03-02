package com.example.wordle.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wasWon: Boolean,
    val attemptsUsed: Int,
    val word: String,
    val timestamp: Long = System.currentTimeMillis()
)