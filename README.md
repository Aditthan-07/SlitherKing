# SlitherKing

An arcade-style Snake game built with Java Swing featuring dynamic gameplay mechanics, special power-ups, obstacle avoidance, and persistent scoring.

---

## Overview

**SlitherKing** is a modern take on the classic Snake arcade experience. Developed in Java utilizing the Swing framework, it introduces interactive gameplay elements including moving obstacles, time-sensitive food items, responsive level scaling, and dual input support featuring both traditional keyboard navigation and on-screen virtual joysticks.

---

## Features

- **Dynamic Level Progression**: Game speed dynamically accelerates as your score increases (every 50 points), providing an escalating challenge.
- **Special Consumables & Power-ups**: Various food types spawn with unique effects, ranging from speed boosts to score reductions and rare golden stars.
- **Hazardous Obstacles**: Procedurally generated arena obstacles with timed lifecycles test agility and reflexes.
- **Dual Control Scheme**: Full support for both keyboard inputs (Arrow keys / WASD) and on-screen touch/mouse virtual joysticks.
- **Visual Polish & HUD**: Clean gradient backdrops, glowing food markers, custom snake rendering, and real-time statistics overlay.
- **Persistent High Scores**: High scores are automatically saved between sessions via the Java Preferences API.

---

## Controls & Input

SlitherKing supports two intuitive input methods:

### Keyboard Controls

| Key | Action |
|:---|:---|
| **Arrow Keys** or **W, A, S, D** | Steer snake (Up, Down, Left, Right) |
| **P** | Pause / Resume game |
| **R** | Restart game (Game Over screen) |
| **Enter** | Start game (Title screen) |

### Virtual Joystick (Mouse / Touch)

- **Left Joystick** (Bottom-Left): Steer Up / Down
- **Right Joystick** (Bottom-Right): Steer Left / Right

---

## Consumables & Food Types

Each consumable item alters gameplay dynamics differently:

| Item | Indicator | Points | Effect |
|:---|:---:|:---:|:---|
| **Standard Food** | 🔴 Red | `+10` | Standard point reward and snake growth |
| **Speed Boost** | 🔵 Cyan | `+20` | Grants a temporary speed increase for 5 seconds |
| **Poison Food** | 🟢 Green | `-20` | Deducts score and shrinks the snake by 2 segments |
| **Golden Star** | ⭐ Gold | `+50` | Rare high-value bonus item spawning once per level |

---

## Setup & Running

### Prerequisites

- **Java Development Kit (JDK) 11** or higher ([Download JDK](https://adoptium.net))

### Quick Start (Terminal)

Compile and launch the game directly from the command line:

```bash
# Compile source files
javac *.java

# Launch the game
java SlitherKing
```

### Running in VS Code

1. Install the **Extension Pack for Java** in VS Code.
2. Open the project folder in VS Code.
3. Open `SlitherKing.java` and click **Run** or press **F5**.
