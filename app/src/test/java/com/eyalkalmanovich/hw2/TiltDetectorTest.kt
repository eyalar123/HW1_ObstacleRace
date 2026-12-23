package com.eyalkalmanovich.hw2

import com.eyalkalmanovich.hw2.logic.TiltDetector
import com.eyalkalmanovich.hw2.logic.TiltDetector.Move
import com.eyalkalmanovich.hw2.model.Speed
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class TiltDetectorTest {

    private val detector = TiltDetector()
    private var time = 1000L

    /** Holds the phone still for [ms], 50 readings a second, and returns the moves. */
    private fun hold(angle: Double, x: Float = 0f, ms: Int = 1000): List<Move> {
        val rad = Math.toRadians(angle)
        return List(ms / 20) {
            time += 20
            detector.onReading(x, (9.8 * sin(rad)).toFloat(), (9.8 * cos(rad)).toFloat(), time)
        }.filter { it != Move.NONE }
    }

    @Test
    fun levelPhoneDoesNotMove() = assertEquals(emptyList<Move>(), hold(45.0))

    @Test
    fun shortTiltMovesOneLane() {
        hold(45.0)
        assertEquals(listOf(Move.RIGHT), hold(45.0, x = -5f, ms = 200))
        hold(45.0)
        assertEquals(listOf(Move.LEFT), hold(45.0, x = 5f, ms = 200))
    }

    @Test
    fun holdingTheTiltKeepsMoving() {
        hold(45.0)
        assertEquals(List(3) { Move.LEFT }, hold(45.0, x = 5f, ms = 1000))
    }

    @Test
    fun speedFollowsTheAngleFromTheStartingPosition() {
        for (start in listOf(20.0, 45.0, 80.0)) {
            detector.reset()
            hold(start)
            assertEquals(Speed.NORMAL, detector.speed)
            hold(start - 25)
            assertEquals(Speed.FAST, detector.speed)
            hold(start + 25)
            assertEquals(Speed.SLOW, detector.speed)
            hold(start)
            assertEquals(Speed.NORMAL, detector.speed)
        }
    }
}
