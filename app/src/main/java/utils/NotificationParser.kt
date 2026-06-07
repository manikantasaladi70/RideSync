package com.siri.ridesync.utils

object NotificationParser {

    val DRIVER_APPS = listOf(
        "com.ubercab.driver",
        "com.olacabs.driver",
        "com.rapido.driver"
    )

    fun isRideAccepted(pkg: String, title: String, body: String): Boolean {
        val text = "$title $body".lowercase()
        return when (pkg) {
            "com.ubercab.driver"  -> text.contains("accepted") || text.contains("trip started")
            "com.olacabs.driver"  -> text.contains("assigned") || text.contains("accepted")
            "com.rapido.driver"   -> text.contains("confirmed") || text.contains("accepted")
            // FIX: removed overly broad "new" and bare "ride" checks to avoid false positives
            "com.android.shell"   -> text.contains("accepted") || text.contains("rideaccepted") || text.contains("trip started") || text.contains("assigned") || text.contains("confirmed")
            else                  -> false
        }
    }

    fun isRideCompleted(pkg: String, title: String, body: String): Boolean {
        val text = "$title $body".lowercase()
        return when (pkg) {
            "com.ubercab.driver"  -> text.contains("completed") || text.contains("earned") || text.contains("uber_completed")
            "com.olacabs.driver"  -> text.contains("completed") || text.contains("dropped") || text.contains("ola_completed")
            "com.rapido.driver"   -> text.contains("completed") || text.contains("dropped") || text.contains("rapido_completed")
            "com.android.shell"   -> text.contains("completed") || text.contains("done")
            else                  -> false
        }
    }

    fun getAppName(pkg: String): String {
        return when (pkg) {
            "com.ubercab.driver"  -> "Uber"
            "com.olacabs.driver"  -> "Ola"
            "com.rapido.driver"   -> "Rapido"
            "com.android.shell"   -> "ADB Test"
            else                  -> "Unknown"
        }
    }

    /**
     * Derives the real driver app package from the notification title.
     * Used when all tabs fire from the same package (e.g. mock app).
     * Returns null if no match — caller should fall back to the raw package name.
     */
    fun resolveAppFromTitle(title: String): String? {
        val t = title.lowercase()
        return when {
            t.contains("uber")   -> "com.ubercab.driver"
            t.contains("ola")    -> "com.olacabs.driver"
            t.contains("rapido") -> "com.rapido.driver"
            else                 -> null
        }
    }
}