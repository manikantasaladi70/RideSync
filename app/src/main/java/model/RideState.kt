package com.siri.ridesync.model

enum class RideState {
    IDLE,       // All apps online, waiting for ride
    RIDING,     // Ride accepted, other apps offline
    COMPLETED   // Ride done, bringing all apps back online
}

data class RideEvent(
    val sourceApp: String,    // which app triggered (uber/ola/rapido)
    val state: RideState,
    val timestamp: Long = System.currentTimeMillis()
)