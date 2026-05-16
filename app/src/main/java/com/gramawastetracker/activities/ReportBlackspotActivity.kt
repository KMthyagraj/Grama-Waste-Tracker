package com.gramawastetracker.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.gramawastetracker.databinding.ActivityReportBlackspotBinding
import com.gramawastetracker.models.BlackspotModel
import java.io.ByteArrayOutputStream
import java.util.UUID

class ReportBlackspotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBlackspotBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null
    private var imageBitmap: Bitmap? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            getLastLocation()
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            imageBitmap = data?.extras?.get("data") as Bitmap
            binding.ivBlackspot.setImageBitmap(imageBitmap)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBlackspotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        checkPermissions()

        binding.btnCapture.setOnClickListener {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(takePictureIntent)
        }

        binding.btnSubmit.setOnClickListener {
            submitReport()
        }
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            getLastLocation()
        }
    }

    private fun getLastLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    currentLocation = location
                    binding.tvLocation.text = "Lat: ${location.latitude}, Lng: ${location.longitude}"
                }
            }
        }
    }

    private fun submitReport() {
        val description = binding.etDescription.text.toString()
        if (imageBitmap == null) {
            Toast.makeText(this, "Please capture an image", Toast.LENGTH_SHORT).show()
            return
        }
        if (currentLocation == null) {
            Toast.makeText(this, "Fetching location, please wait...", Toast.LENGTH_SHORT).show()
            getLastLocation()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSubmit.isEnabled = false

        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("blackspots/${UUID.randomUUID()}.jpg")

        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 70, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data).addOnSuccessListener {
            imageRef.downloadUrl.addOnSuccessListener { uri ->
                saveToDatabase(uri.toString(), description)
            }
        }.addOnFailureListener {
            binding.progressBar.visibility = View.GONE
            binding.btnSubmit.isEnabled = true
            Toast.makeText(this, "Image upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToDatabase(imageUrl: String, description: String) {
        val database = FirebaseDatabase.getInstance().getReference("blackspots")
        val id = database.push().key ?: UUID.randomUUID().toString()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous"

        val blackspot = BlackspotModel(
            id = id,
            latitude = currentLocation!!.latitude,
            longitude = currentLocation!!.longitude,
            imageUrl = imageUrl,
            description = description,
            timestamp = System.currentTimeMillis(),
            reportedBy = userId
        )

        database.child(id).setValue(blackspot).addOnSuccessListener {
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this, "Report submitted successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }.addOnFailureListener {
            binding.progressBar.visibility = View.GONE
            binding.btnSubmit.isEnabled = true
            Toast.makeText(this, "Database update failed: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
