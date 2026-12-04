
package com.example.clickergame

data class GameUiState(
    val counter: Int = 0,
    val multiplier: Int = 1,
    val purchasedItems: Set<String> = emptySet(),
    val timeLeft: Int = 60,
    val gameStarted: Boolean = false,
    val gameFinished: Boolean = false,
    val scoreUploaded: Boolean = false,
    val isUploadingScore: Boolean = false,
    val uploadError: String? = null
)

data class LeaderboardUiState(
    val entries: List<LeaderboardEntry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
