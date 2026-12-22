package com.movtery.zalithlauncher.game.recording

import android.Manifest
import android.app.Notification
import android.content.pm.PackageManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.notification.NOTIFICATION_ID_RECORDING
import com.movtery.zalithlauncher.notification.NotificationChannelData
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "RecordingService"
private const val ACTION_START = "com.movtery.zalithlauncher.recording.START"
private const val ACTION_STOP = "com.movtery.zalithlauncher.recording.STOP"
private const val EXTRA_CODE = "code"
private const val EXTRA_DATA = "data"
private const val MAX_LONG_SIDE = 1280

/** Records the screen (video + microphone when permitted) with MediaProjection + MediaRecorder into [ScreenRecorder.dir]. */
class RecordingService : Service() {
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var recorder: MediaRecorder? = null
    private var file: File? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                //the foreground state with the mediaProjection type has to exist before the projection is created
                startForegroundNotification()
                val code = intent.getIntExtra(EXTRA_CODE, 0)
                val data = intent.getParcelableExtra<Intent>(EXTRA_DATA)
                if (data == null || !begin(code, data)) stopSelf()
            }
            else -> {
                end()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val notification: Notification = NotificationCompat.Builder(this, NotificationChannelData.RECORDING_CHANNEL.channelId)
            .setContentTitle(getString(R.string.recording_notification))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID_RECORDING, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIFICATION_ID_RECORDING, notification)
        }
    }

    @Suppress("DEPRECATION")
    private fun begin(code: Int, data: Intent): Boolean {
        if (ScreenRecorder.isRecording.value) return true
        return try {
            val metrics = DisplayMetrics()
            (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
            //downscale to at most 1280px on the long side: a native-size encode steals GPU/CPU from the game and causes lag
            val scale = minOf(1f, MAX_LONG_SIDE.toFloat() / maxOf(metrics.widthPixels, metrics.heightPixels))
            //encoders need even sizes
            val width = (metrics.widthPixels * scale).toInt() and 1.inv()
            val height = (metrics.heightPixels * scale).toInt() and 1.inv()
            val dpi = (metrics.densityDpi * scale).toInt().coerceAtLeast(1)

            val out = ScreenRecorder.newFile()
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this) else MediaRecorder()
            //microphone only: Android gives no recorder access to the game's own sound; no permission means video only
            val withAudio = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (withAudio) rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            if (withAudio) {
                rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                rec.setAudioEncodingBitRate(96_000)
                rec.setAudioSamplingRate(44_100)
            }
            rec.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            rec.setVideoSize(width, height)
            rec.setVideoFrameRate(30)
            rec.setVideoEncodingBitRate(4_000_000)
            rec.setOutputFile(out.absolutePath)
            rec.prepare()

            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val proj = manager.getMediaProjection(code, data) ?: error("MediaProjection unavailable")
            //Android 14+ requires a callback to be registered before the virtual display is created
            proj.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    end()
                    stopSelf()
                }
            }, null)
            display = proj.createVirtualDisplay(
                "ZLRecording", width, height, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, rec.surface, null, null
            )
            rec.start()

            projection = proj
            recorder = rec
            file = out
            ScreenRecorder.setRecording(true)
            true
        } catch (e: Exception) {
            Logger.error(TAG, "Failed to start recording", e)
            end()
            false
        }
    }

    private fun end() {
        val rec = recorder
        recorder = null
        try {
            rec?.stop()
        } catch (e: RuntimeException) {
            //stop() throws when nothing was recorded; the empty file is useless
            file?.delete()
        }
        rec?.release()
        display?.release()
        display = null
        projection?.stop()
        projection = null
        file = null
        ScreenRecorder.setRecording(false)
    }

    override fun onDestroy() {
        end()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context, resultCode: Int, data: Intent) {
            context.startForegroundService(
                Intent(context, RecordingService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_CODE, resultCode)
                    .putExtra(EXTRA_DATA, data)
            )
        }

        fun stop(context: Context) {
            context.startService(Intent(context, RecordingService::class.java).setAction(ACTION_STOP))
        }
    }
}
