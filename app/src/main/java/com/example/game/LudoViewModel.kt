package com.example.game

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

val PATH_CELLS = listOf(
    Cell(1, 6), Cell(2, 6), Cell(3, 6), Cell(4, 6), Cell(5, 6),
    Cell(6, 5), Cell(6, 4), Cell(6, 3), Cell(6, 2), Cell(6, 1), Cell(6, 0),
    Cell(7, 0),
    Cell(8, 0), Cell(8, 1), Cell(8, 2), Cell(8, 3), Cell(8, 4), Cell(8, 5),
    Cell(9, 6), Cell(10, 6), Cell(11, 6), Cell(12, 6), Cell(13, 6), Cell(14, 6),
    Cell(14, 7),
    Cell(14, 8), Cell(13, 8), Cell(12, 8), Cell(11, 8), Cell(10, 8), Cell(9, 8),
    Cell(8, 9), Cell(8, 10), Cell(8, 11), Cell(8, 12), Cell(8, 13), Cell(8, 14),
    Cell(7, 14),
    Cell(6, 14), Cell(6, 13), Cell(6, 12), Cell(6, 11), Cell(6, 10), Cell(6, 9),
    Cell(5, 8), Cell(4, 8), Cell(3, 8), Cell(2, 8), Cell(1, 8), Cell(0, 8),
    Cell(0, 7),
    Cell(0, 6)
)

val SAFE_CELLS = setOf(0, 8, 13, 21, 26, 34, 39, 47)

fun getStartAbsIndex(color: PlayerColor) = when(color) {
    PlayerColor.RED -> 0
    PlayerColor.GREEN -> 13
    PlayerColor.BLUE -> 26
    PlayerColor.YELLOW -> 39
}

class LudoViewModel : ViewModel() {
    private val _state = MutableStateFlow(createInitialState())
    val state = _state.asStateFlow()

    private fun createInitialState(): GameState {
        val tokens = mutableListOf<Token>()
        PlayerColor.values().forEach { color ->
            for (i in 0..3) {
                tokens.add(Token(i, color))
            }
        }
        return GameState(tokens = tokens)
    }

    fun rollDice() {
        val currentState = _state.value
        if (!currentState.canRoll) return

        val roll = Random.nextInt(1, 7)
        var extraTurn = currentState.hasExtraTurn
        if (roll == 6) {
            extraTurn = true
        }

        val validMoves = getValidTokens(currentState.tokens, currentState.currentPlayer, roll)
        
        if (validMoves.isEmpty()) {
            val nextPlayer = if (extraTurn) currentState.currentPlayer else getNextPlayer(currentState.currentPlayer)
            val allTokensDone = hasPlayerWon(currentState.tokens, currentState.currentPlayer)
            if (allTokensDone) {
                _state.update { it.copy(message = "${currentState.currentPlayer} HAS WON!", validTokenIds = emptyList()) }
                return
            }
            
            _state.update { it.copy(
                diceValue = roll,
                canRoll = true,
                currentPlayer = nextPlayer,
                hasExtraTurn = false,
                message = "${currentState.currentPlayer.name} rolled $roll. No valid moves. ${nextPlayer.name}'s turn",
                validTokenIds = emptyList()
            )}
        } else {
            _state.update { it.copy(
                diceValue = roll,
                canRoll = false,
                hasExtraTurn = extraTurn,
                message = "${currentState.currentPlayer.name} rolled $roll. Select a token to move.",
                validTokenIds = validMoves.map { it.uniqueId() }
            )}
        }
    }

    private fun getNextPlayer(current: PlayerColor): PlayerColor {
        val values = PlayerColor.values()
        val nextIdx = (current.ordinal + 1) % values.size
        return values[nextIdx]
    }

    private fun hasPlayerWon(tokens: List<Token>, color: PlayerColor): Boolean {
        return tokens.filter { it.color == color }.all { it.state == TokenState.COMPLETED }
    }

