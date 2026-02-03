package com.mapup.tracker.utils

import com.google.android.gms.maps.model.LatLng

object PolylineEncoder {

    fun encode(points: List<LatLng>): String {

        var lastLat = 0
        var lastLng = 0
        val result = StringBuilder()

        for (point in points) {

            val lat = (point.latitude * 1E5).toInt()
            val lng = (point.longitude * 1E5).toInt()

            result.append(encodeValue(lat - lastLat))
            result.append(encodeValue(lng - lastLng))

            lastLat = lat
            lastLng = lng
        }

        return result.toString()
    }

    private fun encodeValue(value: Int): String {

        var v = if (value < 0) value shl 1 else value shl 1
        if (value < 0) v = v.inv()

        val encoded = StringBuilder()

        while (v >= 0x20) {
            encoded.append(((0x20 or (v and 0x1f)) + 63).toChar())
            v = v shr 5
        }

        encoded.append((v + 63).toChar())

        return encoded.toString()
    }
}
