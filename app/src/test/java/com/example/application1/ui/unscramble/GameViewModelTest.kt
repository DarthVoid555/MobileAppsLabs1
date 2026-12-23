package com.example.application1.ui.unscramble

import com.example.application1.data.MAX_NO_OF_WORDS
import com.example.application1.data.SCORE_INCREASE
import com.example.application1.data.getUnscrambledWord
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

class GameViewModelTest {
    private val viewModel = GameViewModel()

    @Test
    fun gameViewModel_IncorrectGuess_ErrorFlagSet() {
        viewModel.updateUserGuess("wrongWord")
        viewModel.checkUserGuess()
        val currentGameUiState = viewModel.uiState.value
        assertTrue(currentGameUiState.isGuessedWordWrong)
    }

    @Test
    fun gameViewModel_Initialization_FirstWordLoaded() {
        val gameUiState = viewModel.uiState.value
        val unScrambledWord = getUnscrambledWord(gameUiState.currentScrambledWord)
        assertFalse(gameUiState.isGuessedWordWrong)
        assertTrue(unScrambledWord.isNotEmpty())
    }

    @Test
    fun gameViewModel_AllWordsGuessed_UiStateUpdatedCorrectly() {
        var currentGameUiState = viewModel.uiState.value
        var correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)

        for (i in 1..MAX_NO_OF_WORDS) {
            viewModel.updateUserGuess(correctPlayerWord)
            viewModel.checkUserGuess()
            currentGameUiState = viewModel.uiState.value
            if (i < MAX_NO_OF_WORDS) {
                correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)
            }
        }
        assertTrue(currentGameUiState.isGameOver)
        assertEquals(MAX_NO_OF_WORDS * SCORE_INCREASE, currentGameUiState.score)
    }


    @Test
    fun gameViewModel_WordSkipped_ScoreUnchangedAndWordCountIncreased() {
        var currentGameUiState = viewModel.uiState.value
        val initialScore = currentGameUiState.score
        val initialWordCount = currentGameUiState.currentWordCount

        viewModel.skipWord()

        currentGameUiState = viewModel.uiState.value
        assertEquals(initialScore, currentGameUiState.score)
        assertEquals(initialWordCount + 1, currentGameUiState.currentWordCount)
    }
}