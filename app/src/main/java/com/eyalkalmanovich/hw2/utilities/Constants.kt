package com.eyalkalmanovich.hw2.utilities

object Constants {

    object GameLogic {
        const val ROWS = 12                // the last row is the car's row
        const val LANES = 5
        const val LIVES = 3
        const val COIN_SCORE = 10
        const val SECOND_ROCK_CHANCE = 0.4 // chance for two rocks in the same row
        const val COIN_CHANCE = 0.5
    }

    object Speed {
        const val SLOW_DELAY_MS = 600L
        const val NORMAL_DELAY_MS = 430L
        const val FAST_DELAY_MS = 280L
    }

    object Tilt {
        const val MOVE_THRESHOLD = 2.5f     // m/s^2 on the X axis, about 15 degrees
        const val RELEASE_THRESHOLD = 1.5f  // back to center
        const val REPEAT_DELAY_MS = 350L    // keep moving while the phone stays tilted
        const val SPEED_ANGLE = 12.0        // degrees forward / back from the starting angle
        const val SMOOTHING = 0.3f
        const val CALIBRATION_SAMPLES = 10
    }

    object Signals {
        const val VIBRATION_MS = 300L
        const val GAME_OVER_VIBRATION_MS = 900L
    }

    object Records {
        const val MAX_RECORDS = 10
        const val PREFS_NAME = "high_scores"
        const val PREFS_KEY = "records"
    }

    object Map {
        // Generic name for the tile server, without personal details
        const val USER_AGENT = "ObstacleRace-Android/1.0"
        const val RECORD_ZOOM = 16.0
        const val WORLD_ZOOM = 3.0
    }

    object BundleKeys {
        const val GAME_MODE = "GAME_MODE"
        const val FINAL_SCORE = "FINAL_SCORE"
        const val RECORD_TIME = "RECORD_TIME"
        const val SELECTED_TIME = "SELECTED_TIME"
    }
}
