
package com.example.clickergame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import com.example.clickergame.ui.theme.ClickergameTheme
import kotlinx.coroutines.delay

// ITEM DATA
data class GameItem(
    val name: String,
    val cost: Int,
    val multiplier: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ClickergameTheme {
                MainScreen()
            }
        }
    }
}

// MAIN NAVIGATION SCREEN
@Composable
fun MainScreen() {

    var selectedScreen by rememberSaveable {
        mutableIntStateOf(0)
    }

    // SHARED SCORE
    var counter by rememberSaveable {
        mutableIntStateOf(0)
    }

    // SHARED MULTIPLIER
    var multiplier by rememberSaveable {
        mutableIntStateOf(1)
    }

    // PURCHASED ITEMS
    var purchasedItems by rememberSaveable {
        mutableStateOf(setOf<String>())
    }

    // SHARED TIMER
    var timeLeft by rememberSaveable {
        mutableIntStateOf(60)
    }

    var gameStarted by rememberSaveable {
        mutableStateOf(false)
    }

    var gameFinished by rememberSaveable {
        mutableStateOf(false)
    }

    // COUNTDOWN TIMER
    // This stays active when switching screens.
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = selectedScreen == 0,
                    onClick = { selectedScreen = 0 },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Game"
                        )
                    },
                    label = { Text("Game") }
                )

                NavigationBarItem(
                    selected = selectedScreen == 1,
                    onClick = { selectedScreen = 1 },
                    icon = {
                        Icon(
                            Icons.Default.List,
                            contentDescription = "Items"
                        )
                    },
                    label = { Text("Items") }
                )
            }
        }

    ) { innerPadding ->

        when (selectedScreen) {

            // GAME SCREEN
            0 -> ClickerGame(
                modifier = Modifier.padding(innerPadding),
                counter = counter,
                onCounterChange = { counter = it },
                multiplier = multiplier,
                timeLeft = timeLeft,
                gameStarted = gameStarted,
                gameFinished = gameFinished,
                onGameStartedChange = { gameStarted = it },
                onGameFinishedChange = { gameFinished = it },
                onTimeLeftChange = { timeLeft = it }
            )

            // ITEMS SHOP
            1 -> ItemScreen(
                modifier = Modifier.padding(innerPadding),
                counter = counter,
                multiplier = multiplier,
                purchasedItems = purchasedItems,
                onPurchase = { item ->

                    if (
                        counter >= item.cost &&
                        item.name !in purchasedItems
                    ) {

                        counter -= item.cost

                        multiplier *= item.multiplier

                        purchasedItems =
                            purchasedItems + item.name
                    }
                }
            )
        }
    }
}

// CLICKER GAME SCREEN
@Composable
fun ClickerGame(
    modifier: Modifier = Modifier,
    counter: Int,
    onCounterChange: (Int) -> Unit,
    multiplier: Int,
    timeLeft: Int,
    gameStarted: Boolean,
    gameFinished: Boolean,
    onGameStartedChange: (Boolean) -> Unit,
    onGameFinishedChange: (Boolean) -> Unit,
    onTimeLeftChange: (Int) -> Unit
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
                    text = "$timeLeft",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (timeLeft <= 10)
                        Color.Red else Color.Black
                )
            }

            // TAP BUTTON
            Button(
                onClick = {
                    if (!gameFinished) {

                        if (!gameStarted) {
                            onGameStartedChange(true)
                        }

                        onCounterChange(counter + multiplier)
                    }
                },

                modifier = Modifier.size(160.dp),
                shape = CircleShape,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                ),

                enabled = !gameFinished
            ) {

                Text(
                    text = if (gameFinished)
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
                    text = "$counter",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Multiplier: ${multiplier}x",
                    color = Color(0xFF2196F3)
                )

                if (gameFinished) {

                    Text(
                        text = "TIME'S UP!",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            onTimeLeftChange(60)
                            onGameStartedChange(false)
                            onGameFinishedChange(false)
                        }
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
                    text = "$timeLeft",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (timeLeft <= 10)
                        Color.Red else Color.Black
                )
            }

            // TAP BUTTON
            Button(
                onClick = {
                    if (!gameFinished) {

                        if (!gameStarted) {
                            onGameStartedChange(true)
                        }

                        onCounterChange(counter + multiplier)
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
                    text = if (gameFinished)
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
                    text = "$counter",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Multiplier: ${multiplier}x",
                    fontSize = 18.sp,
                    color = Color(0xFF2196F3)
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                            onTimeLeftChange(60)
                            onGameStartedChange(false)
                            onGameFinishedChange(false)
                        }
                    ) {
                        Text(
                            "PLAY AGAIN",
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
}

// ITEMS SHOP SCREEN
@Composable
fun ItemScreen(
    modifier: Modifier = Modifier,
    counter: Int,
    multiplier: Int,
    purchasedItems: Set<String>,
    onPurchase: (GameItem) -> Unit
) {

    val itemList = listOf(

        GameItem("Apple", 10, 2),
        GameItem("Banana", 25, 2),
        GameItem("Orange", 50, 2),
        GameItem("Grapes", 100, 2),
        GameItem("Strawberry", 200, 2),
        GameItem("Watermelon", 400, 2),
        GameItem("Pineapple", 800, 2),
        GameItem("Mango", 1500, 2),
        GameItem("Blueberry", 3000, 2),
        GameItem("Kiwi", 5000, 2)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "ITEM SHOP",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // CURRENT SCORE
        Text(
            text = "Your Score: $counter",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // CURRENT MULTIPLIER
        Text(
            text = "Current Multiplier: ${multiplier}x",
            fontSize = 18.sp,
            color = Color(0xFF2196F3)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(itemList) { item ->

                val isPurchased =
                    item.name in purchasedItems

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

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = item.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Cost: ${item.cost} points"
                            )

                            Text(
                                text = "Multiplier: x${item.multiplier}",
                                color = Color(0xFF2196F3)
                            )
                        }

                        Button(
                            onClick = {
                                onPurchase(item)
                            },

                            enabled = counter >= item.cost &&
                                    !isPurchased
                        ) {

                            Text(
                                text = if (isPurchased)
                                    "OWNED"
                                else
                                    "BUY"
                            )
                        }
                    }
                }
            }
        }
    }
}
