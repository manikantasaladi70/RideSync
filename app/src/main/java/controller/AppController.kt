package com.siri.ridesync.controller

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

object AppController {

    fun setAppsOffline(exceptApp: String) {
        val appsToDisable = mapOf(
            "com.ubercab.driver" to "Uber",
            "com.olacabs.driver" to "Ola",
            "com.rapido.driver"  to "Rapido"
        ).filter { it.key != exceptApp }

        appsToDisable.forEach { (pkg, name) ->
            Log.d("RideSync", "Setting $name offline...")
            tapOfflineButton(name)
        }
    }

    fun setAllAppsOnline(context: Context) {
        listOf(
            "com.ubercab.driver",
            "com.olacabs.driver",
            "com.rapido.driver"
        ).forEach { pkg -> launchApp(context, pkg) }
        Log.d("RideSync", "All apps brought back online")
    }

    private fun tapOfflineButton(appName: String) {
        // Get service directly from singleton
        val service = com.siri.ridesync.service.RideAccessibilityService.instance

        if (service == null) {
            Log.d("RideSync", "AccessibilityService not ready for $appName — will retry")
            // Retry after 2 seconds
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                retryTap(appName)
            }, 2000)
            return
        }

        performTap(service, appName)
    }

    private fun retryTap(appName: String) {
        val service = com.siri.ridesync.service.RideAccessibilityService.instance
        if (service == null) {
            Log.d("RideSync", "Retry: AccessibilityService still not ready for $appName")
            return
        }
        performTap(service, appName)
    }

    private fun performTap(
        service: android.accessibilityservice.AccessibilityService,
        appName: String
    ) {
        val root = service.rootInActiveWindow
        if (root == null) {
            Log.d("RideSync", "No active window for $appName")
            return
        }

        val keywords = listOf("Go Offline", "Offline", "go offline", "Stop", "Pause")
        for (keyword in keywords) {
            val nodes = root.findAccessibilityNodeInfosByText(keyword)
            if (nodes.isNotEmpty()) {
                nodes[0].performAction(AccessibilityNodeInfo.ACTION_CLICK)
                Log.d("RideSync", "✅ Tapped '$keyword' in $appName")
                return
            }
        }
        Log.d("RideSync", "Offline button not found in $appName — app not open")
    }

    private fun launchApp(context: Context, pkg: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Log.d("RideSync", "Launched $pkg")
        } else {
            Log.d("RideSync", "$pkg not installed — skipping")
        }
    }
}