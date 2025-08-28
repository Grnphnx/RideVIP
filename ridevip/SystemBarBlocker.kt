package com.grnphnx.ridevip

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout

/**
 * Creates transparent overlays that block access to system UI elements
 * while still allowing interaction with the app underneath
 */
class SystemBarBlocker(private val context: Context) {
    private var windowManager: WindowManager? = null
    private var topOverlay: View? = null
    private var bottomOverlay: View? = null
    private var leftEdgeOverlay: View? = null
    private var rightEdgeOverlay: View? = null
    private var isShowing = false

    fun showBlocker() {
        if (isShowing) return

        try {
            // Check for overlay permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                Log.e("SystemBarBlocker", "Cannot show blocker - no overlay permission")
                return
            }

            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            // Create overlays for all edges of the screen
            createTopOverlay()
            createBottomOverlay()
            createLeftEdgeOverlay()
            createRightEdgeOverlay()

            isShowing = true
            Log.d("SystemBarBlocker", "System bar blocker shown")
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error showing system bar blocker: ${e.message}", e)
        }
    }

    private fun createTopOverlay() {
        // Create a view that covers the status bar area and intercepts touches
        val statusBarHeight = getStatusBarHeight()
        topOverlay = FrameLayout(context).apply {
            // Make it completely transparent
            setBackgroundColor(android.graphics.Color.TRANSPARENT)

            // Intercept all touch events in this area
            setOnTouchListener { _, event ->
                // Block all touches in the status bar area
                Log.d("SystemBarBlocker", "Blocked status bar touch")
                true
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            statusBarHeight + 50, // Add extra height to ensure coverage
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP

        try {
            windowManager?.addView(topOverlay, params)
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error adding top overlay: ${e.message}", e)
        }
    }

    private fun createBottomOverlay() {
        // Create a view that covers the navigation bar area and intercepts touches
        val navBarHeight = getNavigationBarHeight()
        bottomOverlay = FrameLayout(context).apply {
            // Make it completely transparent
            setBackgroundColor(android.graphics.Color.TRANSPARENT)

            // Intercept all touch events in this area
            setOnTouchListener { _, event ->
                // Block all touches in the navigation bar area
                Log.d("SystemBarBlocker", "Blocked navigation bar touch")
                true
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            navBarHeight + 50, // Add extra height to ensure coverage
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.BOTTOM

        try {
            windowManager?.addView(bottomOverlay, params)
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error adding bottom overlay: ${e.message}", e)
        }
    }

    private fun createLeftEdgeOverlay() {
        // Create a thin overlay on the left edge to block edge swipes
        leftEdgeOverlay = FrameLayout(context).apply {
            // Make it completely transparent
            setBackgroundColor(android.graphics.Color.TRANSPARENT)

            // Intercept all touch events in this area
            setOnTouchListener { _, event ->
                // Block all touches on the left edge
                Log.d("SystemBarBlocker", "Blocked left edge touch")
                true
            }
        }

        val params = WindowManager.LayoutParams(
            50, // Width in pixels - increased for better coverage
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.LEFT

        try {
            windowManager?.addView(leftEdgeOverlay, params)
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error adding left edge overlay: ${e.message}", e)
        }
    }

    private fun createRightEdgeOverlay() {
        // Create a thin overlay on the right edge to block edge swipes
        rightEdgeOverlay = FrameLayout(context).apply {
            // Make it completely transparent
            setBackgroundColor(android.graphics.Color.TRANSPARENT)

            // Intercept all touch events in this area
            setOnTouchListener { _, event ->
                // Block all touches on the right edge
                Log.d("SystemBarBlocker", "Blocked right edge touch")
                true
            }
        }

        val params = WindowManager.LayoutParams(
            50, // Width in pixels - increased for better coverage
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.RIGHT

        try {
            windowManager?.addView(rightEdgeOverlay, params)
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error adding right edge overlay: ${e.message}", e)
        }
    }

    private fun getStatusBarHeight(): Int {
        val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            context.resources.getDimensionPixelSize(resourceId)
        } else {
            // Default fallback height
            100 // Increased from 50 to ensure coverage
        }
    }

    private fun getNavigationBarHeight(): Int {
        val resourceId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            context.resources.getDimensionPixelSize(resourceId)
        } else {
            // Default fallback height
            150 // Increased from 80 to ensure coverage
        }
    }

    fun hideBlocker() {
        if (!isShowing) return

        try {
            // Remove all views we've added
            if (topOverlay != null) {
                windowManager?.removeView(topOverlay)
                topOverlay = null
            }

            if (bottomOverlay != null) {
                windowManager?.removeView(bottomOverlay)
                bottomOverlay = null
            }

            if (leftEdgeOverlay != null) {
                windowManager?.removeView(leftEdgeOverlay)
                leftEdgeOverlay = null
            }

            if (rightEdgeOverlay != null) {
                windowManager?.removeView(rightEdgeOverlay)
                rightEdgeOverlay = null
            }

            isShowing = false
            Log.d("SystemBarBlocker", "System bar blocker hidden")
        } catch (e: Exception) {
            Log.e("SystemBarBlocker", "Error hiding system bar blocker: ${e.message}", e)
        }
    }

    fun isBlockerShowing(): Boolean {
        return isShowing
    }
}
