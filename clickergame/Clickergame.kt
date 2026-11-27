
package com.example.clickergame

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ClickerGame(
    modifier: Modifier = Modifier,
    uiState: GameUiState,
    onTap: () -> Unit,
    onRestart: () -> Unit
) {

    val configuration = LocalConfiguration.current

    val isLandscape =
        configuration.screenWidthDp > configuration.screenHeightDp

    if (isLandscape) {

        // LANDSCAPE LAYOUT
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),

            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // TIMER
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "TIME LEFT",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${uiState.timeLeft}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.timeLeft <= 10)
                        Color.Red else Color.Black
                )
            }

            // TAP BUTTON
            Button(
                onClick = onTap,
                modifier = Modifier.size(160.dp),
                shape = CircleShape,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                ),

                enabled = !uiState.gameFinished
            ) {

                Text(
                    text = if (uiState.gameFinished)
                        "FINISHED" else "TAP!",

                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // SCORE
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "YOUR SCORE",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${uiState.counter}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Multiplier: ${uiState.multiplier}x",
                    color = Color(0xFF2196F3)
                )

                if (uiState.gameFinished) {

                    Text(
                        text = "TIME'S UP!",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = onRestart
                    ) {
                        Text("PLAY AGAIN")
                    }
                }
            }
        }

    } else {

        // PORTRAIT LAYOUT
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // TIMER
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "TIME LEFT",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${uiState.timeLeft}",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.timeLeft <= 10)
                        Color.Red else Color.Black
                )
            }

            // TAP BUTTON
            Button(
                onClick = onTap,
                modifier = Modifier.size(220.dp),
                shape = CircleShape,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                ),

                enabled = !uiState.gameFinished
            ) {

                Text(
                    text = if (uiState.gameFinished)
                        "FINISHED" else "TAP!",

                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // SCORE
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "YOUR SCORE",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${uiState.counter}",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Multiplier: ${uiState.multiplier}x",
                    fontSize = 18.sp,
                    color = Color(0xFF2196F3)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.gameFinished) {

                    Text(
                        text = "TIME'S UP!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onRestart
                    ) {

                        Text(
                            "PLAY AGAIN",
                            fontSize = 18.sp
                        )
                    }

                } else if (!uiState.gameStarted) {

                    Text(
                        text = "Press the button to start!",
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
