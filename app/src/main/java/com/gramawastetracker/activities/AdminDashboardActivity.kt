package com.gramawastetracker.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.gramawastetracker.databinding.ActivityAdminDashboardBinding
import com.gramawastetracker.models.BlackspotModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val database = FirebaseDatabase.getInstance().getReference("blackspots")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Osmdroid configuration
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        loadBlackspots()
    }

    private fun setupMap() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.setMultiTouchControls(true)
        val mapController = binding.mapView.controller
        mapController.setZoom(15.0)
        // Default center (can be user location)
        val startPoint = GeoPoint(12.9716, 77.5946) // Bangalore
        mapController.setCenter(startPoint)
    }

    private fun loadBlackspots() {
        binding.progressBar.visibility = View.VISIBLE
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                binding.progressBar.visibility = View.GONE
                binding.mapView.overlays.clear()
                for (postSnapshot in snapshot.children) {
                    val blackspot = postSnapshot.getValue(BlackspotModel::class.java)
                    if (blackspot != null) {
                        addMarker(blackspot)
                    }
                }
                binding.mapView.invalidate()
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@AdminDashboardActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun addMarker(blackspot: BlackspotModel) {
        val startPoint = GeoPoint(blackspot.latitude, blackspot.longitude)
        val marker = Marker(binding.mapView)
        marker.position = startPoint
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = blackspot.description
        marker.snippet = "Status: ${blackspot.status}"
        
        // Optional: show image in info window
        // marker.image = ... (needs custom info window)
        
        binding.mapView.overlays.add(marker)
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }
}
