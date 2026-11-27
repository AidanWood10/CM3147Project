
package com.example.clickergame

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color

@Composable
fun ItemScreen(
    modifier: Modifier = Modifier,
    uiState: GameUiState,
    onPurchase: (GameItem) -> Unit
) {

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
            text = "Your Score: ${uiState.counter}",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // CURRENT MULTIPLIER
        Text(
            text = "Current Multiplier: ${uiState.multiplier}x",
            fontSize = 18.sp,
            color = Color(0xFF2196F3)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(GameItems.itemList) { item ->

                val isPurchased =
                    item.name in uiState.purchasedItems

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

                            enabled = uiState.counter >= item.cost &&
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
