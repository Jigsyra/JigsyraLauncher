/*
 * Cape list source and thumbnail crop adapted from ZalithLauncher2Plus
 * (https://github.com/Star1xr/ZalithLauncher2Plus), GPL-3.0
 */

package com.movtery.zalithlauncher.ui.screens.content.elements

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import com.movtery.zalithlauncher.ui.components.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import com.movtery.zalithlauncher.ui.components.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.path.IMAGE_LOADER_CLIENT
import com.movtery.zalithlauncher.path.GLOBAL_JSON
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.components.AppDialog
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File
import java.security.MessageDigest

private const val OFFICIAL_CAPES_URL = "https://api.minecraftcapes.net/api/gallery/officialcapes"

@Serializable
private data class GalleryCape(
    val name: String = "",
    val alias: String = "",
    val texture: String? = null
)

@Serializable
private data class GalleryCapes(val data: List<GalleryCape> = emptyList())

//persistent, not the cache dir: the gallery has to survive being offline and cache cleanup
private val galleryDir get() = File(PathManager.DIR_ACCOUNT_CAPE.parentFile, "official_capes")

private fun parseCapes(text: String): List<GalleryCape> =
    GLOBAL_JSON.decodeFromString<GalleryCapes>(text).data
        .map { it.copy(texture = it.texture?.replaceFirst("http://", "https://")) }
        .filter { it.texture?.startsWith("https://") == true }
        //the API lists some capes more than once (same texture or same name)
        .distinctBy { it.texture }
        .distinctBy { it.name.trim().lowercase() }

/** 在线获取披风列表，失败时使用上次保存的列表 */
private suspend fun loadCapes(): List<GalleryCape> {
    val saved = File(galleryDir, "list.json")
    return try {
        val text = IMAGE_LOADER_CLIENT.get(OFFICIAL_CAPES_URL).bodyAsText()
        val capes = parseCapes(text)
        check(capes.isNotEmpty()) { "Empty cape list" }
        //a failed save must not hide a list that was fetched fine
        runCatching {
            galleryDir.mkdirs()
            saved.writeText(text)
        }
        capes
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (!saved.exists()) throw e
        parseCapes(saved.readText())
    }
}

/** 下载披风贴图（仅 HTTPS），按链接缓存 */
private suspend fun cachedCape(url: String): File = withContext(Dispatchers.IO) {
    require(url.startsWith("https://")) { "Insecure cape url: $url" }
    val name = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
        .joinToString("") { "%02x".format(it) }
    val file = File(galleryDir, "cape_$name.png")
    //只缓存有效的披风贴图，错误页面不落盘；已缓存的坏文件重新下载
    if (!file.exists() || capeScale(file.readBytes()) == null) {
        val response = IMAGE_LOADER_CLIENT.get(url)
        require(response.status.isSuccess()) { "Cape download failed: ${response.status}" }
        val bytes: ByteArray = response.body()
        require(capeScale(bytes) != null) { "Not a cape texture: $url" }
        file.parentFile?.mkdirs()
        val temp = File.createTempFile("cape", ".tmp", file.parentFile)
        temp.writeBytes(bytes)
        if (!temp.renameTo(file)) temp.delete()
    }
    file
}

/** Hash of the visible 10x16 face of a cape, so re-encoded copies of one cape compare equal */
private fun frontHash(bytes: ByteArray): Int {
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val scale = capeScale(bytes)!!
    val pixels = IntArray(10 * scale * 16 * scale)
    bitmap.getPixels(pixels, 0, 10 * scale, scale, scale, 10 * scale, 16 * scale)
    return pixels.contentHashCode()
}

/** The official capes as small cells for the gallery row, no dialog: a tap picks the cape. */
@Composable
fun OnlineCapeCells(onSelected: (File, name: String) -> Unit) {
    val capes by produceState<List<GalleryCape>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            val list = runCatching { loadCapes() }.getOrDefault(emptyList())
            //same picture under different names/urls (or re-encoded files) is a double: compare the visible front pixels
            val hashes = coroutineScope {
                list.map { cape -> async { runCatching { frontHash(cachedCape(cape.texture!!).readBytes()) }.getOrNull() } }.awaitAll()
            }
            val seen = HashSet<Int>()
            list.filterIndexed { i, _ -> hashes[i]?.let { seen.add(it) } ?: false }
        }
    }
    val scope = rememberCoroutineScope()
    capes.forEach { cape ->
        //the back of the cape (10x16), the same crop the old dialog used
        val preview by produceState<Bitmap?>(null, cape.texture) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = cachedCape(cape.texture!!).readBytes()
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    val scale = capeScale(bytes)!!
                    Bitmap.createBitmap(bitmap, scale, scale, 10 * scale, 16 * scale)
                }.getOrNull()
            }
        }
        val name = cape.alias.ifBlank { cape.name }
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.width(56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 60.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(role = Role.Button) {
                        scope.launch {
                            runCatching { cachedCape(cape.texture!!) }.onSuccess { onSelected(it, name) }
                        }
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                preview?.let {
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        bitmap = it.asImageBitmap(),
                        contentDescription = name,
                        filterQuality = FilterQuality.None
                    )
                } ?: CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            }
            androidx.compose.material3.Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
