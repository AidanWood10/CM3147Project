
package com.example.clickergame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.clickergame.ui.theme.ClickergameTheme
import kotlinx.coroutines.delay
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ClickergameTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ClickerGame(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ClickerGame(modifier: Modifier = Modifier) {

    var counter by rememberSaveable { mutableIntStateOf(0) }
    var timeLeft by rememberSaveable { mutableIntStateOf(60) }
    var gameStarted by rememberSaveable { mutableStateOf(false) }
    var gameFinished by rememberSaveable { mutableStateOf(false) }

    // Countdown timer
    LaunchedEffect(gameStarted, gameFinished) {
        if (gameStarted && !gameFinished) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            gameFinished = true
            gameStarted = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // Timer at the top
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TIME LEFT",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$timeLeft",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (timeLeft <= 10) Color.Red else Color.Black
            )
        }

        // Main clicking button
        Button(
            onClick = {
                if (!gameFinished) {
                    if (!gameStarted) {
                        gameStarted = true
                    }
                    counter++
                }
            },
            modifier = Modifier.size(220.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3)
            ),
            enabled = !gameFinished
        ) {
            Text(
                text = if (gameFinished) "FINISHED"
                else "TAP!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Counter at the bottom
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "YOUR SCORE",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$counter",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game over message and restart button
            if (gameFinished) {
                Text(
                    text = "TIME'S UP!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        counter = 0
                        timeLeft = 60
                        gameStarted = false
                        gameFinished = false
                    }
                ) {
                    Text(
                        text = "PLAY AGAIN",
                        fontSize = 18.sp
                    )
                }
            } else if (!gameStarted) {
                Text(
                    text = "Press the button to start!",
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ClickerGamePreview() {
    ClickergameTheme {
        ClickerGame()
    }
}
