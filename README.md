# TIC TAC TOE 3D DELUXE — v2.0
[![Download Windows x64](https://img.shields.io/badge/DOWNLOAD-WINDOWS%20X64-0078D4?style=for-the-badge&logo=windows&logoColor=white)](https://github.com/xristoskantoutsis-glitch/TicTacToe3D-Deluxe/releases/download/v2.0/TicTacToe3D.sfx.exe)
## Project Overview

Tic Tac Toe 3D Deluxe is an enhanced desktop implementation of the classic 3×3 Tic Tac Toe game, developed in Java 21 using JavaFX.

The application combines interactive 3D graphics, artificial intelligence, multiple difficulty levels, sound effects, background music, customizable audio settings and match score tracking.

## Key Features

- Interactive 3D game board
- Perspective camera and dynamic board rotation
- Zoom in and zoom out
- 3D lighting and materials
- Local two-player multiplayer
- Single-player mode against the CPU
- Three AI difficulty levels
- Minimax-based decision-making
- Automatic win and draw detection
- Winning tile highlighting
- Match score tracking
- Sound effects and optional background music
- Volume control and mute functionality
- Keyboard shortcuts
- Custom CSS styling
- Standalone Windows executable
- Cross-platform source-code execution through Maven

## Technologies Used

- Java 21
- JavaFX 21.0.6
- Apache Maven
- JavaFX CSS
- JavaFX AudioClip
- Minimax Algorithm
- WAV Audio Resources
- Java Application Packaging (jpackage)
- WinRAR Self-Extracting Archive

## Game Modes

Local Multiplayer

Two players compete on the same computer, alternating between X and O.

Player vs CPU

The human player controls X, while the computer controls O.

## AI Difficulty Levels

- Easy: Random selection of available tiles.
- Normal: 35% probability of a random move and 65% probability of a Minimax-based move.
- Expert: Full Minimax-based decision-making.

The CPU uses a short delay before performing its move to provide a more natural gameplay experience.

## Running the Application

### Option 1 — Standalone Windows Application

Run TicTacToe3D.sfx.exe to extract and launch the packaged application.

The package includes the Java runtime and required JavaFX libraries. A separate installation of Java or Maven is not required.

Designed for compatible 64-bit Windows systems.

### Option 2 — Run from Source Code

Recommended requirements:

- JDK 21
- Apache Maven 3.9 or later
- A graphics environment supporting JavaFX 3D
- Internet access for downloading missing Maven dependencies

Open pom.xml as a Maven project in IntelliJ IDEA or execute the following command from the project directory:

    mvn clean javafx:run

### Option 3 — Launch Scripts

Windows:

    run-windows.bat

Linux / macOS:

    sh run.sh

Java and Maven must be installed and correctly configured when using the source-code launch scripts.

## Game Controls

- Mouse Click: Place X or O on an available tile.
- Mouse Drag: Rotate the 3D board.
- Mouse Scroll: Zoom in or out.
- N: Start a new round.
- R: Reset the camera.
- M: Mute or unmute audio.

## Score Management

New Round clears the game board while preserving the current match scores.

Reset Score clears the scores and starts a new round.

Changing the game mode resets the match scores.

Scores are maintained during the current application session.

## Audio System

Six WAV audio resources are included:

- click.wav
- move_x.wav
- move_o.wav
- win.wav
- draw.wav
- music.wav

Background music is optional and disabled by default.

Volume and mute controls manage the audio experience. Audio playback depends on the platform's JavaFX media support.

No external audio downloads are required.

## Project Structure

- src/main/java/gr/game/ — Java source code
- src/main/resources/audio/ — Audio resources
- src/main/resources/style.css — Interface styling
- pom.xml — Maven configuration and dependencies
- README.txt — Project documentation
- run.sh — Linux/macOS launch script
- run-windows.bat — Windows launch script
- TicTacToe3D.sfx.exe — Standalone Windows application package

## Language

The application interface, menus, messages and documentation are in English.

## Additional Notes

The game uses a traditional nine-tile Tic Tac Toe board rendered in an interactive three-dimensional environment.

Internet access is not required for normal gameplay.

Online multiplayer is not supported in this version.

## Version

Tic Tac Toe 3D Deluxe — Version 2.0

## System Architecture

![Tic Tac Toe 3D Deluxe Architecture](docs/architecture.png)

The application combines JavaFX 3D rendering,
game logic, Minimax AI, score management,
audio resources and Maven-based dependency management.
