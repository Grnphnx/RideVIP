package com.grnphnx.ridevip

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class KioskDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d("KioskDeviceAdmin", "Device admin enabled")
        Toast.makeText(context, "RideVIP Kiosk Mode enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d("KioskDeviceAdmin", "Device admin disabled")
        Toast.makeText(context, "RideVIP Kiosk Mode disabled", Toast.LENGTH_SHORT).show()
    }

    companion object {
        fun isDeviceAdminActive(context: Context): Boolean {
            val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
            return devicePolicyManager.isAdminActive(getComponentName(context))
        }

        fun getComponentName(context: Context): android.content.ComponentName {
            return android.content.ComponentName(context, KioskDeviceAdminReceiver::class.java)
        }
    }
}
