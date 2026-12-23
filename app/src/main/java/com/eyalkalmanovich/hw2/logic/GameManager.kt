package com.eyalkalmanovich.hw2.logic

import com.eyalkalmanovich.hw2.model.Cell
import com.eyalkalmanovich.hw2.utilities.Constants
import kotlin.random.Random

/**
 * Pure game logic, no Android views here.
 * The road is a ROWS x LANES matrix of cells; the car lives in the last row.
 */
class GameManager(
    val rows: Int = Constants.GameLogic.ROWS,
    val lanes: Int = Constants.GameLogic.LANES,
    maxLives: Int = Constants.GameLogic.LIVES,
    private val random: Random = Random.Default
) {

    enum class StepResult { NONE, COIN, CRASH, GAME_OVER }

    val road: Array<Array<Cell>> = Array(rows) { Array(lanes) { Cell.EMPTY } }

    var carLane: Int = lanes / 2
        private set

    var lives: Int = maxLives
        private set

    /** The odometer: one meter for every row the car passed. */
    var distance: Int = 0
        private set

    var coins: Int = 0
        private set

    val score: Int
        get() = distance + coins * Constants.GameLogic.COIN_SCORE

    val isGameOver: Boolean
        get() = lives == 0

    fun moveLeft(): StepResult = moveTo(carLane - 1)

    fun moveRight(): StepResult = moveTo(carLane + 1)

    private fun moveTo(lane: Int): StepResult {
        if (isGameOver || lane !in 0 until lanes) return StepResult.NONE
        carLane = lane
        return checkCarCell()
    }

    /** One step of the road: everything moves down one row and a new row appears on top. */
    fun tick(): StepResult {
        if (isGameOver) return StepResult.NONE

        for (row in rows - 1 downTo 1)
            road[row - 1].copyInto(road[row])
        fillTopRow()

        distance++
        return checkCarCell()
    }

    /** Rocks and coins come in alternating rows, so there is always a way through. */
    private fun fillTopRow() {
        val top = road[0]
        top.fill(Cell.EMPTY)
        if (distance % 2 == 0) {
            top[random.nextInt(lanes)] = Cell.ROCK
            if (random.nextDouble() < Constants.GameLogic.SECOND_ROCK_CHANCE)
                top[random.nextInt(lanes)] = Cell.ROCK
        } else if (random.nextDouble() < Constants.GameLogic.COIN_CHANCE) {
            top[random.nextInt(lanes)] = Cell.COIN
        }
    }

    private fun checkCarCell(): StepResult {
        val carRow = road[rows - 1]
        val cell = carRow[carLane]
        carRow[carLane] = Cell.EMPTY // a coin is collected, a rock is destroyed
        return when (cell) {
            Cell.EMPTY -> StepResult.NONE
            Cell.COIN -> {
                coins++
                StepResult.COIN
            }
            Cell.ROCK -> {
                lives--
                if (isGameOver) StepResult.GAME_OVER else StepResult.CRASH
            }
        }
    }
}
