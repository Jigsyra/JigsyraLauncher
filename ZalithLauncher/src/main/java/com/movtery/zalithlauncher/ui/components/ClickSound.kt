package com.movtery.zalithlauncher.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import com.movtery.zalithlauncher.R

/** UI click sounds; [toggle] marks a switch tap so the generic tap sound is skipped for it */
object ClickSound {
    private var pool: SoundPool? = null
    private var click = 0
    private var toggleId = 0
    private var lastToggle = 0L

    fun init(context: Context) {
        if (pool != null) return
        pool = SoundPool.Builder().setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            ).build().also {
                click = it.load(context.applicationContext, R.raw.click_stereo, 1)
                toggleId = it.load(context.applicationContext, R.raw.ui_click_one, 1)
            }
    }

    fun click() {
        if (SystemClock.uptimeMillis() - lastToggle < 150) return
        pool?.play(click, 1f, 1f, 1, 0, 1f)
    }

    fun toggle() {
        lastToggle = SystemClock.uptimeMillis()
        pool?.play(toggleId, 1f, 1f, 1, 0, 1f)
    }
}

/** plays the click sound when a tap (press and release without dragging) was handled by something clickable */
fun Modifier.clickSound(): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var moved = false
        while (true) {
            val e = awaitPointerEvent(PointerEventPass.Final)
            val c = e.changes.firstOrNull { it.id == down.id } ?: break
            if (c.positionChange().getDistance() > viewConfiguration.touchSlop) moved = true
            //a clickable consumes the release, a bare background does not: sound only for the former
            if (c.changedToUpIgnoreConsumed()) { if (!moved && c.isConsumed) ClickSound.click(); break }
            if (!c.pressed) break
        }
    }
}
