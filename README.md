# SlitherKing

A polished Snake game built in Java using Swing.

## Project Structure

```
SlitherKing/
├── src/                  Java source files
│   ├── SlitherKing.java  Entry point
│   ├── GamePanel.java    Game loop, rendering, input
│   ├── Snake.java        Snake movement and body logic
│   ├── FoodManager.java  All food types and spawning
│   ├── ObstacleManager.java  Obstacle generation
│   ├── ScoreManager.java Scoring and persistent high score
│   ├── Direction.java    Enum for movement direction
│   ├── FoodType.java     Enum for food types
│   └── GameConstants.java  All tunable values in one place
├── bin/                  Compiled .class files (auto-generated)
└── .vscode/              VS Code configuration
```

## How to Set Up and Run in VS Code

### Step 1 — Install Java

You need JDK 11 or newer installed on your machine.

- Download from: https://adoptium.net
- Install it, then verify by opening a terminal and running:
  ```
  java -version
  ```
  You should see something like `openjdk version "21.x.x"`.

### Step 2 — Install VS Code Extensions

Open VS Code, go to the Extensions panel (Ctrl+Shift+X), and install:

- **Extension Pack for Java** (by Microsoft)

This single pack installs everything needed: the language server, debugger, and project manager.

### Step 3 — Open the Project

1. Open VS Code
2. Go to **File → Open Folder**
3. Select the `SlitherKing` folder (the one containing `src/` and `.vscode/`)
4. VS Code will automatically detect it as a Java project

### Step 4 — Run the Game

**Option A — Using the Run button (easiest):**
- Open `src/SlitherKing.java`
- Click the **Run** button that appears above the `main` method
- Or press **F5**

**Option B — Using the terminal:**
- Open the terminal in VS Code: **Terminal → New Terminal**
- Run these two commands:
  ```
  javac -d bin src/*.java
  java -cp bin SlitherKing
  ```
  The first command compiles all source files into `bin/`.
  The second command runs the game.

## Controls

| Key | Action |
|-----|--------|
| Arrow keys or WASD | Move snake |
| P | Pause / Resume |
| R | Restart (on Game Over screen) |
| Enter | Start game (on Title screen) |

Left joystick (bottom-left) → Up / Down  
Right joystick (bottom-right) → Left / Right

## Food Types

| Colour | Effect |
|--------|--------|
| 🔴 Red | +10 pts, normal food |
| 🔵 Cyan | +20 pts, speed boost for 5 seconds |
| 🟢 Green | -20 pts, shrinks snake by 2 |
| ⭐ Gold | +50 pts, spawns once per level |

## High Score

Your all-time best score is saved automatically using Java Preferences.
It persists between sessions without needing any extra files.
