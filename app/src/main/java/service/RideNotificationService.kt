package com.siri.ridesync.service

import android.app.Notification
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.siri.ridesync.controller.AppStateController
import com.siri.ridesync.utils.NotificationParser

class RideNotificationService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("RideSync", "NotificationListener CONNECTED")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        Log.d("RideSync", "RAW notification from: $pkg")

        // Accept real driver apps AND com.android.shell for ADB testing
        val isDriverApp = pkg in NotificationParser.DRIVER_APPS
        val isTestShell = pkg == "com.android.shell"
        if (!isDriverApp && !isTestShell) return

        val extras: Bundle = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val body  = extras.getString(Notification.EXTRA_TEXT)  ?: ""

        Log.d("RideSync", "Driver app notification: $title — $body")

        when {
            NotificationParser.isRideAccepted(pkg, title, body) ->
                AppStateController.onRideAccepted(sourceApp = pkg, notifTitle = title)
            NotificationParser.isRideCompleted(pkg, title, body) ->
                AppStateController.onRideCompleted()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}
}