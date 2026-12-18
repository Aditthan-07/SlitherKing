# SlitherKing

[![CI](https://github.com/Aditthan-07/SlitherKing/actions/workflows/ci.yml/badge.svg)](https://github.com/Aditthan-07/SlitherKing/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

An arcade-style Snake game built in Java Swing featuring dynamic gameplay mechanics, special power-ups, obstacle avoidance, and persistent scoring.

---

## Overview

**SlitherKing** is an enhanced, modern adaptation of the classic Snake arcade game. Developed in Java using the Swing GUI toolkit, it incorporates engaging mechanics such as timed moving obstacles, distinct consumable food types with varying effects, progressive speed scaling, and dual control schemes supporting both keyboard controls and responsive on-screen virtual joysticks.

---

## Features

- **Dynamic Level Progression**: Game speed steadily increases as score milestones are reached (every 50 points), elevating challenge over time.
- **Diverse Consumables**: Spawns multiple food varieties with distinct visual cues, bonuses, point deductions, and temporary speed modifiers.
- **Procedural Obstacles**: Timed obstacles spawn across the arena, requiring agility and strategic path planning.
- **Dual Control Scheme**: Fluid gameplay via standard keyboard bindings (Arrow keys or WASD) alongside intuitive on-screen touch/mouse virtual joysticks.
- **Buffered Corner Turning**: Up to 2 rapid turn keys (`W`/`A`/`S`/`D` or Arrows) queue cleanly per tick without self-reversing or dropping inputs.
- **Difficulty Presets**: Select **Casual** (`1`), **Classic** (`2`), or **Blitz** (`3`) on the Title screen for distinct base tick speeds and minimum floor speeds.
- **Streak & Telemetry Tracking**: Tracks safe-food combo streaks (`xN` HUD badge and Game Over max streak) alongside session and persistent high scores.
- **State Management**: Full support for Title, Playing, Paused (`P` / `Esc`), and Game Over (`R` / `Space`) states with instant restart capabilities.
- **Persistent High Scores**: High scores are preserved across sessions automatically using the Java Preferences API.
- **Responsive Visuals & HUD**: Dynamic scaling to fit window and maximized displays, accented with gradient backgrounds, glowing collectibles, and a real-time HUD overlay.

---

## Controls & Input

SlitherKing accommodates both keyboard players and mouse/touch navigation:

### Keyboard

| Key | Action |
|:---|:---|
| **Arrow Keys** / **W, A, S, D** | Steer snake (Up, Down, Left, Right) |
| **P** / **Esc** | Pause / Resume game |
| **1** / **2** / **3** | Select Casual / Classic / Blitz difficulty (Title screen) |
| **R** / **Space** | Restart game (from Game Over screen) |
| **Enter** / **Space** | Start game (from Title screen) |

### Virtual Joysticks (Mouse / Touch)

- **Left Joystick** (Bottom-Left): Steer Up and Down
- **Right Joystick** (Bottom-Right): Steer Left and Right
- **On-Screen Buttons**: Interactive Title play button, Pause button, and Game Over restart trigger.

---

## Consumables & Gameplay Mechanics

Each consumable item introduces different strategic decisions during gameplay:

| Item | Color | Points | Mechanics & Effect |
|:---|:---:|:---:|:---|
| **Standard Food** | 🔴 Red | `+10` | Standard point award and adds 1 segment to the snake |
| **Speed Boost** | 🔵 Cyan | `+20` | Temporarily accelerates snake movement for 5 seconds |
| **Poison Apple** | 🟢 Green | `-20` | Penalizes score and shrinks the snake body by 2 segments |
| **Golden Star** | ⭐ Gold | `+50` | High-value special item that spawns once per level |

### Difficulty & Level Scaling

- **Speed Progression**: The base tick speed starts at `150 ms` and increases by `5 ms` with each new level attained (every `50 points`).
- **Speed Boost Stack**: Collecting cyan boost food grants an immediate temporary `50 ms` speed reduction (faster movement) for 5 seconds.
- **Obstacle Cycling**: Obstacles are refreshed on a timer, continuously altering navigable routes on the grid.

---

## Architecture & Project Structure

The project is structured with modular separation of responsibilities:

```
SlitherKing/
├── .github/workflows/
│   └── ci.yml                 # Automated Java compilation and headless test workflow
├── src/
│   ├── SlitherKing.java       # Application entry point and JFrame setup
│   ├── GamePanel.java         # Central game loop, event listeners, state machine, rendering engine
│   ├── Snake.java             # Snake segment queue, direction, growth, and collision logic
│   ├── FoodManager.java       # Food spawning, types, positions, and lifetime management
│   ├── ObstacleManager.java   # Procedural obstacle block placement and regeneration
│   ├── ScoreManager.java      # Score tracking, combo streaks, level calculations, and persistence
│   ├── Difficulty.java        # Speed and obstacle scaling presets (Casual, Classic, Blitz)
│   ├── GameConstants.java     # Central configuration for board dimensions, colors, speeds, and rules
│   ├── Direction.java         # Enum defining directional vectors (UP, DOWN, LEFT, RIGHT)
│   └── FoodType.java          # Enum defining collectible varieties (NORMAL, BONUS, POISON, STAR)
├── tests/
│   ├── SlitherKingTestSuite.java  # Headless test suite runner
│   ├── CoreLogicTest.java         # Unit tests for Direction, Snake, and ScoreManager
│   ├── ManagersTest.java          # Unit tests for FoodManager and ObstacleManager
│   └── TestAssert.java            # Lightweight assertion utilities
└── LICENSE                        # MIT License
```

### Key Technical Details

- **Game Engine**: Driven by Swing `Timer` loops handling tick updates, obstacle refreshes, and animated transitions at consistent intervals.
- **Persistence & Scoring**: High score data is managed via `java.util.prefs.Preferences` under user space, with overflow-safe clamping and streak tracking in `ScoreManager`.
- **Rendering**: Implemented through Java 2D graphics (`Graphics2D`) with anti-aliasing hints, custom geometric scaling, and gradient rendering.

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK) 11** or later ([Adoptium OpenJDK](https://adoptium.net/))

Verify your Java installation:
```bash
java -version
javac -version
```

### Build & Run from Command Line

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Aditthan-07/SlitherKing.git
   cd SlitherKing
   ```

2. **Compile the source files:**
   ```bash
   javac -d bin src/*.java
   ```

3. **Launch the game:**
   ```bash
   java -cp bin SlitherKing
   ```

### Run Headless Unit Tests

```bash
javac -d out src/*.java tests/*.java
java -cp out SlitherKingTestSuite
```

### Running with VS Code

1. Open the repository root directory in VS Code:
   ```bash
   code .
   ```
2. Ensure the **Extension Pack for Java** extension is installed.
3. Open `src/SlitherKing.java` and click **Run** (or press `F5`).

---

## Configuration & Tuning

All gameplay mechanics and visual parameters are centralized in `GameConstants.java`. You can easily adjust:

- **Grid Dimensions**: `GRID_SIZE`, `BORDER_MARGIN`, `MIN_GAP`
- **Speed & Timers**: `BASE_SPEED`, `MIN_SPEED`, `SPEED_STEP`, `FOOD_MOVE_INTERVAL`, `OBSTACLE_LIFETIME`
- **Scoring Values**: `SCORE_NORMAL`, `SCORE_BONUS`, `SCORE_STAR`, `SCORE_POISON`, `SCORE_PER_LEVEL`
- **Color Themes**: Background gradients, snake head/body/tail gradients, obstacle palettes, and HUD colors.

---

## Author

- **Aditthan** — [@Aditthan-07](https://github.com/Aditthan-07)

---

## License

This project is licensed under the [MIT License](LICENSE).
