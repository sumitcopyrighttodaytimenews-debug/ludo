package com.example.game

enum class PlayerColor { RED, GREEN, BLUE, YELLOW }

enum class TokenState { IN_BASE, ON_PATH, ON_HOME_PATH, COMPLETED }

data class Token(
    val id: Int,
    val color: PlayerColor,
    val state: TokenState = TokenState.IN_BASE,
    val position: Int = -1 
) {
    fun uniqueId(): String = "${color.name}_$id"
}

data class GameState(
    val currentPlayer: PlayerColor = PlayerColor.RED,
    val tokens: List<Token> = emptyList(),
    val diceValue: Int? = null,
    val canRoll: Boolean = true,
    val message: String = "Roll the dice",
    val hasExtraTurn: Boolean = false,
    val validTokenIds: List<String> = emptyList()
)

data class Cell(val x: Int, val y: Int)
