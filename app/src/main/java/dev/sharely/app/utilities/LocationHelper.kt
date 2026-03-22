package dev.sharely.app.utilities

import android.location.Location

object LocationHelper {

    fun distanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0].toDouble() / 1000.0
    }

    fun formatDistance(distanceKm: Double): String {
        return if (distanceKm < 1.0) {
            buildString {
                append(String.format("%.0f", distanceKm * 1000))
                append("m")
            }
        } else {
            buildString {
                append(String.format("%.1f", distanceKm))
                append("km")
            }
        }
    }
}
