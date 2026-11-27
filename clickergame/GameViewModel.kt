
package com.example.clickergame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    // PRIVATE UI STATE
    private val _uiState = MutableStateFlow(GameUiState())

    // PUBLIC UI STATE
    val uiState: StateFlow<GameUiState> =
        _uiState.asStateFlow()

    private var timerJob: Job? = null

    // HANDLE PLAYER TAP
    fun onTap() {

        val currentState = _uiState.value

        if (currentState.gameFinished) return

        // Start the game on the first tap
        if (!currentState.gameStarted) {

            _uiState.update {
                it.copy(gameStarted = true)
            }

            startTimer()
        }

        // Increase score using multiplier
        _uiState.update { state ->

            if (state.gameFinished) {
                state
            } else {
                state.copy(
                    counter = state.counter + state.multiplier
                )
            }
        }
    }

    // START COUNTDOWN TIMER
    private fun startTimer() {

        timerJob?.cancel()

        timerJob = viewModelScope.launch {

            while (true) {

                delay(1000L)

                _uiState.update { state ->

                    if (state.timeLeft <= 1) {

                        state.copy(
                            timeLeft = 0,
                            gameFinished = true,
                            gameStarted = false
                        )

                    } else {

                        state.copy(
                            timeLeft = state.timeLeft - 1
                        )
                    }
                }

                // Stop timer when time reaches zero
                if (_uiState.value.gameFinished) {
                    break
                }
            }
        }
    }

    // PURCHASE ITEM
    fun purchaseItem(item: GameItem) {

        _uiState.update { state ->

            if (
                state.counter >= item.cost &&
                item.name !in state.purchasedItems
            ) {

                state.copy(
                    counter = state.counter - item.cost,

                    multiplier =
                        state.multiplier * item.multiplier,

                    purchasedItems =
                        state.purchasedItems + item.name
                )

            } else {
                state
            }
        }
    }

    // RESTART GAME
    fun restartGame() {

        timerJob?.cancel()
        timerJob = null

        _uiState.update { state ->

            state.copy(
                timeLeft = 60,
                gameStarted = false,
                gameFinished = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
