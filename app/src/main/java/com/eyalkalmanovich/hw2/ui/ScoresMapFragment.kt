package com.eyalkalmanovich.hw2.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.eyalkalmanovich.hw2.R
import com.eyalkalmanovich.hw2.model.Record
import com.eyalkalmanovich.hw2.utilities.Constants
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File

/** A map (OpenStreetMap, no API key needed) with a marker for every score in the table. */
class ScoresMapFragment : Fragment() {

    private lateinit var map_VIEW: MapView
    private lateinit var map_LBL_no_location: View
    private val markers = HashMap<Record, Marker>()

    // The activity may set these before the view exists, onViewCreated shows them
    private var records: List<Record> = emptyList()
    private var selected: Record? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Must be set before the map is created
        Configuration.getInstance().apply {
            userAgentValue = Constants.Map.USER_AGENT
            osmdroidBasePath = File(requireContext().cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }
        return inflater.inflate(R.layout.fragment_scores_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        map_LBL_no_location = view.findViewById(R.id.map_LBL_no_location)
        map_VIEW = view.findViewById(R.id.map_VIEW)
        map_VIEW.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            minZoomLevel = Constants.Map.WORLD_ZOOM
            overlays.add(CopyrightOverlay(requireContext()))
            controller.setZoom(Constants.Map.WORLD_ZOOM)
        }
        drawMarkers()
        drawSelected()
    }

    fun setRecords(records: List<Record>) {
        this.records = records
        if (view != null) drawMarkers()
    }

    /** Moves the map to where this score was achieved. */
    fun showRecord(record: Record) {
        selected = record
        if (view != null) drawSelected()
    }

    private fun drawMarkers() {
        map_VIEW.overlays.removeAll(markers.values.toSet())
        markers.clear()
        records.forEachIndexed { index, record ->
            val point = record.toGeoPoint() ?: return@forEachIndexed
            val marker = Marker(map_VIEW).apply {
                position = point
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.map_pin)
                title = getString(R.string.map_marker_title, index + 1, record.score)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            markers[record] = marker
            map_VIEW.overlays.add(marker)
        }
        // Before anything is clicked, look at the best score
        records.firstNotNullOfOrNull { it.toGeoPoint() }?.let { moveTo(it) }
        map_VIEW.invalidate()
    }

    private fun drawSelected() {
        val record = selected ?: return
        markers.values.forEach { it.closeInfoWindow() }
        val marker = markers[record]
        map_LBL_no_location.visibility = if (marker == null) View.VISIBLE else View.GONE
        if (marker != null) {
            moveTo(marker.position)
            marker.showInfoWindow()
        }
    }

    private fun moveTo(point: GeoPoint) {
        map_VIEW.controller.setZoom(Constants.Map.RECORD_ZOOM)
        map_VIEW.controller.setCenter(point)
    }

    private fun Record.toGeoPoint(): GeoPoint? {
        return GeoPoint(latitude ?: return null, longitude ?: return null)
    }

    override fun onResume() {
        super.onResume()
        map_VIEW.onResume()
    }

    override fun onPause() {
        super.onPause()
        map_VIEW.onPause()
    }
}
