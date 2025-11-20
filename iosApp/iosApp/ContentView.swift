import SwiftUI
import Shared

struct ContentView: View {
    @StateObject private var gameViewModel = MemoryGameViewModel()
    
    var body: some View {
        NavigationView {
            VStack(spacing: 20) {
                Text("Jogo da Memória")
                    .font(.largeTitle)
                    .fontWeight(.bold)
                    .foregroundColor(.blue)
                    .padding(.top)
                
                HStack(spacing: 20) {
                    StatView(label: "Movimentos", value: "\(gameViewModel.moves)")
                    StatView(label: "Pares", value: "\(gameViewModel.pairsFound)/8")
                    StatView(label: "Pontuação", value: "\(gameViewModel.score)")
                }
                .padding(.horizontal)
                
                ScrollView {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 4), spacing: 8) {
                        ForEach(gameViewModel.cards, id: \.id) { card in
                            MemoryCardView(card: card) {
                                gameViewModel.flipCard(cardId: Int32(card.id))
                            }
                        }
                    }
                    .padding()
                }
                
                Button(action: {
                    gameViewModel.showResetAlert = true
                }) {
                    Text("Novo Jogo")
                        .font(.headline)
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.blue)
                        .cornerRadius(12)
                }
                .padding(.horizontal)
                .padding(.bottom)
            }
            .navigationBarHidden(true)
            .alert("Congratulations!", isPresented: $gameViewModel.isGameComplete) {
                Button("Jogar Novamente") {
                    gameViewModel.startNewGame()
                }
            } message: {
                Text("Você completou o jogo!\nMovimentos: \(gameViewModel.moves)\nPontuação: \(gameViewModel.score)")
            }
            .alert("Novo Jogo", isPresented: $gameViewModel.showResetAlert) {
                Button("Cancelar", role: .cancel) { }
                Button("Sim") {
                    gameViewModel.startNewGame()
                }
            } message: {
                Text("Deseja iniciar um novo jogo?")
            }
        }
    }
}

struct StatView: View {
    let label: String
    let value: String
    
    var body: some View {
        VStack(spacing: 4) {
            Text(label)
                .font(.caption)
                .foregroundColor(.secondary)
            Text(value)
                .font(.title2)
                .fontWeight(.bold)
                .foregroundColor(.primary)
        }
        .frame(maxWidth: .infinity)
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
}

struct MemoryCardView: View {
    let card: SwiftMemoryCard
    let onTap: () -> Void
    
    @State private var rotation: Double = 0
    
    var body: some View {
        Button(action: {
            if !card.isMatched && !card.isFlipped {
                withAnimation(.easeInOut(duration: 0.3)) {
                    rotation = card.isFlipped ? 0 : 180
                }
                onTap()
            }
        }) {
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(card.isMatched ? Color.green.opacity(0.3) : 
                          card.isFlipped ? Color.blue.opacity(0.3) : Color.blue)
                    .frame(width: 70, height: 70)
                
                if card.isFlipped || card.isMatched {
                    Text("\(card.value)")
                        .font(.title)
                        .fontWeight(.bold)
                        .foregroundColor(.primary)
                } else {
                    Text("?")
                        .font(.title)
                        .fontWeight(.bold)
                        .foregroundColor(.white)
                }
            }
        }
        .disabled(card.isMatched || card.isFlipped)
        .rotation3DEffect(
            .degrees(rotation),
            axis: (x: 0, y: 1, z: 0)
        )
        .onChange(of: card.isFlipped) { newValue in
            withAnimation(.easeInOut(duration: 0.3)) {
                rotation = newValue ? 180 : 0
            }
        }
    }
}

// Swift wrapper para MemoryCard do Kotlin
struct SwiftMemoryCard: Identifiable {
    let id: Int32
    let value: Int32
    var isFlipped: Bool
    var isMatched: Bool
}

class MemoryGameViewModel: ObservableObject {
    private var game: MemoryGame
    @Published var cards: [SwiftMemoryCard] = []
    @Published var moves: Int32 = 0
    @Published var pairsFound: Int32 = 0
    @Published var isGameComplete: Bool = false
    @Published var showResetAlert: Bool = false
    
    var score: Int32 {
        Int32(game.getScore())
    }
    
    init() {
        game = MemoryGame()
        updateState()
    }
    
    func startNewGame() {
        game.startNewGame()
        updateState()
    }
    
    func flipCard(cardId: Int32) {
        game.flipCard(cardId: cardId)
        updateState()
        
        // Se há 2 cartas viradas, aguarda antes de resetar
        let state = game.getState()
        if Int(state.flippedCards.size) == 2 {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
                self.game.resetFlippedCards()
                self.updateState()
            }
        }
    }
    
    private func updateState() {
        let state = game.getState()
        cards = (0..<Int(state.cards.size)).compactMap { index in
            guard let card = state.cards.get(index: Int32(index)) else { return nil }
            return SwiftMemoryCard(
                id: Int32(card.id),
                value: Int32(card.value),
                isFlipped: card.isFlipped,
                isMatched: card.isMatched
            )
        }
        moves = Int32(state.moves)
        pairsFound = Int32(state.pairsFound)
        isGameComplete = state.isGameComplete
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
