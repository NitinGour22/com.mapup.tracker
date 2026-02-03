package com.mapup.tracker.network.model

data class TollGuruRequest(
    val source: String = "google",
    val polyline: String,
    val vehicle: Vehicle = Vehicle()
)

data class Vehicle(
    val type: String = "2AxlesAuto"
)
