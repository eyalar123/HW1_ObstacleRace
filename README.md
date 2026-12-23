# Obstacle Race 2 – HW2

**Author:** Eyal Kalmanovich

An obstacle-avoidance racing game for Android (Kotlin).
Drive on a five-lane road, avoid the rocks, collect coins and get into the top ten.
This is the continuation of HW1. The HW1 version is kept in the [`hw1` branch](https://github.com/eyalar123/HW1_ObstacleRace/tree/hw1), and its video is in [demo/gameplay.mp4](demo/gameplay.mp4).

## Demo video

[![Gameplay demo](demo/gameplay_hw2.gif)](demo/gameplay_hw2.mp4)

The preview above plays automatically, without sound. Full video with sound: [demo/gameplay_hw2.mp4](demo/gameplay_hw2.mp4).
It shows the high scores screen with the map, the menu, and a game in the fast buttons mode with coins and crashes.

| Menu | Buttons mode | Sensor mode | High scores |
|---|---|---|---|
| ![Menu](screenshots/menu.png) | ![Buttons mode](screenshots/buttons.png) | ![Sensor mode](screenshots/sensors.png) | ![High scores](screenshots/scores.png) |

_The high scores screenshot shows sample data._

## What's new since HW1
- App icon
- A wider road with five lanes, and a longer one with 12 rows
- Coins on the road
- Odometer (distance counter)
- Crash sound and coin sound, in addition to the Toast and the vibration
- Menu screen with three game modes:
  - Buttons – slow
  - Buttons – fast
  - Sensors – tilt the phone left / right to move
- **Bonus:** in sensor mode, tilt forward to speed up and back to slow down
- High scores screen: top ten table and a map

## How to play
- You have 3 lives. Every rock costs one, and the game ends when they run out.
- Score = distance in meters + 10 for every coin.
- In sensor mode, the angle you hold the phone at when the game starts is the "normal speed" angle.
  Keep the phone tilted to keep changing lanes.

## High scores
The screen has two separate fragments, the table and the map. Clicking a score moves the map to where it was achieved.
The location permission is optional: without it the game works as usual, and the score is saved without a location.

## Implementation notes
- No Canvas and no x/y position changes: the road is a grid of `ImageView`s sized with layout weights.
  Movement is shown by changing what each cell displays.
- `logic/GameManager.kt` – game rules: road matrix, lives, coins, odometer.
- `logic/TiltDetector.kt` – turns accelerometer readings into moves and speed.
- `utilities/SignalManager.kt` – Toast, vibration and sounds (`SoundPool`).
- `utilities/RecordsManager.kt` – saves the top ten as JSON in `SharedPreferences`.
- `utilities/LocationHelper.kt` – finds the location while the game is running.
- `ui/ScoresTableFragment.kt`, `ui/ScoresMapFragment.kt` – the two fragments. They communicate only through `ScoresActivity`.
- The map is OpenStreetMap, through the [osmdroid](https://github.com/osmdroid/osmdroid) library, so the project runs without an API key.
- Unit tests for the game rules and the tilt detection are in `app/src/test`.
