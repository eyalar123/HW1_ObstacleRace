package com.eyalkalmanovich.hw2

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.eyalkalmanovich.hw2.model.GameMode
import com.eyalkalmanovich.hw2.utilities.Constants
import com.eyalkalmanovich.hw2.utilities.LocationHelper
import com.eyalkalmanovich.hw2.utilities.SignalManager
import com.eyalkalmanovich.hw2.utilities.padForSystemBars
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton
    private lateinit var menu_BTN_fast: MaterialButton
    private lateinit var menu_BTN_sensors: MaterialButton
    private lateinit var menu_BTN_scores: MaterialButton

    // The game works without the permission too, the scores just won't have a location
    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        findViewById<View>(R.id.menu).padForSystemBars()
        SignalManager.getInstance(this) // loads the sounds before the first game

        findViews()
        initViews()

        if (savedInstanceState == null && !LocationHelper.hasPermission(this))
            locationPermission.launch(LocationHelper.PERMISSIONS)
    }

    private fun findViews() {
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensors = findViewById(R.id.menu_BTN_sensors)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { startGame(GameMode.BUTTONS_SLOW) }
        menu_BTN_fast.setOnClickListener { startGame(GameMode.BUTTONS_FAST) }
        menu_BTN_sensors.setOnClickListener {
            if (hasAccelerometer())
                startGame(GameMode.SENSORS)
            else
                SignalManager.getInstance(this).toast(getString(R.string.no_sensor_message))
        }
        menu_BTN_scores.setOnClickListener {
            startActivity(Intent(this, ScoresActivity::class.java))
        }
    }

    private fun hasAccelerometer(): Boolean {
        val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        return sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
    }

    private fun startGame(mode: GameMode) {
        startActivity(
            Intent(this, GameActivity::class.java)
                .putExtra(Constants.BundleKeys.GAME_MODE, mode.name)
        )
    }
}
