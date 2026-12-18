package com.movtery.zalithlauncher.ui.screens.content.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.wardrobe.SkinFileDownloader
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.game.account.wardrobe.isValid
import com.movtery.zalithlauncher.game.account.wardrobe.validateSkinFile
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder

private class FoundSkin(val file: File, val bytes: ByteArray, val model: SkinModelType)

/** Finds a Java player's skin by name through Mojang; [onApply] gets a temp file the receiver may delete */
@Composable
fun SkinSearch(onApply: (File, SkinModelType) -> Unit) {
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
        found = null
        scope.launch {
            found = try {
                findSkin(player)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            notFound = found == null
            loading = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                //the preview canvas needs both sizes, a height alone leaves it 0 wide
                SkinFrontPreview(skin.bytes, skin.model, Modifier.size(width = 120.dp, height = 240.dp))
                Button(onClick = { onApply(skin.file, skin.model); found = null }) {
                    Text(stringResource(R.string.download_skin_apply))
                }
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
    val file = File(PathManager.DIR_CACHE, "skin_search_${System.currentTimeMillis()}.png")
    var model = SkinModelType.STEVE
    SkinFileDownloader().download("https://sessionserver.mojang.com", file, uuid) { model = it }
    if (validateSkinFile(file).isValid()) FoundSkin(file, file.readBytes(), model) else { file.delete(); null }
}
