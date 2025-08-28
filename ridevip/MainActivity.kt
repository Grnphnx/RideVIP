package com.grnphnx.ridevip

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.ActivityManager
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.grnphnx.ridevip.navigation.RideVIPApp
import com.grnphnx.ridevip.ui.theme.RideVIPTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var isKioskModeEnabled = true
    private lateinit var powerManager: PowerManager
    private lateinit var wakeLock: PowerManager.WakeLock
    private lateinit var floatingButtonManager: FloatingButtonManager
    private var isInPermissionSetup = false

    // Variables for secret exit gesture
    private var secretExitTapCount = 0
    private var lastTapTime = 0L
    private val SECRET_TAP_THRESHOLD = 10 // Number of taps needed to exit
    private val SECRET_TAP_TIMEOUT = 500L // Milliseconds between taps

    // Track key sequence for exit
    private val exitSequence = intArrayOf(
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_DOWN,
        KeyEvent.KEYCODE_VOLUME_DOWN
    )
    private var exitSequenceIndex = 0
    private var lastKeyEventTime = 0L

    // Admin PIN for exiting kiosk mode
    private val ADMIN_PIN = "1234" // Change this to your desired PIN

    // Whitelisted apps
    private val whitelistedApps = mutableListOf(
        "com.spotify.music",
        "com.google.android.youtube",
        "com.netflix.mediaclient"
    )

    // Track if we're in an external app
    private var isInExternalApp = false

    // Track if we're trying to launch an app
    private var isLaunchingApp = false
    private var appToLaunch = ""

    // Track ride progress
    private var rideProgress = 0f // 0.0 to 1.0

    // Track if we should go to GetStarted screen on next power button press
    private var shouldGoToGetStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize floating button manager
        floatingButtonManager = FloatingButtonManager(this)

        // Check for overlay permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            // Request overlay permission with a dialog
            AlertDialog.Builder(this)
                .setTitle("Overlay Permission Required")
                .setMessage("RideVIP needs permission to display over other apps for the floating return button. Please grant this permission.")
                .setPositiveButton("Open Settings") { _, _ ->
                    isInPermissionSetup = true
                    try {
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                        intent.data = Uri.parse("package:$packageName")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    } catch (e: Exception) {
                        isInPermissionSetup = false
                        Log.e("MainActivity", "Error opening overlay settings: ${e.message}")
                        Toast.makeText(this, "Could not open settings. Please enable overlay permission manually.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Later") { dialog, _ ->
                    dialog.dismiss()
                    Toast.makeText(this, "Some features will be limited without overlay permission", Toast.LENGTH_LONG).show()
                }
                .show()
        }

        // Check if accessibility service is enabled
        checkAccessibilityService()

        // Set up window flags to prevent access to system UI
        setupWindowFlags()

        // Setup secret exit gesture
        setupSecretExit()

        // Enable kiosk mode
        enableKioskMode()

        // Simulate ride progress (replace with actual Uber API integration)
        simulateRideProgress()

        setContent {
            var showPinDialog by remember { mutableStateOf(false) }
            var showRestrictedToggle by remember { mutableStateOf(!isKioskModeEnabled) }

            RideVIPTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        RideVIPApp(
                            onLaunchExternalApp = { packageName, context ->
                                // Set flags to track that we're trying to launch an app
                                isLaunchingApp = true
                                appToLaunch = packageName

                                // Acquire a wake lock to prevent screen from turning off
                                acquireWakeLock()

                                // Log the attempt
                                Log.d("MainActivity", "Attempting to launch external app: $packageName")

                                // Explicitly whitelist this package temporarily
                                if (!whitelistedApps.contains(packageName)) {
                                    whitelistedApps.add(packageName)
                                    // Remove from whitelist after 5 minutes
                                    lifecycleScope.launch {
                                        delay(5 * 60 * 1000) // 5 minutes
                                        whitelistedApps.remove(packageName)
                                    }
                                }

                                // Launch the app directly
                                launchWhitelistedApp(packageName)

                                // Set the flag that we're in an external app
                                isInExternalApp = true

                                // Clear the launching flag after a longer delay
                                lifecycleScope.launch {
                                    delay(10000) // Wait 10 seconds
                                    isLaunchingApp = false
                                }
                            }
                        )
                    }

                    // Top-right corner area for PIN dialog and restricted mode toggle
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.TopEnd)
                            .clickable(
                                indication = null, // No visual indication
                                interactionSource = remember { MutableInteractionSource() } // No ripple
                            ) {
                                // Show PIN dialog if in restricted mode, otherwise re-enable restricted mode
                                if (isKioskModeEnabled) {
                                    showPinDialog = true
                                } else {
                                    enableKioskMode()
                                    isKioskModeEnabled = true
                                    showRestrictedToggle = false
                                    Toast.makeText(this@MainActivity, "Kiosk mode enabled", Toast.LENGTH_SHORT).show()
                                }
                            }
                    )

                    // PIN Dialog
                    if (showPinDialog) {
                        PinEntryDialog(
                            onDismiss = { showPinDialog = false },
                            onPinEntered = { pin ->
                                if (pin == ADMIN_PIN) {
                                    disableKioskMode()
                                    showRestrictedToggle = true
                                } else {
                                    Toast.makeText(this@MainActivity, "Incorrect PIN", Toast.LENGTH_SHORT).show()
                                }
                                showPinDialog = false
                            }
                        )
                    }

                    // Show restricted mode toggle button when restricted mode is disabled
                    if (showRestrictedToggle) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                        ) {
                            FloatingActionButton(
                                onClick = {
                                    enableKioskMode()
                                    isKioskModeEnabled = true
                                    showRestrictedToggle = false
                                    Toast.makeText(this@MainActivity, "Kiosk mode enabled", Toast.LENGTH_SHORT).show()
                                },
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Text("Enable Kiosk Mode")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkAccessibilityService() {
        val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)

        val isServiceEnabled = enabledServices.any { it.id.contains(packageName) }

        if (!isServiceEnabled) {
            AlertDialog.Builder(this)
                .setTitle("Accessibility Service Required")
                .setMessage("Please enable the accessibility service for full kiosk functionality")
                .setPositiveButton("Open Settings") { _, _ ->
                    isInPermissionSetup = true
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNegativeButton("Later", null)
                .show()
        }
    }

    @Composable
    fun PinEntryDialog(onDismiss: () -> Unit, onPinEntered: (String) -> Unit) {
        var pin by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Enter Admin PIN") },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onPinEntered(pin) }
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    private fun setupWindowFlags() {
        // Keep screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Show when locked
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)

        // Turn screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)

        // Dismiss keyguard
        window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)

        // Hide navigation bar and status bar
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
    }

    private fun enableKioskMode() {
        // Initialize PowerManager and WakeLock
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "RideVIP:KioskModeLock"
        )
        wakeLock.acquire(10*60*1000L /*10 minutes*/)

        // Start lock task mode if possible
        if (isDeviceOwner()) {
            // For device owner, we can whitelist apps
            val devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            devicePolicyManager.setLockTaskPackages(
                ComponentName(this, KioskDeviceAdminReceiver::class.java),
                (whitelistedApps + packageName).toTypedArray()
            )
            startLockTask()
        } else {
            // If not a device owner, use our monitoring service
            startKioskMonitorService()
        }

        // Start a periodic task to check if our app is in foreground
        lifecycleScope.launch {
            while (isKioskModeEnabled) {
                if (!isInExternalApp && !isInPermissionSetup) {
                    bringAppToFront()
                }
                delay(500) // Check every half second
            }
        }
    }

    private fun startKioskMonitorService() {
        val intent = Intent(this, KioskMonitorService::class.java).apply {
            action = "START_MONITORING"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopKioskMonitorService() {
        val intent = Intent(this, KioskMonitorService::class.java).apply {
            action = "STOP_MONITORING"
        }
        stopService(intent)
    }

    private fun setupSecretExit() {
        // Get the root view of the activity
        val rootView = findViewById<View>(android.R.id.content)

        // Set up a click listener for the secret tap pattern
        rootView.setOnClickListener {
            val currentTime = System.currentTimeMillis()

            // Log each tap for debugging
            Log.d("KioskMode", "Tap detected: count=$secretExitTapCount")

            // If too much time has passed since the last tap, reset the counter
            if (currentTime - lastTapTime > SECRET_TAP_TIMEOUT) {
                secretExitTapCount = 1
                Log.d("KioskMode", "Tap counter reset to 1")
            } else {
                secretExitTapCount++
                Log.d("KioskMode", "Tap counter increased to $secretExitTapCount")
            }

            // Update the last tap time
            lastTapTime = currentTime

            // Check if we've reached the threshold to exit kiosk mode
            if (secretExitTapCount >= SECRET_TAP_THRESHOLD) {
                Log.d("KioskMode", "Exit threshold reached! Disabling kiosk mode")
                disableKioskMode()
                Toast.makeText(this, "Kiosk mode disabled", Toast.LENGTH_LONG).show()
                secretExitTapCount = 0 // Reset counter
            }
        }
    }

    private fun isDeviceOwner(): Boolean {
        val devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return devicePolicyManager.isDeviceOwnerApp(packageName)
    }

    private fun launchWhitelistedApp(packageName: String) {
        if (whitelistedApps.contains(packageName)) {
            try {
                isInExternalApp = true

                // Make sure our monitor service is running
                startKioskMonitorService()

                // Show floating return button if we have overlay permission
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)) {
                    floatingButtonManager.showFloatingButton {
                        returnToVipApp()
                    }
                }

                val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    // Add flags to ensure proper handling
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

                    startActivity(launchIntent)
                } else {
                    // App not installed, open Play Store
                    val playStoreIntent = Intent(Intent.ACTION_VIEW)
                    playStoreIntent.data = Uri.parse("market://details?id=$packageName")
                    playStoreIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(playStoreIntent)

                    // Reset flags since we couldn't launch the app
                    isInExternalApp = false
                    isLaunchingApp = false
                    appToLaunch = ""
                    floatingButtonManager.hideFloatingButton()
                }
            } catch (e: Exception) {
                // Log error
                Log.e("MainActivity", "Error launching app: ${e.message}", e)

                // Show error message
                Toast.makeText(this, "Could not launch app: ${e.message}", Toast.LENGTH_SHORT).show()

                // Reset flags
                isInExternalApp = false
                isLaunchingApp = false
                appToLaunch = ""
                floatingButtonManager.hideFloatingButton()
            }
        }
    }

    private fun showFloatingButtonWithRetry(retryCount: Int = 3) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Log.e("MainActivity", "Cannot show floating button - no overlay permission")
            return
        }

        if (!floatingButtonManager.isButtonShowing()) {
            try {
                floatingButtonManager.showFloatingButton {
                    Log.d("MainActivity", "Floating button clicked, returning to VIP app")
                    returnToVipApp()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error showing floating button: ${e.message}", e)
                if (retryCount > 0) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        showFloatingButtonWithRetry(retryCount - 1)
                    }, 1000)
                }
            }
        }
    }

    private fun returnToVipApp() {
        isInExternalApp = false
        isLaunchingApp = false
        appToLaunch = ""
        floatingButtonManager.hideFloatingButton()

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun bringAppToFront() {
        try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val taskInfo = am.getRunningTasks(1)
            if (taskInfo.isNotEmpty()) {
                val topActivity = taskInfo[0].topActivity
                if (topActivity?.packageName != packageName && !whitelistedApps.contains(topActivity?.packageName)) {
                    // Our app is not in foreground and current app is not whitelisted, bring our app back
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
        } catch (e: Exception) {
            // Log error but don't crash
            e.printStackTrace()
        }
    }

    private fun simulateRideProgress() {
        lifecycleScope.launch {
            while (isKioskModeEnabled) {
                delay(10000) // Update every 10 seconds
                rideProgress += 0.05f // Increment by 5%

                // When ride is 95% complete, return to VIP app and show end screen
                if (rideProgress >= 0.95f) {
                    returnToVipApp()
                    // TODO: Navigate to end ride screen
                    // This would be handled by your RideVIPApp composable
                    break
                }
            }
        }
    }

    private fun acquireWakeLock() {
        if (!::powerManager.isInitialized) {
            powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        }

        if (!::wakeLock.isInitialized || !wakeLock.isHeld) {
            wakeLock = powerManager.newWakeLock(
                PowerManager.FULL_WAKE_LOCK or
                        PowerManager.ACQUIRE_CAUSES_WAKEUP or
                        PowerManager.ON_AFTER_RELEASE,
                "RideVIP:KioskModeLock"
            )
            wakeLock.acquire(10*60*1000L /*10 minutes*/)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && isKioskModeEnabled && !isInExternalApp && !isInPermissionSetup) {
            setupWindowFlags()
        }
    }

    override fun onResume() {
        super.onResume()

        // Reset permission setup flag
        isInPermissionSetup = false

        // Acquire wake lock to ensure screen stays on
        acquireWakeLock()

        // If we're not in an external app, reset the flag
        if (!isLaunchingApp) {
            isInExternalApp = false
        }

        if (isKioskModeEnabled && !isInExternalApp) {
            setupWindowFlags()
            // Make sure the monitor service is running
            startKioskMonitorService()
        }

        // If we should go to GetStarted screen, handle it here
        if (shouldGoToGetStarted) {
            shouldGoToGetStarted = false
            // Navigate to GetStarted screen
            // This would be handled by your navigation logic
        }
    }

    override fun onPause() {
        super.onPause()
        // Only bring back our app if it loses focus and we're not intentionally in an external app
        // and not in permission setup
        if (isKioskModeEnabled && !isInExternalApp && !isLaunchingApp && !isInPermissionSetup) {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::wakeLock.isInitialized && wakeLock.isHeld) {
            wakeLock.release()
        }
        stopKioskMonitorService()
    }

    // Disable back button
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // If in external app, return to our app
        if (isInExternalApp) {
            returnToVipApp()
        }
        // Otherwise do nothing to disable back button
    }

    // Handle key events
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Only process key down events
        if (event.action == KeyEvent.ACTION_DOWN) {
            val currentTime = System.currentTimeMillis()

            // Check for exit sequence
            if (currentTime - lastKeyEventTime > 1000) {
                // Reset if more than 1 second between key presses
                exitSequenceIndex = 0
            }

            // Check if this key matches the next in sequence
            if (exitSequenceIndex < exitSequence.size && event.keyCode == exitSequence[exitSequenceIndex]) {
                exitSequenceIndex++
                lastKeyEventTime = currentTime

                // If we completed the sequence, show PIN dialog
                if (exitSequenceIndex >= exitSequence.size) {
                    // Show PIN dialog instead of directly disabling
                    runOnUiThread {
                        val builder = AlertDialog.Builder(this)
                        builder.setTitle("Enter Admin PIN")

                        val input = android.widget.EditText(this)
                        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                        builder.setView(input)

                        builder.setPositiveButton("OK") { dialog, _ ->
                            if (input.text.toString() == ADMIN_PIN) {
                                disableKioskMode()
                                Toast.makeText(this, "Kiosk mode disabled", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show()
                            }
                            dialog.dismiss()
                        }

                        builder.setNegativeButton("Cancel") { dialog, _ ->
                            dialog.cancel()
                        }

                        builder.show()
                    }

                    exitSequenceIndex = 0
                    return true
                }
            } else {
                // Wrong key, reset sequence
                exitSequenceIndex = 0
            }

            // Special handling for power button
            if (event.keyCode == KeyEvent.KEYCODE_POWER) {
                Log.d("MainActivity", "Power button pressed")

                // If we're in an external app, return to our app
                if (isInExternalApp) {
                    returnToVipApp()
                    return true
                }

                // If we're trying to launch an app, make sure the screen stays on
                if (isLaunchingApp) {
                    acquireWakeLock()
                    return true // Consume the event to prevent screen from turning off
                }

                // Set flag to go to GetStarted screen
                shouldGoToGetStarted = true

                // Make sure the screen stays on
                acquireWakeLock()

                // Return to our app
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)

                return true // Consume the event to prevent screen from turning off
            }
        }

        return when (event.keyCode) {
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_SEARCH -> isKioskModeEnabled // Only consume these events in kiosk mode
            KeyEvent.KEYCODE_BACK -> {
                // Allow back button if in external app
                if (isInExternalApp) {
                    returnToVipApp()
                    true
                } else if (isKioskModeEnabled) {
                    true // Consume back button in our app when in kiosk mode
                } else {
                    super.dispatchKeyEvent(event) // Let system handle it when not in kiosk mode
                }
            }
            // Allow volume buttons to pass through
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_VOLUME_MUTE -> super.dispatchKeyEvent(event)
            else -> super.dispatchKeyEvent(event)
        }
    }

    // Add a way to exit kiosk mode (for you as the developer)
    fun disableKioskMode() {
        isKioskModeEnabled = false

        // Stop lock task if it was started
        try {
            stopLockTask()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Stop the monitor service
        stopKioskMonitorService()

        // Hide floating button if showing
        floatingButtonManager.hideFloatingButton()

        // Release wake lock
        if (::wakeLock.isInitialized && wakeLock.isHeld) {
            wakeLock.release()
        }

        // Restore system UI
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE

        // Show a toast to confirm exit
        Toast.makeText(this, "Kiosk mode disabled - you can now exit the app", Toast.LENGTH_LONG).show()
    }
}
