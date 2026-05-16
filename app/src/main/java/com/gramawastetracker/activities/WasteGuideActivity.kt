package com.gramawastetracker.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.gramawastetracker.databinding.ActivityWasteGuideBinding

class WasteGuideActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWasteGuideBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWasteGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(com.gramawastetracker.R.string.segregation_guide)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
