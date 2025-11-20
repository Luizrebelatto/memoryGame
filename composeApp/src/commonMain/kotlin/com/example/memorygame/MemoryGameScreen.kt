package com.example.memorygame

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun MemoryGameScreen() {
    var game by remember { mutableStateOf(MemoryGame(4)) }
    var gameState by remember { mutableStateOf(game.getState()) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(gameState.flippedCards.size) {
        if (gameState.flippedCards.size == 2) {
            delay(1000)
            game.resetFlippedCards()
            gameState = game.getState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Jogo da Memória",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Score and Moves
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatCard("Movimentos", gameState.moves.toString())
            StatCard("Pares", "${gameState.pairsFound}/8")
            StatCard("Pontuação", game.getScore().toString())
        }

        // Game Grid
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val gridSize = 4
                val cards = gameState.cards.chunked(gridSize)
                
                cards.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { card ->
                            MemoryCardView(
                                card = card,
                                onClick = {
                                    game.flipCard(card.id)
                                    gameState = game.getState()
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Reset Button
        Button(
            onClick = { showResetDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Novo Jogo", fontSize = 18.sp)
        }

        // Game Complete Dialog
        if (gameState.isGameComplete) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Parabéns! 🎉") },
                text = {
                    Column {
                        Text("Você completou o jogo!")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Movimentos: ${gameState.moves}")
                        Text("Pontuação: ${game.getScore()}")
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            game.startNewGame()
                            gameState = game.getState()
                        }
                    ) {
                        Text("Jogar Novamente")
                    }
                }
            )
        }

        // Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Novo Jogo") },
                text = { Text("Deseja iniciar um novo jogo?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            game.startNewGame()
                            gameState = game.getState()
                            showResetDialog = false
                        }
                    ) {
                        Text("Sim")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showResetDialog = false }
                    ) {
                        Text("Não")
                    }
                }
            )
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.width(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun MemoryCardView(card: MemoryCard, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "card_rotation"
    )

    val backgroundColor = if (card.isMatched) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else if (card.isFlipped) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }

    val contentColor = if (card.isMatched) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else if (card.isFlipped) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Box(
        modifier = Modifier
            .size(70.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = !card.isMatched && !card.isFlipped) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            // Mostra o valor da carta
            Text(
                text = if (card.isFlipped || card.isMatched) card.value.toString() else "?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        } else {
            // Mostra o verso da carta
            Text(
                text = "?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

