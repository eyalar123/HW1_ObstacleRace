package com.eyalkalmanovich.hw2.utilities

import android.content.Context
import com.eyalkalmanovich.hw2.model.Record
import org.json.JSONArray
import org.json.JSONObject

/** Saves the ten best scores as JSON in SharedPreferences. */
class RecordsManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(Constants.Records.PREFS_NAME, Context.MODE_PRIVATE)

    /** Best score first. */
    fun getRecords(): List<Record> {
        val array = JSONArray(prefs.getString(Constants.Records.PREFS_KEY, "[]"))
        return List(array.length()) { fromJson(array.getJSONObject(it)) }
    }

    /** Adds the record if it is good enough for the table. */
    fun add(record: Record) {
        val best = (getRecords() + record)
            .sortedWith(compareByDescending<Record> { it.score }.thenBy { it.time })
            .take(Constants.Records.MAX_RECORDS)
        val array = JSONArray()
        best.forEach { array.put(toJson(it)) }
        prefs.edit().putString(Constants.Records.PREFS_KEY, array.toString()).apply()
    }

    private fun toJson(record: Record) = JSONObject().apply {
        put("score", record.score)
        put("distance", record.distance)
        put("coins", record.coins)
        put("time", record.time)
        if (record.hasLocation) {
            put("latitude", record.latitude)
            put("longitude", record.longitude)
        }
    }

    private fun fromJson(json: JSONObject) = Record(
        score = json.getInt("score"),
        distance = json.getInt("distance"),
        coins = json.getInt("coins"),
        time = json.getLong("time"),
        latitude = if (json.has("latitude")) json.getDouble("latitude") else null,
        longitude = if (json.has("longitude")) json.getDouble("longitude") else null
    )
}
