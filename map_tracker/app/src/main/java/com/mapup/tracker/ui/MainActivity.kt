package com.mapup.tracker.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.mapup.tracker.R
import com.mapup.tracker.service.LocationTrackingService
import com.mapup.tracker.ui.history.SessionHistoryActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnHistory: Button
    private lateinit var txtTrackingStatus: TextView

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            if (granted) {
                startTracking()
                updateTrackingStatus(true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnHistory = findViewById(R.id.btnHistory)
        txtTrackingStatus = findViewById(R.id.txtTrackingStatus)

        updateTrackingStatus(false)

        btnStart.setOnClickListener {
            checkPermissionAndStart()
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, LocationTrackingService::class.java))
            updateTrackingStatus(false)
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, SessionHistoryActivity::class.java))
        }
    }

    private fun checkPermissionAndStart() {

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startTracking()
            updateTrackingStatus(true)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun startTracking() {
        ContextCompat.startForegroundService(
            this,
            Intent(this, LocationTrackingService::class.java)
        )
    }

    // =====================================================
    // STATUS UI UPDATE
    // =====================================================

    private fun updateTrackingStatus(isTracking: Boolean) {

        if (isTracking) {
            txtTrackingStatus.text = "Tracking Active"
            txtTrackingStatus.setTextColor(
                ContextCompat.getColor(this, R.color.accent)
            )
        } else {
            txtTrackingStatus.text = "Not Tracking"
            txtTrackingStatus.setTextColor(
                ContextCompat.getColor(this, R.color.text_secondary)
            )
        }
    }
}
