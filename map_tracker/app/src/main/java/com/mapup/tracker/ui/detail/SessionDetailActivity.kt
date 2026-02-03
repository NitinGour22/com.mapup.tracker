package com.mapup.tracker.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolylineOptions
import com.mapup.tracker.R
import com.mapup.tracker.data.local.AppDatabase
import com.mapup.tracker.network.api.RetrofitClient
import com.mapup.tracker.network.model.TollTallyRequest
import com.mapup.tracker.utils.PolylineEncoder
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class SessionDetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap

    private lateinit var txtDistance: TextView
    private lateinit var txtDuration: TextView
    private lateinit var txtToll: TextView
    private lateinit var progressToll: ProgressBar

    private var sessionId: Long = -1

    private val API_KEY = "tt_1BFE1B7D3C3B4A37A3278B81CD7351A2"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_session_detail)

        txtDistance = findViewById(R.id.txtDistance)
        txtDuration = findViewById(R.id.txtDuration)
        txtToll = findViewById(R.id.txtToll)
        progressToll = findViewById(R.id.progressToll)

        sessionId = intent.getLongExtra("sessionId", -1)

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map)
                    as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        loadSessionInfo()
        loadRoute()
        fetchTollCost()
    }

    // ================= SESSION INFO =================

    private fun loadSessionInfo() {

        lifecycleScope.launch {

            val dao = AppDatabase.get(this@SessionDetailActivity).trackingDao()
            val session = dao.getSessionById(sessionId) ?: return@launch

            txtDistance.text =
                "Distance: ${"%.2f".format(session.distance)} meters"

            val duration =
                (session.endTime ?: System.currentTimeMillis()) - session.startTime

            val minutes = TimeUnit.MILLISECONDS.toMinutes(duration)
            val seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60

            txtDuration.text = "Duration: ${minutes}m ${seconds}s"
        }
    }

    // ================= ROUTE DRAW =================

    private fun loadRoute() {

        lifecycleScope.launch {

            val dao = AppDatabase.get(this@SessionDetailActivity).trackingDao()
            val points = dao.getLocationsOrdered(sessionId)

            if (points.size < 2) return@launch

            val list = points.map { LatLng(it.lat, it.lng) }

            googleMap.addPolyline(
                PolylineOptions()
                    .addAll(list)
                    .width(10f)
            )

            googleMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(list.first(), 14f)
            )
        }
    }

    // ================= TOLLTALLY API =================

    private fun fetchTollCost() {

        progressToll.visibility = View.VISIBLE
        txtToll.text = "Toll Cost: Calculating..."

        lifecycleScope.launch {

            try {

                val dao = AppDatabase.get(this@SessionDetailActivity).trackingDao()
                val points = dao.getLocationsOrdered(sessionId)

                if (points.size < 2) {
                    txtToll.text = "Toll Cost: N/A"
                    progressToll.visibility = View.GONE
                    return@launch
                }

                val latLngList = points.map {
                    LatLng(it.lat, it.lng)
                }

                val polyline =
                    PolylineEncoder.encode(latLngList)

                val response =
                    RetrofitClient.tollApi.getTollCost(
                        API_KEY,
                        TollTallyRequest(polyline)
                    )

                val cost = response.totalTollCost ?: 0.0

                txtToll.text = "Toll Cost: ₹ $cost"

            } catch (e: Exception) {

                txtToll.text = "Toll Cost: Error"
            }

            progressToll.visibility = View.GONE
        }
    }
}
