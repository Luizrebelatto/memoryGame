package com.example.memorygame

data class GameState(
    val cards: List<MemoryCard> = emptyList(),
    val flippedCards: List<Int> = emptyList(),
    val moves: Int = 0,
    val pairsFound: Int = 0,
    val isGameComplete: Boolean = false,
    val isGameStarted: Boolean = false
)

