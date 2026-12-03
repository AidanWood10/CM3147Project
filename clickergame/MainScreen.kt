
package com.example.clickergame

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainScreen(
    viewModel: GameViewModel = viewModel()
) {

    var selectedScreen by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Observe game state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Observe leaderboard state
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        bottomBar = {

            NavigationBar {

                // GAME TAB
                NavigationBarItem(
                    selected = selectedScreen == 0,
                    onClick = {
                        selectedScreen = 0
                    },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Game"
                        )
                    },
                    label = {
                        Text("Game")
                    }
                )

                // ITEMS TAB
                NavigationBarItem(
                    selected = selectedScreen == 1,
                    onClick = {
                        selectedScreen = 1
                    },
                    icon = {
                        Icon(
                            Icons.Default.List,
                            contentDescription = "Items"
                        )
                    },
                    label = {
                        Text("Items")
                    }
                )

                // LEADERBOARD TAB
                NavigationBarItem(
                    selected = selectedScreen == 2,
                    onClick = {
                        selectedScreen = 2
                        viewModel.loadLeaderboard()
                    },
                    icon = {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = "Leaderboard"
                        )
                    },
                    label = {
                        Text("Leaderboard")
                    }
                )
            }
        }

    ) { innerPadding ->

        when (selectedScreen) {

            // GAME SCREEN
            0 -> ClickerGame(
                modifier = Modifier.padding(innerPadding),
                uiState = uiState,
                onTap = viewModel::onTap,
                onRestart = viewModel::restartGame
            )

            // ITEM SHOP
            1 -> ItemScreen(
                modifier = Modifier.padding(innerPadding),
                uiState = uiState,
                onPurchase = viewModel::purchaseItem
            )

            // LEADERBOARD SCREEN
            2 -> LeaderboardScreen(
                leaderboard = leaderboard,
                onRefresh = viewModel::loadLeaderboard
            )
        }
    }
}
