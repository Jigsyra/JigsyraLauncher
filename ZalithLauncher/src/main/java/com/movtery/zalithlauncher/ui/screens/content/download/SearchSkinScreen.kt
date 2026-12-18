package com.movtery.zalithlauncher.ui.screens.content.download

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.wardrobe.SkinFileDownloader
import com.movtery.zalithlauncher.game.account.wardrobe.SkinGallery
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.wardrobe.isValid
import com.movtery.zalithlauncher.game.account.wardrobe.validateSkinFile
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.screens.content.elements.SkinFrontPreview
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder

private class FoundSkin(val bytes: ByteArray, val model: SkinModelType)

/** Searches a Java player's skin by name through Mojang and saves it to the skin gallery */
@Composable
fun SearchSkinScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<FoundSkin?>(null) }
    var notFound by remember { mutableStateOf(false) }

    fun search() {
        val player = name.trim()
        if (player.isEmpty() || loading) return
        loading = true
        notFound = false
        scope.launch {
            found = runCatching { findSkin(player) }.getOrNull()
            notFound = found == null
            loading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OwnOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            label = { Text(stringResource(R.string.download_skin_search_hint)) },
            trailingIcon = {
                IconButton(onClick = ::search) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = stringResource(R.string.generic_search)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            shape = MaterialTheme.shapes.large
        )

        if (loading) Text(stringResource(R.string.generic_loading))
        if (notFound) Text(stringResource(R.string.download_skin_not_found))

        found?.let { skin ->
            SkinFrontPreview(skin.bytes, skin.model, Modifier.height(240.dp))
            Button(onClick = {
                scope.launch(Dispatchers.IO) { SkinGallery.add(skin.bytes, skin.model) }
                Toast.makeText(context, R.string.download_skin_saved, Toast.LENGTH_SHORT).show()
            }) {
                Text(stringResource(R.string.download_skin_save))
            }
        }
    }
}

/** null when the player or its skin does not exist or the file is not a valid skin */
private suspend fun findSkin(player: String): FoundSkin? = withContext(Dispatchers.IO) {
    val profile = fetchStringFromUrl(
        "https://api.minecraftservices.com/minecraft/profile/lookup/name/${URLEncoder.encode(player, "UTF-8")}"
    )
    val uuid = GSON.fromJson(profile, JsonObject::class.java).get("id").asString
    val temp = File(PathManager.DIR_CACHE, "skin_search.tmp.png")
    try {
        var model = SkinModelType.STEVE
        SkinFileDownloader().download("https://sessionserver.mojang.com", temp, uuid) { model = it }
        if (validateSkinFile(temp).isValid()) FoundSkin(temp.readBytes(), model) else null
    } finally {
        temp.delete()
    }
}
