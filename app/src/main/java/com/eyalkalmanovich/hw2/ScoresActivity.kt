package com.eyalkalmanovich.hw2

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.eyalkalmanovich.hw2.model.Record
import com.eyalkalmanovich.hw2.ui.ScoresMapFragment
import com.eyalkalmanovich.hw2.ui.ScoresTableFragment
import com.eyalkalmanovich.hw2.utilities.Constants
import com.eyalkalmanovich.hw2.utilities.RecordsManager
import com.eyalkalmanovich.hw2.utilities.padForSystemBars
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView

/**
 * Hosts two fragments: the top ten table and the map.
 * The fragments don't know each other, a click on a score goes through this activity to the map.
 */
class ScoresActivity : AppCompatActivity() {

    private lateinit var records: List<Record>
    private lateinit var tableFragment: ScoresTableFragment
    private lateinit var mapFragment: ScoresMapFragment
    private var selectedTime = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_scores)
        findViewById<View>(R.id.scores).padForSystemBars()

        records = RecordsManager(this).getRecords()
        tableFragment = supportFragmentManager.findFragmentById(R.id.scores_FRG_table) as ScoresTableFragment
        mapFragment = supportFragmentManager.findFragmentById(R.id.scores_FRG_map) as ScoresMapFragment

        tableFragment.setRecords(records)
        mapFragment.setRecords(records)
        tableFragment.onRecordClicked = { select(it) }

        initTitle()
        initButtons()

        // After a game the new score is selected, after a recreation the last clicked one
        val time = savedInstanceState?.getLong(Constants.BundleKeys.SELECTED_TIME)
            ?: intent.getLongExtra(Constants.BundleKeys.RECORD_TIME, -1)
        records.find { it.time == time }?.let { select(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(Constants.BundleKeys.SELECTED_TIME, selectedTime)
    }

    private fun select(record: Record) {
        selectedTime = record.time
        tableFragment.highlight(record)
        mapFragment.showRecord(record)
    }

    private fun initTitle() {
        if (!intent.hasExtra(Constants.BundleKeys.FINAL_SCORE)) return
        val score = intent.getIntExtra(Constants.BundleKeys.FINAL_SCORE, 0)
        val recordTime = intent.getLongExtra(Constants.BundleKeys.RECORD_TIME, -1)
        val place = records.indexOfFirst { it.time == recordTime } + 1
        findViewById<MaterialTextView>(R.id.scores_LBL_title).text =
            if (place > 0) getString(R.string.scores_new_record, score, place)
            else getString(R.string.scores_not_in_table, score)
    }

    private fun initButtons() {
        findViewById<MaterialButton>(R.id.scores_BTN_menu).setOnClickListener { finish() }

        val playAgain = findViewById<MaterialButton>(R.id.scores_BTN_again)
        val mode = intent.getStringExtra(Constants.BundleKeys.GAME_MODE)
        playAgain.visibility = if (mode == null) View.GONE else View.VISIBLE
        playAgain.setOnClickListener {
            startActivity(
                Intent(this, GameActivity::class.java)
                    .putExtra(Constants.BundleKeys.GAME_MODE, mode)
            )
            finish()
        }
    }
}
