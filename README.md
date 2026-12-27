# A Million-Bytes

A pixel-art quiz game about programming, inspired by *Are You Smarter Than a 5th Grader?* Answer 11 questions, get help from your classmates, and try to leave with 1,000,000.

![Preview of the game: picking a classmate, choosing a subject, answering a question and winning](docs/preview.gif)

## Play

You need [Java 17 or newer](https://adoptium.net).

**Download:** get the zip from [Releases](https://github.com/edselleighton/AreYouSmarterGame/releases), unzip it, and double-click `play.bat` on Windows. On Mac or Linux, run `java -jar AreYouSmarterGame.jar` in the unzipped folder.

**From source:**

```
git clone https://github.com/edselleighton/AreYouSmarterGame.git
cd AreYouSmarterGame
javac -encoding UTF-8 -d out -sourcepath src src/main/Game.java
java -cp out main.Game
```

The game opens full screen, and Esc quits.

## How to play

- Answer 10 questions and a final one. The prize grows from 1,000 to 1,000,000.
- Pick a subject for each question: History, Guess the Paradigm, True / False, Code Snippets or Random Choice. Each can be used twice.
- Pick a new classmate every 2 questions. Some are smarter than others, and it changes every game.
- A wrong answer ends the game and loses your winnings, so you can walk away with them from question 2 on.
- Your five best runs are saved under High Scores in the menu.

You have three lifelines, each good for one use, but not on the final question:

| Lifeline | What it does |
| --- | --- |
| Peek | Shows your classmate's answer, then you choose your own |
| Copy | Locks in your classmate's answer |
| Save | Forgives your first wrong answer automatically |

## Credits

Background music: [FesliyanStudios.com](https://www.FesliyanStudios.com). The menu plays "8 Bit Nostalgia" and a run plays "A Bit Of Hope".

## Project layout

| Folder | What is in it |
| --- | --- |
| `test` | Checks for the game, with how to run them |
| `src/core` | Game rules, questions and lifelines |
| `src/ui` | Screens, buttons and animations |
| `src/player` | The player |
| `src/Utils` | Sound, question loading and high scores |
| `assets` | Pictures, sounds and `questions.json` |

Built with Java Swing, with no extra libraries.
