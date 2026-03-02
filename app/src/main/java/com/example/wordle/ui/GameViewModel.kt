package com.example.wordle.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.wordle.data.AppDatabase
import com.example.wordle.data.WordRepository
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WordRepository

    // Grid 6 rows x 5 columns
    private val _grid = MutableLiveData<List<List<Cell>>>()
    val grid: LiveData<List<List<Cell>>> = _grid

    private val _gameState = MutableLiveData<GameState>(GameState.Playing)
    val gameState: LiveData<GameState> = _gameState

    private val _currentInput = MutableLiveData("")
    val currentInput: LiveData<String> = _currentInput

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private var targetWord = ""
    private var currentAttempt = 0

    init {
        val dao = AppDatabase.getDatabase(application).gameDao()
        repository = WordRepository(dao)
        startNewGame()
    }

    fun startNewGame() {
        targetWord = repository.getRandomWord()
        currentAttempt = 0
        _currentInput.value = ""
        _gameState.value = GameState.Playing

        // Init empty grid
        val emptyRow = List(5) { Cell() }
        _grid.value = List(6) { emptyRow }
    }

    fun appendLetter(char: Char) {
        if (_gameState.value != GameState.Playing) return
        val current = _currentInput.value ?: ""
        if (current.length < 5) {
            _currentInput.value = current + char
            updateGridPreview()
        }
    }

    fun deleteLetter() {
        if (_gameState.value != GameState.Playing) return
        val current = _currentInput.value ?: ""
        if (current.isNotEmpty()) {
            _currentInput.value = current.dropLast(1)
            updateGridPreview()
        }
    }

    fun submitWord() {
        if (_gameState.value != GameState.Playing) return
        val guess = _currentInput.value ?: ""

        if (guess.length != 5) {
            _errorMessage.value = "Too short" // Будет перехвачено во фрагменте для Toast
            return
        }

        val checkedRow = checkWordLogic(guess, targetWord)

        // Update Grid permanent
        val currentGrid = _grid.value?.toMutableList() ?: return
        currentGrid[currentAttempt] = checkedRow
        _grid.value = currentGrid

        if (guess == targetWord) {
            finishGame(true)
        } else {
            currentAttempt++
            if (currentAttempt >= 6) {
                finishGame(false)
            } else {
                _currentInput.value = ""
            }
        }
    }

    private fun updateGridPreview() {
        val currentGrid = _grid.value?.toMutableList() ?: return
        val input = _currentInput.value ?: ""
        val previewRow = input.map { Cell(it, LetterState.DEFAULT) } +
                List(5 - input.length) { Cell() }
        currentGrid[currentAttempt] = previewRow
        _grid.value = currentGrid
    }

    private fun finishGame(isWin: Boolean) {
        _gameState.value = if (isWin) GameState.Won else GameState.Lost(targetWord)
        viewModelScope.launch {
            repository.saveGame(isWin, currentAttempt + 1, targetWord)
        }
    }

    fun clearError() { _errorMessage.value = null }

    // Логика Wordle
    private fun checkWordLogic(guess: String, target: String): List<Cell> {
        val result = MutableList(5) { Cell(guess[it], LetterState.ABSENT) }
        val targetChars = target.toMutableList()

        // 1. Green pass
        for (i in 0 until 5) {
            if (guess[i] == target[i]) {
                result[i] = Cell(guess[i], LetterState.CORRECT)
                targetChars[i] = '*'
            }
        }
        // 2. Yellow pass
        for (i in 0 until 5) {
            if (result[i].state != LetterState.CORRECT) {
                val char = guess[i]
                val indexInTarget = targetChars.indexOf(char)
                if (indexInTarget != -1) {
                    result[i] = Cell(char, LetterState.PRESENT)
                    targetChars[indexInTarget] = '*'
                }
            }
        }
        return result
    }
}

sealed class GameState {
    object Playing : GameState()
    object Won : GameState()
    data class Lost(val word: String) : GameState()
}