
package com.example.clickergame

data class GameItem(
    val name: String,
    val cost: Int,
    val multiplier: Int
)

object GameItems {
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
}
