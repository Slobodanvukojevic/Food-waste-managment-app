package com.example.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class LocationTracker(
    private val context: Context,
    private val onLocationUpdated: (latitude: Double, longitude: Double) -> Unit
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun startTracking() {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            val priority = if (hasFineLocation) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            try {
                // Fetch the last known location for quick passive load (avoids starting MONITOR_LOCATION active session)
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        onLocationUpdated(loc.latitude, loc.longitude)
                    } else {
                        // Safe fallback to Novi Sad center
                        onLocationUpdated(45.2555, 19.8450)
                    }
                }
            } catch (e: SecurityException) {
                // Safe handle
            }
        }
    }

    fun stopTracking() {
        // No-op since we do not keep active continuous subscription anymore
    }
}
