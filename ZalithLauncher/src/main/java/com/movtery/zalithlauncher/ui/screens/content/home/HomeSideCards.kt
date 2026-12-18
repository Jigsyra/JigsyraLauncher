package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import com.movtery.zalithlauncher.setting.launcherMMKV
import kotlin.math.roundToInt
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.components.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.PlayTimeRepository
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarkdownView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale

private const val CHANGELOG_URL = "https://raw.githubusercontent.com/Star1xr/ZalithLauncher2Plus/refs/heads/main/CHANGELOGS_UPDATE.md"

private const val ORDER_KEY = "home_card_order"

/** a saved order is valid only if it is a permutation of 0..3, anything else falls back to the default */
internal fun parseOrder(saved: String?): List<Int> =
    saved?.split(',')?.mapNotNull { it.toIntOrNull() }
        ?.takeIf { it.sorted() == listOf(0, 1, 2, 3) } ?: listOf(0, 1, 2, 3)

private fun loadOrder(): List<Int> = parseOrder(launcherMMKV().getString(ORDER_KEY, null))

/**
 * 2x2 square cards, bottom-left aligned: weekly chart, today, changelog, latest log.
 * Long-press a card and drag it onto another slot to swap; the order is saved.
 */
@Composable
fun HomeCardGrid(
    onNavigateToStats: () -> Unit,
    onNavigateToPlayTimeStats: () -> Unit,
    onNavigateToLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val names = remember(versions) { versions.map { it.getVersionName() } }
    var order by remember { mutableStateOf(loadOrder()) }

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.BottomStart) {
        val gap = 2.dp
        val size = minOf((maxHeight - gap) / 2, (maxWidth - gap) / 2)
        val cellPx = with(LocalDensity.current) { (size + gap).toPx() }
        Box(Modifier.size(size * 2 + gap)) {
            order.forEachIndexed { slot, card ->
                key(card) {
                    val currentSlot by rememberUpdatedState(slot)
                    var drag by remember { mutableStateOf(Offset.Zero) }
                    var dragging by remember { mutableStateOf(false) }
                    val base by animateIntOffsetAsState(
                        IntOffset((slot % 2 * cellPx).roundToInt(), (slot / 2 * cellPx).roundToInt()),
                        label = "slot"
                    )
                    val cardModifier = Modifier
                        .offset { if (dragging) IntOffset(base.x + drag.x.roundToInt(), base.y + drag.y.roundToInt()) else base }
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { scaleX = if (dragging) 1.05f else 1f; scaleY = scaleX }
                        .size(size)
                        .pointerInput(Unit) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { dragging = true },
                                onDrag = { change, delta -> change.consume(); drag += delta },
                                onDragEnd = {
                                    val col = ((currentSlot % 2 * cellPx + drag.x + cellPx / 2) / cellPx).toInt().coerceIn(0, 1)
                                    val row = ((currentSlot / 2 * cellPx + drag.y + cellPx / 2) / cellPx).toInt().coerceIn(0, 1)
                                    val target = row * 2 + col
                                    if (target != currentSlot) {
                                        order = order.toMutableList().also { it[currentSlot] = it[target].also { _ -> it[target] = it[currentSlot] } }
                                        launcherMMKV().putString(ORDER_KEY, order.joinToString(","))
                                    }
                                    dragging = false; drag = Offset.Zero
                                },
                                onDragCancel = { dragging = false; drag = Offset.Zero }
                            )
                        }
                    //outer corners round, the corners that face the neighbours nearly straight
                    val o = 28.dp
                    val i = 4.dp
                    //corners animate with the slot change instead of snapping while the card slides
                    val shape = RoundedCornerShape(
                        topStart = animateDpAsState(if (slot == 0) o else i, label = "c0").value,
                        topEnd = animateDpAsState(if (slot == 1) o else i, label = "c1").value,
                        bottomStart = animateDpAsState(if (slot == 2) o else i, label = "c2").value,
                        bottomEnd = animateDpAsState(if (slot == 3) o else i, label = "c3").value
                    )
                    when (card) {
                        0 -> WeeklyChartCard(cardModifier, shape, names, onNavigateToStats)
                        1 -> TodayCard(cardModifier, shape, names, onNavigateToPlayTimeStats)
                        2 -> PlusChangelogCard(cardModifier, shape)
                        else -> LatestLogCard(cardModifier, shape, onNavigateToLog)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyChartCard(modifier: Modifier, shape: Shape, names: List<String>, onClick: () -> Unit) {
    //re-read every few seconds: the game process adds time while it runs
    val week by produceState(emptyList<Pair<String, Long>>(), names) {
        while (true) {
            value = PlayTimeRepository.lastNDays(7).reversed()
                .map { it to PlayTimeRepository.getDailyTotalPlayTime(it, names) }
            kotlinx.coroutines.delay(5_000)
        }
    }
    val max = (week.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
    val labels = remember(week) {
        val out = SimpleDateFormat("EEE", Locale.getDefault())
        val inn = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        week.map { (d, _) -> inn.parse(d)?.let(out::format) ?: d.takeLast(5) }
    }
    BackgroundCard(modifier = modifier, shape = shape, realGlass = true, onClick = onClick) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                week.forEachIndexed { i, (_, ms) ->
                    val f = ms.toFloat() / max
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text("%.1f".format(PlayTimeRepository.hours(ms)), fontSize = 10.sp, modifier = Modifier.alpha(0.8f), maxLines = 1, softWrap = false)
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier.fillMaxWidth(0.55f).weight(f.coerceAtLeast(0.03f))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f + 0.6f * f), RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.weight((1f - f).coerceAtLeast(0.001f)))
                        Spacer(Modifier.height(2.dp))
                        Text(labels.getOrElse(i) { "" }, fontSize = 10.sp, modifier = Modifier.alpha(0.6f), maxLines = 1, softWrap = false)
                    }
                }
            }
            Text(
                stringResource(R.string.stats_play_time_graph),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.fillMaxWidth().alpha(0.6f).padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun TodayCard(modifier: Modifier, shape: Shape, names: List<String>, onClick: () -> Unit) {
    val todayMs by produceState(0L, names) {
        while (true) {
            value = PlayTimeRepository.getDailyTotalPlayTime(PlayTimeRepository.today(), names)
            kotlinx.coroutines.delay(5_000)
        }
    }
    BackgroundCard(modifier = modifier, shape = shape, realGlass = true, onClick = onClick) {
        Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("%.1f h".format(PlayTimeRepository.hours(todayMs)), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.stats_today), style = MaterialTheme.typography.labelSmall, modifier = Modifier.alpha(0.7f))
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.stats_statistics),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.stats_click_for_more),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LatestLogCard(modifier: Modifier, shape: Shape, onNavigateToLog: (String) -> Unit) {
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val file: File? = remember(version) { version?.getLatestLog() }
    //only the head of the log is read, and off the main thread
    val head by produceState<String?>(null, file) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                file?.takeIf { it.exists() }?.bufferedReader()?.use { r ->
                    val buf = CharArray(2000)
                    String(buf, 0, r.read(buf).coerceAtLeast(0))
                }
            }.getOrNull()
        }
    }
    val exists = head != null
    BackgroundCard(
        modifier = modifier,
        shape = shape,
        realGlass = true,
        enabled = exists,
        onClick = { file?.absolutePath?.let(onNavigateToLog) }
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text(stringResource(R.string.stats_last_log), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            if (!exists) {
                Text(stringResource(R.string.stats_no_log), style = MaterialTheme.typography.bodySmall, modifier = Modifier.alpha(0.6f))
            } else {
                Text(
                    head.orEmpty(),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f).fillMaxWidth().alpha(0.6f).bottomFade(36.dp)
                )
                Text(
                    stringResource(R.string.stats_click_for_more),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PlusChangelogCard(modifier: Modifier, shape: Shape) {
    var content by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        content = runCatching {
            withContext(Dispatchers.IO) {
                //third-party file: bounded wait and size
                URL(CHANGELOG_URL).openConnection().apply { connectTimeout = 8000; readTimeout = 8000 }
                    .getInputStream().bufferedReader().use { it.readText().take(20_000) }
            }
        }.getOrNull()
        loading = false
    }

    BackgroundCard(
        modifier = modifier,
        shape = shape,
        realGlass = true,
        enabled = content != null,
        onClick = { showDialog = true }
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text(stringResource(R.string.stats_changelog), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            when {
                loading -> Text(stringResource(R.string.stats_changelog_loading), style = MaterialTheme.typography.labelSmall, modifier = Modifier.alpha(0.6f))
                content == null -> Text(stringResource(R.string.generic_error), style = MaterialTheme.typography.labelSmall, modifier = Modifier.alpha(0.6f))
                else -> {
                    Text(
                        //plain preview: markdown headings/bullets/emphasis stripped; full markdown is in the dialog
                        content.orEmpty().replace(Regex("(?m)^\\s*(#+|[-*+])\\s*"), "").replace(Regex("[*_`]"), "").take(600),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f).fillMaxWidth().alpha(0.75f).bottomFade(36.dp)
                    )
                    Text(
                        stringResource(R.string.stats_click_for_more),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showDialog && content != null) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp
            ) {
                Column(Modifier.padding(16.dp)) {
                    MarkdownView(
                        content = "# ${stringResource(R.string.stats_changelog)}\n\n$content",
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    )
                    Button(onClick = { showDialog = false }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Text(stringResource(R.string.generic_close))
                    }
                }
            }
        }
    }
}

private fun Modifier.bottomFade(edge: Dp): Modifier = this
    .graphicsLayer {
        clip = true
        compositingStrategy = CompositingStrategy.Offscreen
    }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Transparent),
                startY = size.height - edge.toPx(),
                endY = size.height
            ),
            blendMode = BlendMode.DstIn
        )
    }
