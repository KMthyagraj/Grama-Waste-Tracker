package com.gramawastetracker.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.gramawastetracker.R

class HomeActivity : AppCompatActivity() {

    private lateinit var liveTrackingButton: Button
    private lateinit var reportBlackspotButton: Button
    private lateinit var wasteGuideButton: Button
    private lateinit var adminDashboardButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Initialize Buttons
        liveTrackingButton = findViewById(R.id.liveTrackingButton)
        reportBlackspotButton = findViewById(R.id.reportBlackspotButton)
        wasteGuideButton = findViewById(R.id.wasteGuideButton)
        adminDashboardButton = findViewById(R.id.adminDashboardButton)

        // Open Live Tracking Screen
        liveTrackingButton.setOnClickListener {
            startActivity(Intent(this, LiveTrackingActivity::class.java))
        }

        // Open Blackspot Reporting Screen
        reportBlackspotButton.setOnClickListener {
            startActivity(Intent(this, ReportBlackspotActivity::class.java))
        }

        // Open Waste Guide Screen
        wasteGuideButton.setOnClickListener {
            startActivity(Intent(this, WasteGuideActivity::class.java))
        }

        // Open Admin Dashboard
        adminDashboardButton.setOnClickListener {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
        }
    }
}