package com.eyalkalmanovich.hw2

import com.eyalkalmanovich.hw2.logic.GameManager
import com.eyalkalmanovich.hw2.logic.GameManager.StepResult
import com.eyalkalmanovich.hw2.model.Cell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameManagerTest {

    private fun GameManager.putAboveCar(cell: Cell) {
        road[rows - 2].fill(Cell.EMPTY)
        road[rows - 2][carLane] = cell
    }

    @Test
    fun carStaysInsideTheFiveLanes() {
        val game = GameManager()
        repeat(10) { game.moveLeft() }
        assertEquals(0, game.carLane)
        repeat(10) { game.moveRight() }
        assertEquals(4, game.carLane)
    }

    @Test
    fun coinAddsTenToTheScore() {
        val game = GameManager()
        game.putAboveCar(Cell.COIN)
        assertEquals(StepResult.COIN, game.tick())
        assertEquals(1, game.coins)
        assertEquals(1 + 10, game.score)
    }

    @Test
    fun movingSidewaysIntoARockIsACrash() {
        val game = GameManager()
        game.road[game.rows - 1][game.carLane - 1] = Cell.ROCK
        assertEquals(StepResult.CRASH, game.moveLeft())
        assertEquals(2, game.lives)
    }

    @Test
    fun threeCrashesEndTheGameAndNothingMovesAfter() {
        val game = GameManager()
        val results = List(3) {
            game.putAboveCar(Cell.ROCK)
            game.tick()
        }
        assertEquals(listOf(StepResult.CRASH, StepResult.CRASH, StepResult.GAME_OVER), results)
        assertTrue(game.isGameOver)
        assertEquals(StepResult.NONE, game.tick())
        assertEquals(3, game.distance)
    }

    @Test
    fun thereIsAlwaysAWayThrough() {
        val game = GameManager(random = Random(1))
        repeat(2000) {
            game.putAboveCar(Cell.EMPTY)
            game.tick()
            assertTrue(game.road[0].count { it == Cell.ROCK } <= 2)
            assertTrue(game.road[0].none { it == Cell.ROCK } || game.road[1].none { it == Cell.ROCK })
        }
    }
}
