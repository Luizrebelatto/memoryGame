# Memory Game - KMP

Developed with Kotlin Multiplataform, sharing same bussiness logic between android and ios

## Structure

```
memoryGame/
├── shared/                    
│   └── src/commonMain/kotlin/
│       ├── MemoryCard.kt      
│       ├── GameState.kt       
│       └── MemoryGame.kt      
├── composeApp/                
│   └── src/commonMain/kotlin/
│       └── MemoryGameScreen.kt 
└── iosApp/                    
    └── iosApp/
        └── ContentView.swift
```

## Techs

- **Kotlin Multiplatform**: Share code between platforms
- **Compose Multiplatform**: UI Android
- **SwiftUI**: UI Ios
- **Material Design 3**: Design system to Android
