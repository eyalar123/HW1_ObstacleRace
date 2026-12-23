package com.eyalkalmanovich.hw2.logic

import com.eyalkalmanovich.hw2.model.Speed
import com.eyalkalmanovich.hw2.utilities.Constants.Tilt
import kotlin.math.abs
import kotlin.math.atan2

/**
 * Turns accelerometer readings into moves and speed. No Android classes, so it can be unit tested.
 *
 * Left / right: the X axis. Holding the tilt keeps moving one lane at a time.
 * Forward / back: the angle compared to how the phone was held when the game started.
 */
class TiltDetector {

    enum class Move { NONE, LEFT, RIGHT }

    var speed: Speed = Speed.NORMAL
        private set

    private var smooth: FloatArray? = null
    private var samples = 0
    private var angleSum = 0.0
    private var lastMove = Move.NONE
    private var lastMoveTime = 0L

    /** Forget the starting angle, the next readings set a new one. */
    fun reset() {
        smooth = null
        samples = 0
        angleSum = 0.0
        lastMove = Move.NONE
        speed = Speed.NORMAL
    }

    fun onReading(x: Float, y: Float, z: Float, timeMs: Long): Move {
        val s = smooth?.also {
            it[0] += Tilt.SMOOTHING * (x - it[0])
            it[1] += Tilt.SMOOTHING * (y - it[1])
            it[2] += Tilt.SMOOTHING * (z - it[2])
        } ?: floatArrayOf(x, y, z).also { smooth = it }

        updateSpeed(s[1], s[2])
        return detectMove(s[0], timeMs)
    }

    private fun updateSpeed(y: Float, z: Float) {
        // 90 = phone standing upright, 0 = lying flat with the screen up
        val angle = Math.toDegrees(atan2(y.toDouble(), z.toDouble()))
        if (samples < Tilt.CALIBRATION_SAMPLES) {
            samples++
            angleSum += angle
            return
        }
        val forward = angleSum / samples - angle
        speed = when {
            forward > Tilt.SPEED_ANGLE -> Speed.FAST
            forward < -Tilt.SPEED_ANGLE -> Speed.SLOW
            else -> Speed.NORMAL
        }
    }

    private fun detectMove(x: Float, timeMs: Long): Move {
        if (abs(x) < Tilt.RELEASE_THRESHOLD) lastMove = Move.NONE
        if (abs(x) < Tilt.MOVE_THRESHOLD) return Move.NONE

        // Left side down gives a positive X
        val move = if (x > 0) Move.LEFT else Move.RIGHT
        if (move == lastMove && timeMs - lastMoveTime < Tilt.REPEAT_DELAY_MS) return Move.NONE
        lastMove = move
        lastMoveTime = timeMs
        return move
    }
}
