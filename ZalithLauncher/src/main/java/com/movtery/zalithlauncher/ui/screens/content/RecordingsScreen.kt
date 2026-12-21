package com.movtery.zalithlauncher.ui.screens.content

import android.text.format.DateUtils
import android.text.format.Formatter
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.recording.ScreenRecorder
import com.movtery.zalithlauncher.ui.components.LenisFling
import com.movtery.zalithlauncher.ui.components.zoomFadeIn
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import java.io.File

/** Recorded videos: tap to play inside the launcher (also used by the in-game dialog), delete with the bin. */
@Composable
fun RecordingsPanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val recording by ScreenRecorder.isRecording.collectAsState()
    var files by remember { mutableStateOf<List<File>?>(null) }
    var playing by remember { mutableStateOf<File?>(null) }

    //reload at start and whenever a recording ends
    LaunchedEffect(recording) { files = ScreenRecorder.list() }

    Column(modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val list = files
        when {
            list == null -> Text(stringResource(R.string.generic_loading))
            list.isEmpty() -> Text(stringResource(R.string.recordings_empty))
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), flingBehavior = LenisFling) {
                items(list, key = { it.name }) { file ->
                    Surface(
                        onClick = { playing = file },
                        modifier = Modifier.fillMaxWidth().zoomFadeIn(0.95f),
                        shape = MaterialTheme.shapes.large,
                        color = itemColor(),
                        contentColor = onItemColor()
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(painterResource(R.drawable.ic_play_arrow_filled), contentDescription = null)
                            Column(Modifier.weight(1f)) {
                                Text(file.nameWithoutExtension, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    Formatter.formatShortFileSize(context, file.length()) + " · " +
                                            DateUtils.getRelativeTimeSpanString(file.lastModified()),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            IconButton(onClick = {
                                file.delete()
                                files = ScreenRecorder.list()
                            }) {
                                Icon(painterResource(R.drawable.ic_delete_outlined), contentDescription = stringResource(R.string.generic_delete))
                            }
                        }
                    }
                }
            }
        }
    }

    playing?.let { RecordingPlayerDialog(it) { playing = null } }
}

@Composable
fun RecordingPlayerDialog(file: File, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val controller = MediaController(ctx)
                        controller.setAnchorView(this)
                        setMediaController(controller)
                        setVideoPath(file.absolutePath)
                        setOnPreparedListener { start() }
                    }
                },
                onRelease = { it.stopPlayback() }
            )
        }
    }
}

/** In-game: the same list inside a dialog */
@Composable
fun RecordingsDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxSize(0.9f),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column {
                Text(
                    stringResource(R.string.recordings_title),
                    modifier = Modifier.padding(start = 20.dp, top = 16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                RecordingsPanel(Modifier.weight(1f))
            }
        }
    }
}
