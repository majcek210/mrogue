# mrogue

A simple roguelike game for the terminal, made with Java (:

You're the `@`. You walk through rooms, shoot enemies and try to get as many points as you can before you die. Rooms get generated as you walk into them, so every run is a bit different.

## Download and run

Grab the latest version from the [Releases](https://github.com/majcek210/mrogue/releases) page. There are two options:

**Windows (no Java needed)**

1. Download `mrogue-windows.zip`
2. Unzip it
3. Open the `mrogue` folder and run `mrogue.exe`

Keep the whole folder together, the exe needs the other files next to it.

**Any OS (needs Java 17 or newer)**

1. Download `mrogue.jar`
2. Open a terminal in the folder where you saved it
3. Run:

        java -jar mrogue.jar

Either way, play it in a real terminal (Windows Terminal, PowerShell, cmd or the VS Code terminal). It doesn't work in an IDE's Run/Output panel because that can't read single key presses.

## Controls

- `W` `A` `S` `D` to move (tap, don't hold)
- `E` to shoot in the direction you last moved
- `Q` to quit

`@` is you, `E` is an enemy, `*` is a bullet, `#` is a wall and `|` / `-` are doors.

## How it plays

You start in an empty room. Every door takes you to a new room. Some of them have 1 to 3 enemies that walk toward you and hit you when they get close. You have 100 health. Shoot them first and you get points for every kill. When your health hits 0 it's game over.

## Why Java?

I'm learning Java and got the idea, why not make a simple game with it. I learned a bunch of Java stuff I didn't know yet and also how terminals work (raw mode, escape codes and stuff).

## Local development

The dev scripts only work on Windows for now xd. You need a JDK 17 or newer (I use 21).

    git clone https://github.com/majcek210/mrogue
    cd mrogue
    ./dev.ps1

To build the jar and the exe yourself:

    ./build.ps1

You'll find both in the `dist` folder. GitHub Actions also builds them on every push, and when I push a version tag (like `v1.0.0`) it makes a new release automatically.

## AI usage

AI was used to find bugs and help with some parts of the code, like the bullets and enemies. I went through the code myself and fixed bugs on my own where I could. Build script and build worflow were written by claude.

## Note for reviewers

The comments in the code are for me so I understand my own code better, they're not a sign of AI code.