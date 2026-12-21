package com.movtery.zalithlauncher.game.recording

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import com.movtery.zalithlauncher.path.PathManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Screen recordings live in `files/recordings`; the recording itself runs in [RecordingService] (game process). */
object ScreenRecorder {
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    internal fun setRecording(value: Boolean) {
        _isRecording.value = value
    }

    fun dir(): File = File(PathManager.DIR_FILES_EXTERNAL, "recordings").apply { mkdirs() }

    fun newFile(): File {
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(dir(), "rec_$name.mp4")
    }

    fun list(): List<File> =
        dir().listFiles { f -> f.isFile && f.extension == "mp4" }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

    /** the system consent dialog; its result goes to [onPermissionResult] */
    fun permissionIntent(context: Context): Intent =
        (context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager).createScreenCaptureIntent()

    fun onPermissionResult(context: Context, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK || data == null) return
        RecordingService.start(context, resultCode, data)
    }

    fun stop(context: Context) = RecordingService.stop(context)
}
