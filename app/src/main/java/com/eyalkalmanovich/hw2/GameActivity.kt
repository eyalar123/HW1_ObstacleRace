package com.eyalkalmanovich.hw2

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import com.eyalkalmanovich.hw2.logic.GameManager
import com.eyalkalmanovich.hw2.logic.GameManager.StepResult
import com.eyalkalmanovich.hw2.logic.TiltDetector
import com.eyalkalmanovich.hw2.model.Cell
import com.eyalkalmanovich.hw2.model.GameMode
import com.eyalkalmanovich.hw2.model.Record
import com.eyalkalmanovich.hw2.model.Speed
import com.eyalkalmanovich.hw2.utilities.Constants
import com.eyalkalmanovich.hw2.utilities.LocationHelper
import com.eyalkalmanovich.hw2.utilities.RecordsManager
import com.eyalkalmanovich.hw2.utilities.SignalManager
import com.eyalkalmanovich.hw2.utilities.padForSystemBars
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textview.MaterialTextView

class GameActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var gameMode: GameMode
    private lateinit var signalManager: SignalManager
    private lateinit var locationHelper: LocationHelper
    private lateinit var sensorManager: SensorManager
    private val gameManager = GameManager()
    private val tiltDetector = TiltDetector()

    private lateinit var game_LBL_distance: MaterialTextView
    private lateinit var game_LBL_coins: MaterialTextView
    private lateinit var game_LBL_speed: MaterialTextView
    private lateinit var game_IMG_hearts: Array<AppCompatImageView>
    private lateinit var game_LAY_grid: LinearLayout
    private lateinit var game_FAB_left: FloatingActionButton
    private lateinit var game_FAB_right: FloatingActionButton

    /** game_IMG_cells[row][lane] - a rock, a coin or nothing */
    private lateinit var game_IMG_cells: Array<Array<AppCompatImageView>>
    private lateinit var game_IMG_cars: Array<AppCompatImageView>

    /** The dashes between the lanes, one list for each row */
    private lateinit var game_VIEW_dashes: Array<List<View>>

    private val speed: Speed
        get() = if (gameMode.usesSensors) tiltDetector.speed else gameMode.startSpeed

    private val handler = Handler(Looper.getMainLooper())

    private val gameLoop = object : Runnable {
        override fun run() {
            handleResult(gameManager.tick())
            if (!gameManager.isGameOver)
                handler.postDelayed(this, speed.tickDelayMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)
        findViewById<View>(R.id.game).padForSystemBars()
        // In sensor mode nobody touches the screen, don't let it turn off
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        gameMode = GameMode.fromName(intent.getStringExtra(Constants.BundleKeys.GAME_MODE))
        signalManager = SignalManager.getInstance(this)
        locationHelper = LocationHelper(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        findViews()
        buildGrid()
        initViews()
        refreshUI()
    }

    override fun onResume() {
        super.onResume()
        locationHelper.start()
        if (gameMode.usesSensors) {
            tiltDetector.reset()
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        handler.postDelayed(gameLoop, speed.tickDelayMs)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(gameLoop)
        sensorManager.unregisterListener(this)
        locationHelper.stop()
    }

    private fun findViews() {
        game_LBL_distance = findViewById(R.id.game_LBL_distance)
        game_LBL_coins = findViewById(R.id.game_LBL_coins)
        game_LBL_speed = findViewById(R.id.game_LBL_speed)
        game_IMG_hearts = arrayOf(
            findViewById(R.id.game_IMG_heart0),
            findViewById(R.id.game_IMG_heart1),
            findViewById(R.id.game_IMG_heart2)
        )
        game_LAY_grid = findViewById(R.id.game_LAY_grid)
        game_FAB_left = findViewById(R.id.game_FAB_left)
        game_FAB_right = findViewById(R.id.game_FAB_right)
    }

    private fun initViews() {
        val buttons = if (gameMode.usesSensors) View.GONE else View.VISIBLE
        game_FAB_left.visibility = buttons
        game_FAB_right.visibility = buttons
        game_FAB_left.setOnClickListener { handleResult(gameManager.moveLeft()) }
        game_FAB_right.setOnClickListener { handleResult(gameManager.moveRight()) }
    }

    /**
     * Builds a ROWS x LANES grid of ImageViews (weights, no Canvas).
     * Objects "move" by changing what each cell shows, not by changing x/y.
     */
    private fun buildGrid() {
        val padding = resources.getDimensionPixelSize(R.dimen.cell_padding)
        val lineWidth = resources.getDimensionPixelSize(R.dimen.lane_line_width)
        val match = FrameLayout.LayoutParams.MATCH_PARENT

        fun newImage() = AppCompatImageView(this).apply {
            setPadding(padding, padding, padding, padding)
            layoutParams = FrameLayout.LayoutParams(match, match)
        }

        val cars = ArrayList<AppCompatImageView>()
        val dashes = ArrayList<List<View>>()
        game_IMG_cells = Array(gameManager.rows) { row ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(match, 0, 1f)
            }
            game_LAY_grid.addView(rowLayout)

            val rowDashes = ArrayList<View>()
            dashes.add(rowDashes)
            Array(gameManager.lanes) { lane ->
                val cell = FrameLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, match, 1f)
                }
                rowLayout.addView(cell)

                if (lane > 0) {
                    val dash = View(this).apply {
                        setBackgroundResource(R.color.lane_line)
                        layoutParams = FrameLayout.LayoutParams(lineWidth, match, Gravity.START)
                    }
                    cell.addView(dash)
                    rowDashes.add(dash)
                }

                val image = newImage()
                cell.addView(image)

                if (row == gameManager.rows - 1) {
                    val car = newImage().apply { setImageResource(R.drawable.car) }
                    cell.addView(car)
                    cars.add(car)
                }
                image
            }
        }
        game_IMG_cars = cars.toTypedArray()
        game_VIEW_dashes = dashes.toTypedArray()
    }

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = event.values
        when (tiltDetector.onReading(x, y, z, SystemClock.elapsedRealtime())) {
            TiltDetector.Move.LEFT -> handleResult(gameManager.moveLeft())
            TiltDetector.Move.RIGHT -> handleResult(gameManager.moveRight())
            TiltDetector.Move.NONE -> Unit
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun handleResult(result: StepResult) {
        refreshUI()
        when (result) {
            StepResult.NONE -> Unit
            StepResult.COIN -> signalManager.playCoin()
            StepResult.CRASH -> {
                signalManager.playCrash()
                signalManager.vibrate()
                signalManager.toast(
                    resources.getQuantityString(R.plurals.crash_message, gameManager.lives, gameManager.lives)
                )
            }
            StepResult.GAME_OVER -> {
                signalManager.playCrash()
                signalManager.vibrate(Constants.Signals.GAME_OVER_VIBRATION_MS)
                signalManager.toast(getString(R.string.game_over_message, gameManager.score))
                saveAndShowScores()
            }
        }
    }

    private fun saveAndShowScores() {
        val location = locationHelper.location
        val record = Record(
            score = gameManager.score,
            distance = gameManager.distance,
            coins = gameManager.coins,
            time = System.currentTimeMillis(),
            latitude = location?.latitude,
            longitude = location?.longitude
        )
        RecordsManager(this).add(record)

        startActivity(Intent(this, ScoresActivity::class.java).apply {
            putExtra(Constants.BundleKeys.GAME_MODE, gameMode.name)
            putExtra(Constants.BundleKeys.FINAL_SCORE, record.score)
            putExtra(Constants.BundleKeys.RECORD_TIME, record.time)
        })
        finish()
    }

    private fun refreshUI() {
        // road
        for (row in 0 until gameManager.rows) {
            for (lane in 0 until gameManager.lanes) {
                val image = game_IMG_cells[row][lane]
                when (gameManager.road[row][lane]) {
                    Cell.EMPTY -> image.setImageDrawable(null)
                    Cell.ROCK -> image.setImageResource(R.drawable.rock)
                    Cell.COIN -> image.setImageResource(R.drawable.coin)
                }
            }
            // every second row has dashes, and they move together with the road
            val showDash = (row + gameManager.distance) % 2 == 0
            game_VIEW_dashes[row].forEach {
                it.visibility = if (showDash) View.VISIBLE else View.INVISIBLE
            }
        }

        // car
        game_IMG_cars.forEachIndexed { lane, car ->
            car.visibility = if (lane == gameManager.carLane) View.VISIBLE else View.INVISIBLE
        }

        // hearts
        game_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.lives) View.VISIBLE else View.INVISIBLE
        }

        // counters
        game_LBL_distance.text = getString(R.string.distance_format, gameManager.distance)
        game_LBL_coins.text = gameManager.coins.toString()
        game_LBL_speed.setText(
            when (speed) {
                Speed.SLOW -> R.string.speed_slow
                Speed.NORMAL -> R.string.speed_normal
                Speed.FAST -> R.string.speed_fast
            }
        )
    }
}
