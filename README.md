# Jogo da Memória - Kotlin Multiplatform

Um jogo da memória completo desenvolvido com Kotlin Multiplatform (KMP), compartilhando a lógica de negócio entre Android e iOS.

## 🎮 Sobre o Jogo

Este é um jogo da memória clássico onde o objetivo é encontrar todos os pares de cartas. O jogo possui:
- Grid 4x4 com 16 cartas (8 pares)
- Sistema de pontuação baseado em movimentos e pares encontrados
- Contador de movimentos
- Interface moderna e responsiva

## 🏗️ Arquitetura

O projeto utiliza Kotlin Multiplatform para compartilhar a lógica de negócio entre as plataformas:

### Lógica Compartilhada (`/shared`)
- **MemoryCard.kt**: Modelo de dados para as cartas
- **GameState.kt**: Estado do jogo
- **MemoryGame.kt**: Lógica principal do jogo (virar cartas, verificar pares, pontuação)

### Android (`/composeApp`)
- UI desenvolvida com **Compose Multiplatform**
- Interface moderna com Material Design 3
- Animações suaves para virar as cartas

### iOS (`/iosApp`)
- UI desenvolvida com **SwiftUI**
- Design nativo iOS
- Integração com o framework Shared do Kotlin

## 🚀 Como Executar

### Android

Para compilar e executar a versão de desenvolvimento do app Android:

**macOS/Linux:**
```shell
./gradlew :composeApp:assembleDebug
```

**Windows:**
```shell
.\gradlew.bat :composeApp:assembleDebug
```

Ou use a configuração de execução no IDE.

### iOS

Para compilar e executar o app iOS:

1. Abra o diretório `/iosApp` no Xcode
2. Selecione um simulador ou dispositivo
3. Execute o projeto (⌘R)

Ou use a configuração de execução no IDE.

## 📁 Estrutura do Projeto

```
memoryGame/
├── shared/                    # Lógica compartilhada
│   └── src/commonMain/kotlin/
│       ├── MemoryCard.kt      # Modelo de carta
│       ├── GameState.kt       # Estado do jogo
│       └── MemoryGame.kt      # Lógica do jogo
├── composeApp/                # App Android
│   └── src/commonMain/kotlin/
│       └── MemoryGameScreen.kt # UI Android (Compose)
└── iosApp/                    # App iOS
    └── iosApp/
        └── ContentView.swift  # UI iOS (SwiftUI)
```

## 🎯 Funcionalidades

- ✅ Grid 4x4 com 16 cartas
- ✅ Sistema de pontuação
- ✅ Contador de movimentos
- ✅ Detecção de pares
- ✅ Animações de transição
- ✅ Diálogo de vitória
- ✅ Botão para novo jogo
- ✅ Lógica compartilhada entre Android e iOS

## 🛠️ Tecnologias

- **Kotlin Multiplatform**: Compartilhamento de código entre plataformas
- **Compose Multiplatform**: UI declarativa para Android
- **SwiftUI**: Framework de UI nativo do iOS
- **Material Design 3**: Design system para Android

## 📝 Notas

- A lógica do jogo está completamente compartilhada entre as plataformas
- Cada plataforma tem sua própria implementação de UI (Compose para Android, SwiftUI para iOS)
- O framework Shared é compilado como um framework estático para iOS

---

Aprenda mais sobre [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
