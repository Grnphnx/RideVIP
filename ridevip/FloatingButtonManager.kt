package com.grnphnx.ridevip

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import androidx.core.content.ContextCompat

class FloatingButtonManager(private val context: Context) {
    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var isShowing = false

    fun showFloatingButton(onReturnClick: () -> Unit) {
        if (isShowing) return

        try {
            windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            try {
                // Try to inflate the layout resource
                val inflater = LayoutInflater.from(context)
                floatingView = inflater.inflate(R.layout.floating_button, null)

                val returnButton = floatingView?.findViewById<ImageButton>(R.id.floating_button)
                returnButton?.setOnClickListener {
                    onReturnClick()
                    hideFloatingButton()
                }
            } catch (e: Exception) {
                // If layout resource not found, create a simple button programmatically
                val button = Button(context).apply {
                    text = "Return"
                    setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark))
                    alpha = 0.8f
                    setOnClickListener {
                        onReturnClick()
                        hideFloatingButton()
                    }
                }

                floatingView = FrameLayout(context).apply {
                    addView(button)
                }
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )

            // Position in top-left corner
            params.gravity = Gravity.TOP or Gravity.START
            params.x = 16  // Small margin from left edge
            params.y = 16  // Small margin from top edge

            windowManager?.addView(floatingView, params)
            isShowing = true
        } catch (e: Exception) {
            // Catch any exceptions that might occur during the entire process
            Log.e("FloatingButton", "Error showing floating button: ${e.message}", e)
        }
    }

    fun hideFloatingButton() {
        if (!isShowing) return

        try {
            windowManager?.removeView(floatingView)
        } catch (e: Exception) {
            Log.e("FloatingButton", "Error hiding floating button: ${e.message}", e)
        }
        floatingView = null
        isShowing = false
    }

    // Check if the button is currently showing
    fun isButtonShowing(): Boolean {
        return isShowing
    }
}
