# Are You Smarter Game

A simple Java Swing school-demo game.

## Playable V1 Flow

1. Start from the main menu.
2. Enter a player name. Blank names use `Player`.
3. Pick a helper, pick a category, answer questions, and use lifelines.
4. The result screen saves the final score to `assets/highscores.json`.
5. High scores show the top 10 saved scores.

## Run From Source

```powershell
javac -cp ".;lib/gson-2.13.2.jar" -d out src\main\Game.java src\core\*.java src\player\*.java src\ui\*.java src\utils\*.java
java -cp "out;lib\gson-2.13.2.jar" main.Game
```

## Build A Runnable Jar

```powershell
.\scripts\build-jar.ps1
java -jar dist\AreYouSmarterGame.jar
```

The build script copies `assets` and `lib` into `dist`, so the jar can run from the terminal with the copied runtime files beside it.
