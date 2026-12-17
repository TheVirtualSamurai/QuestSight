package com.tj.questsight

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import kotlinx.coroutines.*
import java.io.ByteArrayOutputStream

class CaptureService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_RESULT_DATA = "resultData"
        const val ACTION_STOP = "STOP"
        const val ACTION_SET_FULL_VISION = "SET_FULL_VISION"
        const val EXTRA_FULL_VISION = "fullVision"
    }

    private var reader: ImageReader? = null
    private var projection: MediaProjection? = null
    private var virtualDisplay: android.hardware.display.VirtualDisplay? = null

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var visionJob: Job? = null

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            virtualDisplay?.release()
            reader?.close()
            virtualDisplay = null
            reader = null
            projection = null
            CaptureStore.latestJpeg = null
            CaptureStore.sharingActive = false
            CaptureStore.fullVisionStatus = "Screen sharing stopped"
            visionJob?.cancel()
        }
    }

    override fun onCreate() {
        super.onCreate()

        val channelId = "capture"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                channelId,
                "QuestSight vision",
                NotificationManager.IMPORTANCE_LOW
            )
        )

        val stopIntent = Intent(this, CaptureService::class.java).setAction(ACTION_STOP)
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("QuestSight vision is active")
            .setContentText("Headset screen capture is running")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .addAction(
                Notification.Action.Builder(
                    null,
                    "Stop",
                    stopPendingIntent
                ).build()
            )
            .build()

        startForeground(7, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopCapture()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_SET_FULL_VISION -> {
                val enabled = intent.getBooleanExtra(EXTRA_FULL_VISION, false)
                SecureSettings(this).saveFullVision(enabled)
                CaptureStore.fullVisionEnabled = enabled

                if (enabled) {
                    CaptureStore.fullVisionStatus =
                        if (CaptureStore.sharingActive) "Full Vision watching" else "Full Vision waiting for sharing"
                    startVisionLoop()
                } else {
                    CaptureStore.fullVisionStatus = "On-demand vision"
                    visionJob?.cancel()
                    visionJob = null
                }
                return START_STICKY
            }
        }

        if (projection != null) return START_STICKY

        val resultCode =
            intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                ?: Activity.RESULT_CANCELED

        @Suppress("DEPRECATION")
        val resultData =
            intent?.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                ?: return START_NOT_STICKY

        val manager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        val mediaProjection = manager.getMediaProjection(resultCode, resultData)
        projection = mediaProjection

        mediaProjection.registerCallback(
            projectionCallback,
            Handler(Looper.getMainLooper())
        )

        val width = 1280
        val height = 720
        val density = resources.displayMetrics.densityDpi

        reader = ImageReader.newInstance(
            width,
            height,
            PixelFormat.RGBA_8888,
            2
        )

        virtualDisplay = mediaProjection.createVirtualDisplay(
            "QuestSightCapture",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader!!.surface,
            null,
            null
        )

        reader!!.setOnImageAvailableListener({ imageReader ->
            val image = imageReader.acquireLatestImage()
                ?: return@setOnImageAvailableListener

            try {
                val plane = image.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * width
                val paddedWidth = width + rowPadding / pixelStride

                val paddedBitmap =
                    Bitmap.createBitmap(
                        paddedWidth,
                        height,
                        Bitmap.Config.ARGB_8888
                    )

                paddedBitmap.copyPixelsFromBuffer(buffer)

                val croppedBitmap =
                    Bitmap.createBitmap(
                        paddedBitmap,
                        0,
                        0,
                        width,
                        height
                    )

                val output = ByteArrayOutputStream()
                croppedBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    78,
                    output
                )

                CaptureStore.latestJpeg = output.toByteArray()
                CaptureStore.sharingActive = true

                croppedBitmap.recycle()
                paddedBitmap.recycle()
            } finally {
                image.close()
            }
        }, null)

        val settings = SecureSettings(this)
        CaptureStore.fullVisionEnabled = settings.getFullVision()
        CaptureStore.fullVisionStatus =
            if (CaptureStore.fullVisionEnabled) "Full Vision starting…" else "On-demand vision"

        if (CaptureStore.fullVisionEnabled) {
            startVisionLoop()
        }

        return START_STICKY
    }

    private fun startVisionLoop() {
        if (!CaptureStore.fullVisionEnabled) return
        if (visionJob?.isActive == true) return

        visionJob = serviceScope.launch {
            // Five seconds is deliberate: Full Vision is continuous sampling,
            // not a raw video upload.
            while (isActive && CaptureStore.fullVisionEnabled) {
                delay(5_000)

                if (!CaptureStore.sharingActive) {
                    CaptureStore.fullVisionStatus = "Full Vision waiting for sharing"
                    continue
                }

                val settings = SecureSettings(this@CaptureService)
                val endpoint = AiProviders.resolve(settings)
                val frame = CaptureStore.latestJpeg?.copyOf()

                if (
                    (endpoint.apiKey.isBlank() && endpoint.provider.id != AiProviders.CUSTOM) ||
                    frame == null
                ) {
                    CaptureStore.fullVisionStatus = "Full Vision waiting"
                    continue
                }

                CaptureStore.fullVisionStatus = "Full Vision watching…"

                try {
                    val observation = AiClient.observe(
                        context = this@CaptureService,
                        endpoint = endpoint,
                        fallbacks = AiProviders.freeFallbacks(settings, endpoint),
                        jpeg = frame,
                        recentMemory = CaptureStore.visualMemory()
                    )
                    CaptureStore.addObservation(observation)
                    CaptureStore.fullVisionStatus = "Full Vision watching"
                } catch (e: Exception) {
                    CaptureStore.fullVisionStatus =
                        "Full Vision error: ${e.message ?: "request failed"}"
                    delay(5_000)
                }
            }
        }
    }

    private fun stopCapture() {
        visionJob?.cancel()
        visionJob = null

        virtualDisplay?.release()
        virtualDisplay = null

        reader?.close()
        reader = null

        projection?.let { mediaProjection ->
            try {
                mediaProjection.unregisterCallback(projectionCallback)
            } catch (_: Exception) {
            }
            try {
                mediaProjection.stop()
            } catch (_: Exception) {
            }
        }

        projection = null
        CaptureStore.latestJpeg = null
        CaptureStore.sharingActive = false
        CaptureStore.fullVisionStatus = "Screen sharing stopped"
    }

    override fun onDestroy() {
        stopCapture()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
