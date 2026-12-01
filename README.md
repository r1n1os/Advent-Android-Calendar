<p align="center">
  <img src="example/app_icon.png" alt="Droid Advent app icon" width="120">
</p>

# Droid Advent

A fun, Claude-made Android advent calendar built with Jetpack Compose. Open one door a day from 1 to 24 December and reveal a Christmas-themed Android figure. Every figure you open is added to a collection you can browse.

![Droid Advent preview](example/preview.gif)

_The animation is an illustrative mockup of the app_

## Features

- **24 doors.** Each one swings open with a 3D animation when you tap it.
- **Daily unlock.** A door can be opened from its own day onward during December. Doors you can open pulse with a gold border. Doors for later days are dimmed and locked.
- **24 collectible figures.** Santa, Elf, Rudolph, Snow Droid, Gingerbread, Angel, Nutcracker and more. They are drawn in code with Compose Canvas, so there are no image files.
- **Collection tab.** Figures you have found are shown in colour and open in a larger view when tapped. The rest appear as silhouettes.
- **Saved progress.** Opened doors are stored on the device.
- **Preview mode.** A switch in the header unlocks every door so you can try the app outside December. A Reset button clears your progress.

## Tech stack

- Kotlin
- Jetpack Compose with Material 3
- No third-party libraries
- Min SDK 26 (Android 8.0), target SDK 34

## Getting started

1. Clone the repository.
2. Open the project folder in Android Studio (Koala or newer).
3. Let Gradle sync.
4. Run the `app` configuration on a device or emulator.

Outside December every door is locked. Turn on **Preview all** at the top right to unlock them.

## Project structure

```
app/src/main/java/com/r1n1os/adventandroidcalendar/
├── MainActivity.kt    Entry point and theme
├── Screens.kt         Calendar, door animation, reveal dialog, collection, snow
├── Droids.kt          Figure data and Canvas drawing code
└── AdventStore.kt     Saved progress and unlock rules
```

## How it works

- **Unlocking** is handled by `AdventStore.isUnlocked(day)`. It returns true when the current month is December and the day of the month is at least the door number, or when preview mode is on.
- **Figures** are described by the `Droid` data class: a name, a short line of text, a body colour (`Tone`) and a list of accessories (`Acc`). `DroidArt` draws the robot on a 100 x 100 canvas and then paints each accessory in a fixed order.
- **Progress** is saved in `SharedPreferences` as a set of opened door numbers.

## Customising

**Add or change a figure.** Edit the `droids` list in `Droids.kt`:

```kotlin
Droid(25, "Your Droid", "A short line.", Tone.GREEN, listOf(Acc.SANTA_HAT, Acc.BEARD))
```

**Add a new accessory.** Add a value to the `Acc` enum, placed in the order you want it drawn, then add a matching branch in `drawAcc`.

**Change the dates.** Edit `AdventStore.isUnlocked`.

## Roadmap ideas

- Custom launcher icon
- Sound effect when a door opens
- Daily reminder notification
- Share a figure as an image
- Accessibility labels and a light theme

