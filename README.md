# Block Master

A classic block-stacking puzzle game for Android, built with Kotlin and modern Android architecture.

## Features

- **10x20 game board** with smooth 60 FPS rendering
- **7 tetromino types** (I, O, T, S, Z, J, L) with rotation and wall kicks
- **Ghost piece** preview showing where the current piece will land
- **Score system** with level progression
- **Speed increases** as you level up
- **Touch controls**: Left, Right, Rotate, Soft Drop, Hard Drop, Pause
- **Pause/Resume** functionality
- **Game Over** detection with restart option
- **Original graphics** - no copyrighted assets

## Architecture

- **Kotlin** - 100% Kotlin implementation
- **MVVM** - Clean separation between logic and UI
- **StateFlow** - Reactive state management
- **Coroutines** - Non-blocking game loop
- **Custom Views** - Hardware-accelerated Canvas rendering

## Project Structure

```
BlockMaster/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/blockmaster/game/
│       │   ├── BlockMasterApp.kt
│       │   ├── MainActivity.kt
│       │   ├── model/
│       │   │   ├── Board.kt
│       │   │   ├── GameState.kt
│       │   │   ├── Tetromino.kt
│       │   │   └── TetrominoType.kt
│       │   ├── view/
│       │   │   ├── GameView.kt
│       │   │   └── NextPieceView.kt
│       │   ├── viewmodel/
│       │   │   └── GameViewModel.kt
│       │   └── util/
│       │       └── ScoreCalculator.kt
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/colors.xml
│           ├── values/strings.xml
│           ├── values/themes.xml
│           └── drawable/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/
├── .github/workflows/android-build.yml
├── .gitignore
└── README.md
```

## Requirements

- Android Studio Ladybug (2024.2.1) or later
- JDK 17
- Android SDK 35
- Minimum device: Android 8.0 (API 26)

## Build Instructions

### Using Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/BlockMaster.git
   ```
2. Open the project in Android Studio
3. Wait for Gradle sync to complete
4. Click **Run** or press Shift+F10

### Using Command Line

```bash
# Clone the repository
git clone https://github.com/your-username/BlockMaster.git
cd BlockMaster

# Build debug APK
./gradlew assembleDebug

# The APK will be at:
# app/build/outputs/apk/debug/app-debug.apk
```

## CI/CD

This project includes a GitHub Actions workflow (`.github/workflows/android-build.yml`) that:

- Triggers on push to `main`, `master`, or `develop` branches
- Triggers on pull requests to `main` or `master`
- Builds both debug and release APKs
- Uploads APKs as build artifacts

## How to Play

1. **Left/Right Buttons** - Move the piece horizontally
2. **Rotate Button** - Rotate the piece clockwise
3. **Soft Drop (▼)** - Drop the piece one row at a time
4. **Hard Drop (⏬)** - Instantly drop the piece to the bottom
5. **Pause Button** - Pause/Resume the game

### Scoring

| Lines Cleared | Base Points |
|---------------|-------------|
| 1 (Single)    | 100         |
| 2 (Double)    | 300         |
| 3 (Triple)    | 500         |
| 4 (Tetris)    | 800         |

Points are multiplied by the current level. Each 10 lines cleared increases the level and game speed.

## License

This project is provided as-is for educational purposes. The game name "Block Master" and all graphics are original and not affiliated with any trademarked properties.
