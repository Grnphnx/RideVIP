package com.grnphnx.ridevip

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Toast

object ExternalAppLauncher {

    fun launchApp(context: Context, packageName: String, onSuccess: () -> Unit = {}, onFailure: () -> Unit = {}) {
        try {
            Log.d("ExternalAppLauncher", "Attempting to launch $packageName")

            // Check if we have overlay permission
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(context)) {
                Log.w("ExternalAppLauncher", "No overlay permission - requesting it")
                Toast.makeText(context, "Please grant overlay permission for full functionality",
                    Toast.LENGTH_LONG).show()

                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                onFailure()
                return
            }

            // Wait a moment before launching the app
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    // Check if app is installed
                    val packageManager = context.packageManager
                    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

                    if (launchIntent != null) {
                        // Add flags to ensure proper handling
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

                        // Start the activity
                        context.startActivity(launchIntent)

                        // Log success
                        Log.d("ExternalAppLauncher", "Successfully launched $packageName")

                        // Call success callback
                        onSuccess()
                    } else {
                        // App not installed, open Play Store
                        Log.d("ExternalAppLauncher", "$packageName not installed, opening Play Store")
                        openPlayStore(context, packageName)
                        onFailure()
                    }
                } catch (e: Exception) {
                    Log.e("ExternalAppLauncher", "Error in delayed launch: ${e.message}", e)
                    onFailure()
                }
            }, 500) // 500ms delay
        } catch (e: Exception) {
            // Log the error
            Log.e("ExternalAppLauncher", "Error launching app: ${e.message}", e)

            // Show error message
            Toast.makeText(context, "Could not open app: ${e.message}", Toast.LENGTH_SHORT).show()

            // Call failure callback
            onFailure()
        }
    }

    private fun openPlayStore(context: Context, packageName: String) {
        try {
            val playStoreIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("market://details?id=$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(playStoreIntent)
        } catch (e: Exception) {
            // If Play Store app is not available, open in browser
            val webIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        }
    }
}
