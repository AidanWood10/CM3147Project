
package com.example.clickergame

data class GameUiState(
    val counter: Int = 0,
    val multiplier: Int = 1,
    val purchasedItems: Set<String> = emptySet(),
    val timeLeft: Int = 60,
    val scoreUploaded: Boolean = false,
    val uploadError: String? = null,
    val gameStarted: Boolean = false,
    val gameFinished: Boolean = false

)
