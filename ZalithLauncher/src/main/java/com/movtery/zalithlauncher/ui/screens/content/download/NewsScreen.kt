package com.movtery.zalithlauncher.ui.screens.content.download

import com.movtery.zalithlauncher.ui.components.LenisFling
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.google.gson.JsonObject
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl

private const val BASE = "https://launchercontent.mojang.com"

private class Entry(val title: String, val subtitle: String, val text: String, val image: String?, val link: String)

/** Mojang launcher news and Java patch notes (changelog) */
@Composable
fun NewsScreen(openLink: (String) -> Unit, modifier: Modifier = Modifier) {
    var tab by remember { mutableStateOf(0) }
    var news by remember { mutableStateOf<List<Entry>?>(null) }
    var notes by remember { mutableStateOf<List<Entry>?>(null) }

    LaunchedEffect(tab) {
        if (tab == 0 && news == null) news = runCatching { load("/v2/news.json", false) }.getOrDefault(emptyList())
        if (tab == 1 && notes == null) notes = runCatching { load("/v2/javaPatchNotes.json", true) }.getOrDefault(emptyList())
    }
    val list = if (tab == 0) news else notes

    Column(modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(tab == 0, { tab = 0 }, { Text(stringResource(R.string.download_news_tab_news)) })
            FilterChip(tab == 1, { tab = 1 }, { Text(stringResource(R.string.download_news_tab_changelog)) })
        }
        if (list == null) Text(stringResource(R.string.generic_loading))
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), flingBehavior = LenisFling) {
            items(list) { e ->
                Column(
                    Modifier.fillMaxWidth().clickable { openLink(e.link) },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    e.image?.let {
                        AsyncImage(it, null, Modifier.fillMaxWidth().aspectRatio(16f / 7f), contentScale = ContentScale.Crop)
                    }
                    Text(e.title, style = MaterialTheme.typography.titleMedium)
                    if (e.subtitle.isNotBlank()) Text(e.subtitle, style = MaterialTheme.typography.labelMedium)
                    if (e.text.isNotBlank()) Text(e.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private suspend fun load(path: String, patchNotes: Boolean): List<Entry> {
    val entries = GSON.fromJson(fetchStringFromUrl(BASE + path), JsonObject::class.java).getAsJsonArray("entries")
    return entries.map { it.asJsonObject }.map { o ->
        fun str(k: String) = o.get(k)?.takeIf { !it.isJsonNull }?.asString.orEmpty()
        val imgUrl = (o.getAsJsonObject(if (patchNotes) "image" else "newsPageImage") ?: o.getAsJsonObject("playPageImage"))
            ?.get("url")?.asString?.let { if (it.startsWith("http")) it else BASE + it }
        if (patchNotes) {
            val v = str("version")
            // shortcut: wiki page exists for releases, some snapshots 404; upgrade to contentPath body if needed
            Entry(str("title"), v, str("shortText"), imgUrl, "https://minecraft.wiki/w/Java_Edition_$v")
        } else {
            Entry(str("title"), str("category"), "", imgUrl, str("readMoreLink").ifBlank { "https://www.minecraft.net" })
        }
    }
}
