package com.example.wordle.data

class WordRepository(private val gameDao: GameDao) {
    // В реальном приложении загружать из assets
    private val dictionary = listOf("APPLE", "BERRY", "CHERRY", "DELTA", "EAGLE", "GLASS", "HOUSE")

    fun getRandomWord(): String = dictionary.random()

    fun getAllHistory() = gameDao.getAllHistory()

    suspend fun saveGame(isWin: Boolean, attempts: Int, word: String) {
        gameDao.insertGame(GameResultEntity(wasWon = isWin, attemptsUsed = attempts, word = word))
    }
}