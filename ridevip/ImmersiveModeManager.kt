package com.grnphnx.ridevip

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.util.Log

/**
 * Manages immersive mode to hide system UI elements like navigation bar and status bar
 */
class ImmersiveModeManger(private val activity: Activity) {

    private var isImmersiveModeEnabled = false

    /**
     * Enable immersive mode to hide system UI
     */
    fun enableImmersiveMode() {
        if (isImmersiveModeEnabled) return

        try {
            // Keep screen on
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // For Android 11+ (API 30+)
                activity.window.setDecorFitsSystemWindows(false)

                // Only try to access the insetsController if the window is ready
                activity.window.decorView.post {
                    try {
                        val controller = activity.window.insetsController
                        if (controller != null) {
                            controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                            controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        } else {
                            Log.e("ImmersiveModeManger", "Window insetsController is null")
                        }
                    } catch (e: Exception) {
                        Log.e("ImmersiveModeManger", "Error setting immersive mode: ${e.message}")
                    }
                }
            } else {
                // For older Android versions
                @Suppress("DEPRECATION")
                activity.window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
            }

            isImmersiveModeEnabled = true
        } catch (e: Exception) {
            Log.e("ImmersiveModeManger", "Error enabling immersive mode: ${e.message}")
        }
    }

    /**
     * Disable immersive mode and show system UI
     */
    fun disableImmersiveMode() {
        if (!isImmersiveModeEnabled) return

        try {
            // Allow screen to turn off
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // For Android 11+ (API 30+)
                activity.window.setDecorFitsSystemWindows(true)

                // Only try to access the insetsController if the window is ready
                activity.window.decorView.post {
                    try {
                        val controller = activity.window.insetsController
                        if (controller != null) {
                            controller.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                            controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_BARS_BY_TOUCH
                        }
                    } catch (e: Exception) {
                        Log.e("ImmersiveModeManger", "Error disabling immersive mode: ${e.message}")
                    }
                }
            } else {
                // For older Android versions
                @Suppress("DEPRECATION")
                activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            }

            isImmersiveModeEnabled = false
        } catch (e: Exception) {
            Log.e("ImmersiveModeManger", "Error disabling immersive mode: ${e.message}")
        }
    }

    /**
     * Check if immersive mode is currently enabled
     */
    fun isEnabled(): Boolean {
        return isImmersiveModeEnabled
    }

    /**
     * Update immersive mode (call this in onWindowFocusChanged)
     */
    fun onWindowFocusChanged(hasFocus: Boolean) {
        if (hasFocus && isImmersiveModeEnabled) {
            enableImmersiveMode()
        }
    }
}
