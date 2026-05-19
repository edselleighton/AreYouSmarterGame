# Are You Smarter Game

A simple Java Swing game project.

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
