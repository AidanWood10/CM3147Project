
package com.example.clickergame

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LeaderboardScreen(
    leaderboard: List<LeaderboardEntry>,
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
            onClick = onRefresh
        ) {
            Text("REFRESH")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (leaderboard.isEmpty()) {

            Text("No scores available yet.")

        } else {

            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                itemsIndexed(leaderboard) { index, entry ->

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
