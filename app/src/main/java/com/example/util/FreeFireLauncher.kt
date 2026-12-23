package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.data.model.FreeFireStatus

object FreeFireLauncher {
    const val PKG_FREE_FIRE = "com.dts.freefireth"
    const val PKG_FREE_FIRE_MAX = "com.dts.freefiremax"

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun checkStatus(context: Context): FreeFireStatus {
        val pm = context.packageManager
        val ff = isPackageInstalled(pm, PKG_FREE_FIRE)
        val ffMax = isPackageInstalled(pm, PKG_FREE_FIRE_MAX)
        val preferred = when {
            ff -> PKG_FREE_FIRE
            ffMax -> PKG_FREE_FIRE_MAX
            else -> null
        }
        return FreeFireStatus(
            freeFireInstalled = ff,
            freeFireMaxInstalled = ffMax,
            installedPackage = preferred
        )
    }

    fun launch(context: Context, preferMax: Boolean = false): Boolean {
        val pm = context.packageManager
        val status = checkStatus(context)
        val targetPackage = when {
            preferMax && status.freeFireMaxInstalled -> PKG_FREE_FIRE_MAX
            status.freeFireInstalled -> PKG_FREE_FIRE
            status.freeFireMaxInstalled -> PKG_FREE_FIRE_MAX
            else -> return false
        }
        val launchIntent = pm.getLaunchIntentForPackage(targetPackage) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openPlayStore(context: Context, packageName: String = PKG_FREE_FIRE) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                // No browser available
            }
        }
    }
}
