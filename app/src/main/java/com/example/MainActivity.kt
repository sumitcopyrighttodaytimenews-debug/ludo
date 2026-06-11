package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  private val viewModel: LudoViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          LudoGameScreen(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

@Composable
fun LudoGameScreen(viewModel: LudoViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Ludo",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        
        Text(
            text = state.message,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = state.currentPlayer.toColor()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LudoBoardBox(state = state, onTokenClick = { viewModel.onTokenClicked(it) })
        
        Spacer(modifier = Modifier.height(16.dp))
        
        DiceSection(state = state, onRoll = { viewModel.rollDice() })
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun LudoBoardBox(state: GameState, onTokenClick: (Token) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .aspectRatio(1f)
            .shadow(8.dp)
            .background(Color.White)
    ) {
        LudoBoardBackground(modifier = Modifier.fillMaxSize())
        
        val cellSize = maxWidth / 15f
        val locations = calculateTokenVisuals(state.tokens)
        
        for (token in state.tokens) {
            val valid = state.validTokenIds.contains(token.uniqueId())
            
            val pos = locations[token.uniqueId()] ?: Pair(0f, 0f)
            val dx = pos.first * cellSize.value
            val dy = pos.second * cellSize.value
            
            val animX by animateFloatAsState(targetValue = dx, animationSpec = tween(500))
            val animY by animateFloatAsState(targetValue = dy, animationSpec = tween(500))
            
            Box(modifier = Modifier
                .offset(animX.dp, animY.dp)
                .size(cellSize)
                .padding(cellSize.value.dp * 0.15f)
                .background(token.color.toColor(), CircleShape)
                .border(if (valid) 3.dp else 1.dp, if (valid) Color.White else Color.Black, CircleShape)
                .clip(CircleShape)
                .clickable(enabled = valid) {
                    onTokenClick(token)
                }
            ) {
                 Box(modifier = Modifier
                     .align(Alignment.Center)
                     .fillMaxSize(0.5f)
                     .background(Color.White.copy(alpha = 0.5f), CircleShape))
            }
        }
    }
}

@Composable
fun DiceSection(state: GameState, onRoll: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onRoll,
            enabled = state.canRoll,
            colors = ButtonDefaults.buttonColors(containerColor = state.currentPlayer.toColor()),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(60.dp).width(120.dp)
        ) {
            Text(
                text = if (state.diceValue != null) "${state.diceValue}" else "ROLL",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        if (state.hasExtraTurn) {
            Text(text = "Extra Turn!", color = state.currentPlayer.toColor(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
