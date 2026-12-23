package com.eyalkalmanovich.hw2.model

/** The three options in the menu. */
enum class GameMode(val startSpeed: Speed, val usesSensors: Boolean) {
    BUTTONS_SLOW(Speed.SLOW, false),
    BUTTONS_FAST(Speed.FAST, false),
    SENSORS(Speed.NORMAL, true);

    companion object {
        fun fromName(name: String?): GameMode = entries.find { it.name == name } ?: BUTTONS_SLOW
    }
}
