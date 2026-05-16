package com.gramawastetracker

import android.app.Application
import com.google.firebase.FirebaseApp

class WasteTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
    }
}
