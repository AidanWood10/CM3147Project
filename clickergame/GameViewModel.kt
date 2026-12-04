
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

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _leaderboard =
        MutableStateFlow(LeaderboardUiState())

    val leaderboard: StateFlow<LeaderboardUiState> =
        _leaderboard.asStateFlow()

    private val firebaseRepository = FirebaseRepository()

    private var timerJob: Job? = null
    private var leaderboardJob: Job? = null
    private var uploadJob: Job? = null

    private val playerName = "Player"

    private var pendingScore: Int? = null

    // PLAYER TAP
    fun onTap() {

        val state = _uiState.value

        if (state.gameFinished) return

        if (!state.gameStarted) {
            _uiState.update {
                it.copy(gameStarted = true)
            }

            startTimer()
        }

        _uiState.update {
            if (it.gameFinished) it
            else it.copy(counter = it.counter + it.multiplier)
        }
    }

    // COUNTDOWN TIMER
    private fun startTimer() {

        timerJob?.cancel()

        timerJob = viewModelScope.launch {

            while (_uiState.value.timeLeft > 0) {

                delay(1000L)

                val current = _uiState.value

                if (current.timeLeft <= 1) {

                    val finalScore = current.counter

                    pendingScore = finalScore

                    _uiState.update {
                        it.copy(
                            timeLeft = 0,
                            gameFinished = true,
                            gameStarted = false
                        )
                    }

                    uploadFinalScore(finalScore)

                    break

                } else {

                    _uiState.update {
                        it.copy(timeLeft = it.timeLeft - 1)
                    }
                }
            }
        }
    }

    // UPLOAD FINAL SCORE
    private fun uploadFinalScore(score: Int) {

        if (uploadJob?.isActive == true) return

        _uiState.update {
            it.copy(
                isUploadingScore = true,
                scoreUploaded = false,
                uploadError = null
            )
        }

        uploadJob = viewModelScope.launch {

            try {

                firebaseRepository.uploadScore(
                    playerName = playerName,
                    score = score
                )

                _uiState.update {
                    it.copy(
                        isUploadingScore = false,
                        scoreUploaded = true,
                        uploadError = null
                    )
                }

                pendingScore = null

                // Refresh leaderboard after successful upload
                loadLeaderboard()

            } catch (e: Exception) {

                android.util.Log.e(
                    "FirebaseUpload",
                    "Score upload failed",
                    e
                )

                _uiState.update {
                    it.copy(
                        isUploadingScore = false,
                        scoreUploaded = false,
                        uploadError = friendlyError(e)
                    )
                }
            }
        }
    }

    // RETRY FAILED UPLOAD
    fun retryUpload() {

        val score = pendingScore ?: return

        uploadFinalScore(score)
    }

    // PURCHASE ITEM
    fun purchaseItem(item: GameItem) {

        _uiState.update { state ->

            if (
                state.counter >= item.cost &&
                item.name !in state.purchasedItems &&
                !state.gameFinished
            ) {

                state.copy(
                    counter = state.counter - item.cost,
                    multiplier = state.multiplier * item.multiplier,
                    purchasedItems = state.purchasedItems + item.name
                )

            } else {
                state
            }
        }
    }

    // LOAD LEADERBOARD
    fun loadLeaderboard() {

        if (leaderboardJob?.isActive == true) return

        leaderboardJob = viewModelScope.launch {

            _leaderboard.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {

                val entries =
                    firebaseRepository.getLeaderboard()

                _leaderboard.value = LeaderboardUiState(
                    entries = entries,
                    isLoading = false,
                    error = null
                )

            } catch (e: Exception) {

                android.util.Log.e(
                    "FirebaseLeaderboard",
                    "Failed to load leaderboard",
                    e
                )

                _leaderboard.update {
                    it.copy(
                        isLoading = false,
                        error = friendlyError(e)
                    )
                }
            }
        }
    }

    // FRIENDLY ERROR MESSAGES
    private fun friendlyError(e: Exception): String {

        val message = e.message.orEmpty()

        return when {
            message.contains("Unable to resolve host", true) ->
                "No internet connection. Please check your connection."

            message.contains("SocketTimeoutException", true) ->
                "The server took too long to respond. Please try again."

            message.contains("Permission denied", true) ||
                    message.contains("401") ||
                    message.contains("403") ->
                "Firebase access was denied. Please check your database rules."

            message.contains("404") ->
                "The Firebase database could not be found. Check your database URL."

            message.contains("500") ||
                    message.contains("503") ->
                "Firebase is temporarily unavailable. Please try again later."

            else ->
                "Something went wrong. Please try again."
        }
    }

    // RESTART GAME
    fun restartGame() {

        timerJob?.cancel()
        uploadJob?.cancel()

        timerJob = null
        uploadJob = null
        pendingScore = null

        _uiState.value = GameUiState()

    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        leaderboardJob?.cancel()
        uploadJob?.cancel()
    }
}
