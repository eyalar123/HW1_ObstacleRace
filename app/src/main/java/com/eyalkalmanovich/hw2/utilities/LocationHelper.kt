package com.eyalkalmanovich.hw2.utilities

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import android.os.CancellationSignal

/**
 * Finds the current location while the game is running, so it is ready when the score is saved.
 * Without a permission (or with location turned off) [location] simply stays null.
 */
class LocationHelper(private val context: Context) {

    companion object {
        val PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        fun hasPermission(context: Context): Boolean = PERMISSIONS.any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    var location: Location? = null
        private set

    private var cancellation: CancellationSignal? = null

    fun start() {
        if (!hasPermission(context)) return
        stop()
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val signal = CancellationSignal().also { cancellation = it }

        for (provider in manager.getProviders(true)) {
            try {
                update(manager.getLastKnownLocation(provider))
                LocationManagerCompat.getCurrentLocation(
                    manager, provider, signal, ContextCompat.getMainExecutor(context)
                ) { update(it) }
            } catch (_: SecurityException) {
                // this provider needs the precise permission, the others may still work
            }
        }
    }

    fun stop() {
        cancellation?.cancel()
        cancellation = null
    }

    private fun update(newLocation: Location?) {
        val current = location
        if (newLocation != null && (current == null || newLocation.time > current.time))
            location = newLocation
    }
}
