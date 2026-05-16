package com.gramawastetracker.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager
import com.google.firebase.database.*
import com.gramawastetracker.R
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class LiveTrackingActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var tractorMarker: Marker
    private val databaseUrl = "https://grama-waste-tracker-ba5e9-default-rtdb.firebaseio.com/"
    private lateinit var tractorRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize OSMDroid configuration
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_live_tracking)

        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)
        map.controller.setZoom(15.0)

        // Initialize tractor reference
        tractorRef = FirebaseDatabase.getInstance(databaseUrl).getReference("live_trackers/tractor_01")

        // Setup Marker
        val startPoint = GeoPoint(12.9716, 77.5946)
        map.controller.setCenter(startPoint)

        tractorMarker = Marker(map)
        tractorMarker.position = startPoint
        tractorMarker.title = "Garbage Tractor"
        tractorMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        map.overlays.add(tractorMarker)

        listenToTractorUpdates()
        startSimulatingTractor()
    }

    private fun listenToTractorUpdates() {
        tractorRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lat = snapshot.child("latitude").getValue(Double::class.java)
                val lng = snapshot.child("longitude").getValue(Double::class.java)

                if (lat != null && lng != null) {
                    val newPoint = GeoPoint(lat, lng)
                    tractorMarker.position = newPoint
                    map.controller.animateTo(newPoint)
                    map.invalidate()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    private fun startSimulatingTractor() {
        val path = listOf(
            GeoPoint(12.9716, 77.5946),
            GeoPoint(12.9720, 77.5950),
            GeoPoint(12.9725, 77.5955),
            GeoPoint(12.9730, 77.5960),
            GeoPoint(12.9735, 77.5965)
        )

        var index = 0
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (index < path.size) {
                    val point = path[index]
                    val updates = mapOf(
                        "latitude" to point.latitude,
                        "longitude" to point.longitude
                    )
                    tractorRef.setValue(updates)
                    index++
                    handler.postDelayed(this, 3000)
                }
            }
        }
        handler.post(runnable)
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}
