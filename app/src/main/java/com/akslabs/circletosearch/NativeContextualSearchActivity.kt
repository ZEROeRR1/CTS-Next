package com.akslabs.circletosearch

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.HardwareBuffer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.util.Log
import com.akslabs.circletosearch.utils.NativeTriggerController
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer

/**
 * Receives Android's native ACTION_LAUNCH_CONTEXTUAL_SEARCH intent with the OS-captured
 * screenshot (respecting stock FLAG_SECURE handling for banking/private apps) and hands
 * it directly to OverlayActivity without using root or Accessibility.
 */
class NativeContextualSearchActivity : Activity() {

    companion object {
        private const val TAG = "CTS-NativeEntry"
        private const val EXTRA_SCREENSHOT = "android.app.contextualsearch.extra.SCREENSHOT"
        private const val EXTRA_TOKEN = "android.app.contextualsearch.extra.TOKEN"
        private const val TOKEN_TIMEOUT_MS = 1500L
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val handled = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleLaunchIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handled.set(false)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        if (launchIntent == null) {
            finishSilently()
            return
        }

        val directBitmap = extractBitmap(launchIntent.extras)
        if (directBitmap != null) {
            if (handled.compareAndSet(false, true)) {
                NativeTriggerController.deliverNativeScreenshotAndLaunch(this, directBitmap)
                finishSilently()
            }
            return
        }

        val token = extractParcelable(launchIntent.extras, EXTRA_TOKEN, Parcelable::class.java)
        if (token != null) {
            requestStateFromToken(token)
            return
        }

        Log.w(TAG, "Contextual search intent contained no screenshot or callback token.")
        finishSilently()
    }

    private fun requestStateFromToken(token: Parcelable) {
        val timeoutRunnable = Runnable {
            if (handled.compareAndSet(false, true)) {
                Log.w(TAG, "Timed out waiting for ContextualSearchState screenshot.")
                finishSilently()
            }
        }
        mainHandler.postDelayed(timeoutRunnable, TOKEN_TIMEOUT_MS)

        try {
            val method = token.javaClass.getMethod(
                "getContextualSearchState",
                Executor::class.java,
                Consumer::class.java
            )
            val executor = Executor { command -> mainHandler.post(command) }
            val consumer = Consumer<Any?> { state ->
                mainHandler.removeCallbacks(timeoutRunnable)
                if (!handled.compareAndSet(false, true)) return@Consumer

                val stateExtras = runCatching {
                    state?.javaClass?.getMethod("getExtras")?.invoke(state) as? Bundle
                }.getOrNull()

                val bitmap = extractBitmap(stateExtras)
                if (bitmap != null) {
                    NativeTriggerController.deliverNativeScreenshotAndLaunch(this, bitmap)
                } else {
                    Log.w(TAG, "ContextualSearchState returned no screenshot (e.g. blocked by stock privacy).")
                }
                finishSilently()
            }
            method.invoke(token, executor, consumer)
        } catch (t: Throwable) {
            mainHandler.removeCallbacks(timeoutRunnable)
            Log.e(TAG, "Failed to invoke CallbackToken.getContextualSearchState", t)
            if (handled.compareAndSet(false, true)) {
                finishSilently()
            }
        }
    }

    private fun extractBitmap(extras: Bundle?): Bitmap? {
        if (extras == null) return null

        val bmp = extractParcelable(extras, EXTRA_SCREENSHOT, Bitmap::class.java)
        if (bmp != null) return bmp

        val hwBuffer = extractParcelable(extras, EXTRA_SCREENSHOT, HardwareBuffer::class.java)
        if (hwBuffer != null) {
            return try {
                Bitmap.wrapHardwareBuffer(hwBuffer, null)?.copy(Bitmap.Config.ARGB_8888, false)
            } finally {
                hwBuffer.close()
            }
        }

        return null
    }

    @Suppress("DEPRECATION")
    private fun <T : Parcelable> extractParcelable(
        extras: Bundle?,
        key: String,
        clazz: Class<T>
    ): T? {
        if (extras == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(key, clazz)
            } else {
                extras.getParcelable(key) as? T
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun finishSilently() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }
}
