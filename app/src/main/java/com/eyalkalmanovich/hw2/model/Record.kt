package com.eyalkalmanovich.hw2.model

/** One row in the high scores table. The location is null when it wasn't available. */
data class Record(
    val score: Int,
    val distance: Int,
    val coins: Int,
    val time: Long,
    val latitude: Double?,
    val longitude: Double?
) {
    val hasLocation: Boolean
        get() = latitude != null && longitude != null
}
