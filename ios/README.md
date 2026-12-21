# Arrows for iPhone

Open `Arrows.xcodeproj`, select the Arrows scheme and an iPhone running iOS 17 or later, then press Run. For a physical device, choose your signing team and a unique bundle identifier. The project is checked in and has no external runtime dependencies. If you change the project structure, regenerate it with `xcodegen generate` in this folder.

- Arrows/Arrows.swift contains the menus, game session, saved progress and feedback.
- Arrows/Board.swift draws the paths and handles gestures and animation.
- Arrows/Puzzle.swift reads the boards and resolves moves.
- Arrows/Assets.xcassets/AppIcon.appiconset/Icon.png is the opaque 1024 × 1024 logo.

## Verification

Run Product → Test in Xcode on a simulator for the first-level UI test. The test uses separate progress storage. To check every board from the ios directory, run

```sh
check=$(mktemp -d)
cp Arrows/Levels.jsonl "$check/"
swiftc Arrows/Puzzle.swift Tests/main.swift -o "$check/check"
"$check/check"
```

## Level data

The bundled boards come from the Android generator. Each JSON line is a level. Pieces contain a color index, x and y direction, then row-major cell indices from tail to head. To refresh after generator changes, use the Kotlin JVM compiler and Java from the ios directory, then rerun verification.

```sh
src=../app/src/main/java/com/example/arrow
work=$(mktemp -d)
kotlinc "$src/Animals.kt" "$src/LevelGenerator.kt" Export.kt -include-runtime -d "$work/export.jar" &&
java -jar "$work/export.jar" > "$work/Levels.jsonl" &&
cp "$work/Levels.jsonl" Arrows/
```
