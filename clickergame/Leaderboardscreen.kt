
package com.example.clickergame

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LeaderboardScreen(
    leaderboard: LeaderboardUiState,
    onRefresh: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "LEADERBOARD",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRefresh,
            enabled = !leaderboard.isLoading
        ) {
            Text("REFRESH")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {

            // LOADING
            leaderboard.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator()

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Loading leaderboard...")
                    }
                }
            }

            // ERROR
            leaderboard.error != null -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Unable to load leaderboard",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = leaderboard.error,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = onRefresh) {
                            Text("TRY AGAIN")
                        }
                    }
                }
            }

            // EMPTY LEADERBOARD
            leaderboard.entries.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🏆",
                            fontSize = 48.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No scores yet!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Be the first to set a high score!"
                        )
                    }
                }
            }

            // LEADERBOARD DATA
            else -> {

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    itemsIndexed(leaderboard.entries) { index, entry ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween,

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column {

                                    Text(
                                        text = "#${index + 1} ${entry.playerName}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text("Score: ${entry.score}")
                                }

                                when (index) {
                                    0 -> Text("🥇", fontSize = 28.sp)
                                    1 -> Text("🥈", fontSize = 28.sp)
                                    2 -> Text("🥉", fontSize = 28.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
