package com.siri.ridesync.controller

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.siri.ridesync.model.RideState
import com.siri.ridesync.utils.NotificationParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AppStateController {

    private val _state = MutableStateFlow(RideState.IDLE)
    val state: StateFlow<RideState> = _state
    var activeApp: String = ""
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        Log.d("RideSync", "AppStateController initialized")
    }

    /**
     * Called when a ride-accepted notification is received.
     *
     * FIX 1: resolveAppFromTitle() is tried first so the mock app (which fires
     *         all tabs from package "com.ubercab.driver") is mapped correctly.
     * FIX 2: The else branch now uses sourceApp instead of hard-coding Uber,
     *         so unknown packages are not silently treated as Uber.
     */
    fun onRideAccepted(sourceApp: String, notifTitle: String = "") {
        if (_state.value != RideState.IDLE) return

        val mappedApp = NotificationParser.resolveAppFromTitle(notifTitle)
            ?: when (sourceApp) {
                "com.ubercab.driver" -> "com.ubercab.driver"
                "com.olacabs.driver" -> "com.olacabs.driver"
                "com.rapido.driver"  -> "com.rapido.driver"
                else                 -> sourceApp   // FIX 2: trust the real package, not Uber
            }

        activeApp = mappedApp
        _state.value = RideState.RIDING
        Log.d("RideSync", "Ride accepted on $mappedApp (source=$sourceApp, title='$notifTitle') — going RIDING")
        AppController.setAppsOffline(exceptApp = mappedApp)
    }

    /**
     * Called when a ride-completed notification is received.
     *
     * FIX 3: The delayed reset now guards against the race condition where a new
     *         ride is accepted before the 1500 ms window closes.
     */
    fun onRideCompleted() {
        Log.d("RideSync", "Ride completed — going COMPLETED")
        _state.value = RideState.COMPLETED
        appContext?.let { AppController.setAllAppsOnline(it) }

        Handler(Looper.getMainLooper()).postDelayed({
            // Only reset if we are still in COMPLETED — a new ride may have
            // already pushed the state to RIDING before the delay elapsed.
            if (_state.value == RideState.COMPLETED) {
                activeApp = ""
                _state.value = RideState.IDLE
                Log.d("RideSync", "State reset to IDLE — all apps online")
            } else {
                Log.d("RideSync", "Skipped IDLE reset — state is already ${_state.value}")
            }
        }, 1500)
    }

    fun reset() {
        activeApp = ""
        _state.value = RideState.IDLE
        Log.d("RideSync", "Manual reset — state forced to IDLE")
    }
}