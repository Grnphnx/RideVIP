package com.grnphnx.ridevip

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.*

/**
 * Monitors which app is in the foreground and returns to our app if needed
 */
class ForegroundAppMonitor(
    private val context: Context,
    private val whitelistedPackages: List<String>,
    private val ourPackageName: String,
    private val returnToAppCallback: () -> Unit
) {
    private var isMonitoring = false
    private var monitoringJob: Job? = null
    private val monitoringScope = CoroutineScope(Dispatchers.IO)
    private var isInExternalApp = false
    private val temporaryWhitelist = mutableSetOf<String>()

    /**
     * Start monitoring foreground apps
     */
    fun startMonitoring() {
        if (isMonitoring) return

        isMonitoring = true

        monitoringJob = monitoringScope.launch {
            while (isMonitoring) {
                if (!isInExternalApp) {
                    checkForegroundApp()
                }
                delay(1500) // Check every 1.5 seconds (increased from 500ms)
            }
        }

        Log.d("ForegroundAppMonitor", "Started monitoring foreground apps")
    }

    /**
     * Stop monitoring foreground apps
     */
    fun stopMonitoring() {
        isMonitoring = false
        monitoringJob?.cancel()
        monitoringJob = null

        Log.d("ForegroundAppMonitor", "Stopped monitoring foreground apps")
    }

    /**
     * Set whether we're currently in an external app
     */
    fun setInExternalApp(inExternalApp: Boolean) {
        isInExternalApp = inExternalApp
        Log.d("ForegroundAppMonitor", "Set inExternalApp to $inExternalApp")
    }

    /**
     * Add a package to the temporary whitelist
     */
    fun addTemporaryWhitelist(packageName: String) {
        temporaryWhitelist.add(packageName)
        // Clear after 30 seconds
        monitoringScope.launch {
            delay(30000) // 30 seconds
            temporaryWhitelist.remove(packageName)
        }
        Log.d("ForegroundAppMonitor", "Added $packageName to temporary whitelist")
    }

    /**
     * Check which app is in the foreground and take action if needed
     */
    private fun checkForegroundApp() {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val taskInfo = am.getRunningTasks(1)

            if (taskInfo.isNotEmpty()) {
                val topActivity = taskInfo[0].topActivity
                val currentPackage = topActivity?.packageName

                // If current app is not our app and not whitelisted, return to our app
                if (currentPackage != null &&
                    currentPackage != ourPackageName &&
                    !whitelistedPackages.contains(currentPackage) &&
                    !temporaryWhitelist.contains(currentPackage)) {

                    Log.d("ForegroundAppMonitor", "Detected non-whitelisted app: $currentPackage, returning to our app")

                    // Return to our app on the main thread
                    Handler(Looper.getMainLooper()).post {
                        returnToAppCallback()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ForegroundAppMonitor", "Error checking foreground app: ${e.message}", e)
        }
    }
}
