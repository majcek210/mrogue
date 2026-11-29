# mrogue

A simple roguelike game for the terminal, made with Java (:

You're the `@`. You walk through rooms, shoot enemies and try to get as many points as you can before you die. Rooms get generated as you walk into them, so every run is a bit different.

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

Only works on Windows for now xd

    git clone https://github.com/majcek210/mrogue
    cd mrogue
    ./dev.ps1

Run it in a real terminal (Windows Terminal or the VS Code terminal). It doesn't work in the IDE's Run/Output panel because that can't read single key presses.

## AI usage

AI was used to find bugs and help with some parts of the code, like the bullets and enemies. I went through the code myself and fixed bugs on my own where I could. The build script was written by AI.

## Note for reviewers

The comments in the code are for me so I understand my own code better, they're not a sign of AI code.