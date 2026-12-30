package de.jellydroid.launcher.jellyfin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/**
 * Profilbild des angemeldeten Jellyfin-Benutzers. [sync] fragt nach der Kennung des Bildes und lädt es nur,
 * wenn sie sich geändert hat. Ohne Verbindung bleibt das zuletzt geladene Bild (files/profilbild).
 */
object ProfileImage {
    var image by mutableStateOf<ImageBitmap?>(null); private set
    private val lock = Mutex()
    private var loaded = false

    suspend fun sync(context: Context) = lock.withLock {
        val app = context.applicationContext
        val file = File(app.filesDir, "profilbild")
        val prefs = app.getSharedPreferences("jellyfin", Context.MODE_PRIVATE)
        if (!loaded) { image = withContext(Dispatchers.IO) { decode(file) }; loaded = true }
        val client = JellyfinClient(app, app.getSharedPreferences("config", Context.MODE_PRIVATE).getString("jellyfin_url", "")!!)
        val user = client.userId
        if (!client.isLoggedIn || client.baseUrl.isBlank()) { clear(file); return@withLock }
        runCatching {
            withContext(Dispatchers.IO) {
                val tag = JSONObject(client.request("/Users/Me")).optString("PrimaryImageTag").ifBlank { null }
                val key = "$user|$tag"
                when {
                    tag == null -> withContext(Dispatchers.Main) { clear(file) }
                    key == prefs.getString("avatar_tag", null) && file.isFile -> Unit
                    else -> {
                        val bytes = client.userImage(tag)
                        val tmp = File(app.filesDir, "profilbild.neu").apply { writeBytes(bytes) }
                        val new = decode(tmp)
                        if (new == null) tmp.delete()
                        else if (tmp.renameTo(file)) {
                            prefs.edit().putString("avatar_tag", key).apply()
                            withContext(Dispatchers.Main) { image = new }
                        }
                    }
                }
            }
        }
        Unit
    }

    private fun clear(file: File) { file.delete(); image = null }

    /** Mittiger quadratischer Ausschnitt, auf 192 px verkleinert. */
    private fun decode(file: File): ImageBitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (minOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 192) sample *= 2
        val bmp = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        val side = minOf(bmp.width, bmp.height)
        val square = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        Bitmap.createScaledBitmap(square, 192, 192, true).asImageBitmap()
    }.getOrNull()
}
