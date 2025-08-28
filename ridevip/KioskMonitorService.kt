package com.grnphnx.ridevip

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class KioskMonitorService : Service() {
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var isRunning = false
    private var lastPackageName: String? = null
    private var homeButtonPressCount = 0
    private var lastHomeButtonPressTime = 0L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START_MONITORING" -> startMonitoring()
            "STOP_MONITORING" -> stopMonitoring()
            "RETURN_TO_APP" -> returnToApp()
        }
        return START_STICKY
    }

    private fun startMonitoring() {
        if (isRunning) return

        val notification = createNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        isRunning = true

        // Start monitoring for home button presses
        serviceScope.launch {
            while (isRunning) {
                try {
                    val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                    val taskInfo = am.getRunningTasks(1)

                    if (taskInfo.isNotEmpty()) {
                        val topActivity = taskInfo[0].topActivity
                        val currentPackage = topActivity?.packageName

                        // Check if we've moved to launcher/home screen
                        if (isLauncherPackage(currentPackage) && isWhitelistedApp(lastPackageName)) {
                            // This likely means home button was pressed while in a whitelisted app
                            val currentTime = System.currentTimeMillis()
                            if (currentTime - lastHomeButtonPressTime < 2000) {
                                homeButtonPressCount++
                            } else {
                                homeButtonPressCount = 1
                            }
                            lastHomeButtonPressTime = currentTime

                            // Return to the last app or our main app
                            if (lastPackageName != null) {
                                // Try to return to the last whitelisted app
                                val launchIntent = packageManager.getLaunchIntentForPackage(lastPackageName!!)
                                if (launchIntent != null) {
                                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(launchIntent)
                                } else {
                                    returnToApp()
                                }
                            } else {
                                returnToApp()
                            }
                        } else if (!isPackageAllowed(currentPackage)) {
                            // If current app is not allowed, return to our app
                            returnToApp()
                        } else if (isWhitelistedApp(currentPackage)) {
                            // Update last package if it's a whitelisted app
                            lastPackageName = currentPackage
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                delay(300) // Check more frequently
            }
        }
    }

    private fun isLauncherPackage(packageName: String?): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = packageManager.resolveActivity(intent, 0)
        return packageName == resolveInfo?.activityInfo?.packageName
    }

    private fun isWhitelistedApp(packageName: String?): Boolean {
        val whitelistedApps = listOf(
            "com.spotify.music",
            "com.google.android.youtube",
            "com.netflix.mediaclient"
        )
        return whitelistedApps.contains(packageName)
    }

    private fun isPackageAllowed(packageName: String?): Boolean {
        return packageName == this.packageName || isWhitelistedApp(packageName)
    }

    private fun stopMonitoring() {
        isRunning = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun returnToApp() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Kiosk Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors kiosk mode"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("VIP Experience")
            .setContentText("Ensuring your VIP experience")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "kiosk_monitor_channel"
    }
}
