package com.siri.ridesync

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siri.ridesync.controller.AppStateController
import com.siri.ridesync.model.RideState
import com.siri.ridesync.service.RideForegroundService
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startForegroundService(Intent(this, RideForegroundService::class.java))
        AppStateController.init(this)
        android.util.Log.d("RideSync", "App started successfully!")
        setContent { RideSyncApp() }
    }
}

@Composable
fun RideSyncApp() {
    val navy  = Color(0xFF0D1B2A)
    val card  = Color(0xFF1B2E42)
    val teal  = Color(0xFF00C9A7)
    val amber = Color(0xFFF4A335)
    val blue  = Color(0xFF378ADD)
    val muted = Color(0xFF7A9BBF)
    val white = Color(0xFFE8EEF4)
    val green = Color(0xFF2ECC71)
    val red   = Color(0xFFE24B4A)

    val state by AppStateController.state.collectAsState()
    val logs  = remember { mutableStateListOf("App started — all apps online") }
    val sdf   = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    LaunchedEffect(state) {
        val time = sdf.format(Date())
        when (state) {
            RideState.RIDING    -> logs.add(0, "$time  Ride accepted — others offline")
            RideState.COMPLETED -> logs.add(0, "$time  Ride completed — all back online")
            RideState.IDLE      -> {}
        }
        if (logs.size > 15) logs.removeLastOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(navy)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Text("🚗 RideSync", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = teal)
        Text("Auto-manage your ride apps", fontSize = 13.sp, color = muted)
        Spacer(Modifier.height(24.dp))

        // Status banner
        val statusColor = when (state) {
            RideState.IDLE      -> teal
            RideState.RIDING    -> amber
            RideState.COMPLETED -> blue
        }
        val statusText = when (state) {
            RideState.IDLE      -> "● IDLE — Waiting for ride"
            RideState.RIDING    -> "● RIDING — Ride in progress"
            RideState.COMPLETED -> "● COMPLETED — Finishing up"
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(card, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(statusText, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = statusColor)
                Spacer(Modifier.height(4.dp))
                val activeText = if (state == RideState.RIDING) {
                    "Active: " + AppStateController.activeApp
                        .replace("com.ubercab.driver", "Uber")
                        .replace("com.olacabs.driver", "Ola")
                        .replace("com.rapido.driver",  "Rapido")
                } else "No active ride"
                Text(activeText, fontSize = 12.sp, color = muted)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("APP STATUS", fontSize = 11.sp, color = muted, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))

        // App cards — Uber stays green, Ola+Rapido go red
        listOf(
            "UBER"   to "com.ubercab.driver",
            "OLA"    to "com.olacabs.driver",
            "RAPIDO" to "com.rapido.driver"
        ).forEach { (name, pkg) ->
            val isActive  = state == RideState.RIDING && AppStateController.activeApp == pkg
            val isOffline = state == RideState.RIDING && AppStateController.activeApp != pkg
            val label = when {
                isActive  -> "🟢  $name — Active ride"
                isOffline -> "🔴  $name — Offline"
                else      -> "🟢  $name — Online"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(card, RoundedCornerShape(10.dp))
                    .padding(16.dp)
            ) {
                Text(label, fontSize = 14.sp, color = if (isOffline) red else white)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("ACTIVITY LOG", fontSize = 11.sp, color = muted, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(card, RoundedCornerShape(10.dp))
                .padding(12.dp)
                .heightIn(max = 200.dp)
        ) {
            LazyColumn {
                items(logs) { log ->
                    Text(log, fontSize = 11.sp, color = muted,
                        modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}