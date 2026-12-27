package com.akslabs.circletosearch.utils

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import com.akslabs.circletosearch.NativeContextualSearchActivity
import com.akslabs.circletosearch.OverlayActivity
import com.akslabs.circletosearch.data.BitmapRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object NativeTriggerController {
    private val ocrScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var instantScanJob: Job? = null

    fun isNativeOverrideEnabled(context: Context): Boolean {
        return runCatching {
            val component = ComponentName(context, NativeContextualSearchActivity::class.java)
            context.packageManager.getComponentEnabledSetting(component) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }.getOrDefault(false)
    }

    fun setNativeOverrideEnabled(context: Context, enabled: Boolean): Boolean {
        return runCatching {
            val component = ComponentName(context, NativeContextualSearchActivity::class.java)
            val newState = if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            context.packageManager.setComponentEnabledSetting(
                component,
                newState,
                PackageManager.DONT_KILL_APP
            )
            true
        }.getOrDefault(false)
    }

    fun deliverNativeScreenshotAndLaunch(context: Context, rawBitmap: Bitmap) {
        if (rawBitmap.isRecycled) return
        val appContext = context.applicationContext
        val copy = if (!rawBitmap.isMutable && rawBitmap.config == Bitmap.Config.ARGB_8888) {
            rawBitmap
        } else {
            runCatching {
                rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
            }.getOrNull() ?: return
        }

        BitmapRepository.clear()
        BitmapRepository.setScreenshot(copy)

        val ocrScanState = InstantOcrStore.beginScan(copy)

        val overlayIntent = Intent(appContext, OverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        appContext.startActivity(overlayIntent)

        instantScanJob?.cancel()
        instantScanJob = ocrScope.launch {
            delay(120L)
            val output = InstantOcrScanner.scan(appContext, copy) { ocrScanState.regions = it }
            ocrScanState.words = output?.words
            ocrScanState.detection = output?.detection ?: emptyList()
            ocrScanState.done = true
        }
    }
}
