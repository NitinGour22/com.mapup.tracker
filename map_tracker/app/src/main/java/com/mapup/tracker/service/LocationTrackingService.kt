package com.mapup.tracker.service

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.mapup.tracker.data.local.AppDatabase
import com.mapup.tracker.data.local.LocationPointEntity
import com.mapup.tracker.data.local.SessionEntity
import com.mapup.tracker.data.local.TrackingDao
import kotlinx.coroutines.*

class LocationTrackingService : Service() {

    companion object {
        const val CHANNEL_ID = "tracking_channel"
        const val ACTION_STOP = "ACTION_STOP_TRACKING"
        const val TAG = "TRACK_SERVICE"
    }

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var dao: TrackingDao

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var sessionId: Long = -1

    override fun onCreate() {
        super.onCreate()

        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        dao = AppDatabase.get(this).trackingDao()

        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundNotification()

        scope.launch {
            sessionId = dao.insertSession(
                SessionEntity(
                    startTime = System.currentTimeMillis(),
                    endTime = null
                )
            )
        }

        startLocationUpdates()

        return START_STICKY
    }

    private fun startForegroundNotification() {

        val stopIntent = Intent(this, LocationTrackingService::class.java).apply {
            action = ACTION_STOP
        }

        val pending = PendingIntent.getService(
            this, 1, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Location Tracking Active")
            .setContentText("Tracking your route...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .addAction(0, "Stop", pending)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    private fun startLocationUpdates() {

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000
        ).build()

        fusedClient.requestLocationUpdates(
            request,
            callback,
            Looper.getMainLooper()
        )
    }

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {

            val location = result.lastLocation ?: return

            scope.launch {
                if (sessionId > 0) {
                    dao.insertLocation(
                        LocationPointEntity(
                            sessionId = sessionId,
                            lat = location.latitude,
                            lng = location.longitude,
                            time = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        fusedClient.removeLocationUpdates(callback)

        runBlocking {
            if (sessionId > 0) {
                dao.endSession(sessionId, System.currentTimeMillis())
            }
        }

        scope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Tracking",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}

