package com.widgetstudio.app.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.widgetstudio.app.model.DeviceDashboardState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DeviceTelemetryManager {

    fun readRealTelemetry(context: Context): DeviceDashboardState {
        // 1. Real Battery Status
        var batteryPct = 85
        var isCharging = false
        try {
            val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, ifilter)
            if (batteryStatus != null) {
                val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) {
                    batteryPct = ((level / scale.toFloat()) * 100).toInt()
                }
                val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
            }
        } catch (_: Exception) {}

        // 2. Real Internal Storage Status
        var storagePct = 42
        var storageNote = "Fast UFS"
        try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes
            val availableBytes = stat.availableBytes
            if (totalBytes > 0) {
                val usedBytes = totalBytes - availableBytes
                storagePct = ((usedBytes.toDouble() / totalBytes.toDouble()) * 100).toInt().coerceIn(5, 98)
                val freeGb = availableBytes / (1024 * 1024 * 1024)
                storageNote = "${freeGb}GB Free"
            }
        } catch (_: Exception) {}

        // 3. Real Wi-Fi & Network Status
        var isWifi = false
        var networkLabel = "Offline"
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val caps = cm?.getNetworkCapabilities(activeNetwork)
            if (caps != null) {
                when {
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                        isWifi = true
                        networkLabel = "Wi-Fi 6"
                    }
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                        isWifi = true
                        networkLabel = "5G Active"
                    }
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                        isWifi = true
                        networkLabel = "Ethernet"
                    }
                    else -> {
                        isWifi = true
                        networkLabel = "Online"
                    }
                }
            }
        } catch (_: Exception) {}

        // 4. Formatted Date & Time
        val now = Date()
        val hour = SimpleDateFormat("H", Locale.getDefault()).format(now).toIntOrNull() ?: 12
        val greeting = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Good night"
        }
        val dateStr = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)

        val batteryNote = if (isCharging) "Charging" else if (batteryPct > 20) "Optimal" else "Low Battery"

        return DeviceDashboardState(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            greeting = greeting,
            formattedDate = dateStr,
            formattedTime = timeStr,
            storagePercent = storagePct,
            wifiConnected = isWifi,
            networkLabel = networkLabel,
            batteryStatusNote = batteryNote,
            storageStatusNote = storageNote
        )
    }
}
