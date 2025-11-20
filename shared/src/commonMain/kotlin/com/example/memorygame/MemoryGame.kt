package com.example.memorygame

class MemoryGame(private val gridSize: Int = 4) {
    private var state = GameState()
    private val totalPairs = (gridSize * gridSize) / 2

    init {
        startNewGame()
    }

    fun getState(): GameState = state

    fun startNewGame() {
        val cardValues = (1..totalPairs).flatMap { listOf(it, it) }
        val shuffledValues = cardValues.shuffled()
        
        val cards = shuffledValues.mapIndexed { index, value ->
            MemoryCard(id = index, value = value)
        }
        
        state = GameState(
            cards = cards,
            flippedCards = emptyList(),
            moves = 0,
            pairsFound = 0,
            isGameComplete = false,
            isGameStarted = true
        )
    }

    fun flipCard(cardId: Int): GameState {
        if (state.isGameComplete) return state
        
        val card = state.cards.find { it.id == cardId } ?: return state
        
        // Não permite virar cartas já viradas ou já combinadas
        if (card.isFlipped || card.isMatched) return state
        
        // Se já há 2 cartas viradas, não permite virar mais
        if (state.flippedCards.size >= 2) return state
        
        val updatedCards = state.cards.map {
            if (it.id == cardId) {
                it.copy(isFlipped = true)
            } else {
                it
            }
        }
        
        val newFlippedCards = state.flippedCards + cardId
        var newMoves = state.moves
        var newPairsFound = state.pairsFound
        var isGameComplete = false
        
        // Se há 2 cartas viradas, verifica se são um par
        if (newFlippedCards.size == 2) {
            newMoves++
            val card1 = updatedCards.find { it.id == newFlippedCards[0] }!!
            val card2 = updatedCards.find { it.id == newFlippedCards[1] }!!
            
            if (card1.value == card2.value) {
                // Par encontrado!
                val finalCards = updatedCards.map {
                    if (it.id == card1.id || it.id == card2.id) {
                        it.copy(isMatched = true, isFlipped = true)
                    } else {
                        it
                    }
                }
                
                newPairsFound++
                isGameComplete = newPairsFound == totalPairs
                
                state = state.copy(
                    cards = finalCards,
                    flippedCards = emptyList(),
                    moves = newMoves,
                    pairsFound = newPairsFound,
                    isGameComplete = isGameComplete
                )
            } else {
                // Não é um par, mantém as cartas viradas temporariamente
                state = state.copy(
                    cards = updatedCards,
                    flippedCards = newFlippedCards,
                    moves = newMoves
                )
            }
        } else {
            // Apenas uma carta virada
            state = state.copy(
                cards = updatedCards,
                flippedCards = newFlippedCards
            )
        }
        
        return state
    }

    fun resetFlippedCards() {
        if (state.flippedCards.size == 2) {
            val updatedCards = state.cards.map { card ->
                if (state.flippedCards.contains(card.id) && !card.isMatched) {
                    card.copy(isFlipped = false)
                } else {
                    card
                }
            }
            
            state = state.copy(
                cards = updatedCards,
                flippedCards = emptyList()
            )
        }
    }

    fun getScore(): Int {
        // Pontuação baseada em pares encontrados e movimentos
        // Menos movimentos = maior pontuação
        if (state.moves == 0) return 0
        return (state.pairsFound * 100) - (state.moves * 5)
    }
}