    private fun getValidTokens(tokens: List<Token>, player: PlayerColor, dice: Int): List<Token> {
        return tokens.filter { it.color == player && isValidMove(it, dice) }
    }

    private fun isValidMove(token: Token, dice: Int): Boolean {
        return when (token.state) {
            TokenState.IN_BASE -> dice == 6
            TokenState.ON_PATH -> {
                val startIndex = getStartAbsIndex(token.color)
                val relIndex = (token.position - startIndex + 52) % 52
                if (relIndex + dice <= 50) true
                else {
                    val k = relIndex + dice - 51
                    k <= 5
                }
            }
            TokenState.ON_HOME_PATH -> {
                token.position + dice <= 5
            }
            TokenState.COMPLETED -> false
        }
    }

    fun onTokenClicked(token: Token) {
        val currentState = _state.value
        val dice = currentState.diceValue ?: return
        if (currentState.canRoll || token.color != currentState.currentPlayer) return
        if (!isValidMove(token, dice)) return

        var newTokens = currentState.tokens.toMutableList()
        val tokenIndex = newTokens.indexOfFirst { it.id == token.id && it.color == token.color }
        var updatedToken = newTokens[tokenIndex]
        
        var gotExtraTurn = currentState.hasExtraTurn

        when (token.state) {
            TokenState.IN_BASE -> {
                updatedToken = updatedToken.copy(state = TokenState.ON_PATH, position = getStartAbsIndex(token.color))
            }
            TokenState.ON_PATH -> {
                val startIndex = getStartAbsIndex(token.color)
                val relIndex = (token.position - startIndex + 52) % 52
                if (relIndex + dice <= 50) {
                    val newAbsIndex = (token.position + dice) % 52
                    updatedToken = updatedToken.copy(position = newAbsIndex)
                    
                    // Check capture
                    if (!SAFE_CELLS.contains(newAbsIndex)) {
                        var captured = false
                        for (i in newTokens.indices) {
                            val otherToken = newTokens[i]
                            if (otherToken.color != updatedToken.color && 
                                otherToken.state == TokenState.ON_PATH && 
                                otherToken.position == newAbsIndex) {
                                newTokens[i] = otherToken.copy(state = TokenState.IN_BASE, position = -1)
                                captured = true
                            }
                        }
                        if (captured) {
                            gotExtraTurn = true
                        }
                    }
                } else {
                    val k = relIndex + dice - 51
                    if (k == 5) {
                        updatedToken = updatedToken.copy(state = TokenState.COMPLETED, position = 5)
                        gotExtraTurn = true
                    } else {
                        updatedToken = updatedToken.copy(state = TokenState.ON_HOME_PATH, position = k)
                    }
                }
            }
            TokenState.ON_HOME_PATH -> {
                val newPos = token.position + dice
                if (newPos == 5) {
                    updatedToken = updatedToken.copy(state = TokenState.COMPLETED, position = 5)
                    gotExtraTurn = true
                } else {
                    updatedToken = updatedToken.copy(position = newPos)
                }
            }
            TokenState.COMPLETED -> Unit
        }

        newTokens[tokenIndex] = updatedToken

        val nextPlayer = if (gotExtraTurn) currentState.currentPlayer else getNextPlayer(currentState.currentPlayer)
        val allTokensDone = hasPlayerWon(newTokens, currentState.currentPlayer)
        
        val msg = if (allTokensDone) {
            "${currentState.currentPlayer.name} WINS!"
        } else {
            "${nextPlayer.name}'s turn. Roll the dice."
        }

        _state.update { it.copy(
            tokens = newTokens,
            canRoll = !allTokensDone,
            currentPlayer = if (allTokensDone) currentState.currentPlayer else nextPlayer,
            hasExtraTurn = if (allTokensDone) false else (gotExtraTurn && currentState.currentPlayer == nextPlayer),
            message = msg,
            diceValue = null,
            validTokenIds = emptyList()
        )}
    }
}
