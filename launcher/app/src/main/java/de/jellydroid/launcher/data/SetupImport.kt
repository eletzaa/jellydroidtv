package de.jellydroid.launcher.data

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.File

/**
 * Applies the configuration prepared by the TV installer.
 *
 * Via adb the installer puts the file
 *   /sdcard/Android/data/de.jellydroid.launcher/files/setup.json
 * (not readable by other apps), stops the launcher and starts it again.
 * Here the values are written to the existing SharedPreferences and the file is deleted.
 *
 * Runs in JellydroidApp.onCreate (every process start) and, to be safe, in MainActivity.onCreate BEFORE setContent, so that LauncherConfig, JellyfinClient and
 * SeerrClient already read the new values when they are created:
 *     SetupImport.run(this)
 */
object SetupImport {
    private const val TAG = "SetupImport"

    @Synchronized
    fun run(context: Context) {
        val dir = context.getExternalFilesDir(null) ?: return
        val file = File(dir, "setup.json")
        if (!file.exists()) return
        var result = "ok"
        try {
            val o = JSONObject(file.readText())
            if (o.optInt("version", 0) != 1) { Log.w(TAG, "Unknown version"); result = "fehler: unbekannte Version ${o.optInt("version", 0)}"; return }

            o.optJSONObject("config")?.let { c ->
                val e = context.getSharedPreferences("config", Context.MODE_PRIVATE).edit()
                c.optString("jellyfin_url").takeIf { it.isNotBlank() }?.let { e.putString("jellyfin_url", it.trim().trimEnd('/')) }
                c.optString("seerr_url").takeIf { it.isNotBlank() }?.let { e.putString("seerr_url", it.trim().trimEnd('/')) }
                c.optString("theme").takeIf { it in setOf("DARK", "LIGHT", "AUTO") }?.let { e.putString("theme", it) }
                c.optString("jellyfin_app").takeIf { it.isNotBlank() }?.let { e.putString("jellyfin_app", it) }
                if (c.has("place")) e.putInt("place", c.optInt("place", 0))
                c.optJSONArray("services_used")?.let { a -> e.putStringSet("services_used", (0 until a.length()).map { a.getString(it) }.toSet()) }
                c.optJSONArray("services_rows")?.let { a -> e.putStringSet("services_rows", (0 until a.length()).map { a.getString(it) }.toSet()) }
                if (c.has("airplay_enabled")) e.putBoolean("airplay_enabled", c.optBoolean("airplay_enabled", true))
                // One name for AirPlay and the Jellydroid app (since V1.29). Older installers only send airplay_name.
                (TvName.clean(c.optString("tv_name")) ?: TvName.clean(c.optString("airplay_name"))?.takeIf { it != "Jellydroid" })
                    ?.let { e.putString(TvName.KEY, it) }
                if (c.has("sidebar_key")) e.putInt("sidebar_key", c.optInt("sidebar_key", -1))
                // Sidebar tiles (since V1.20): "ha:2x2,src:2x2,net:1x2,audio:1x2,air:2x2", order = list
                c.optString("sidebar_tiles").takeIf { it.isNotBlank() }?.let { e.putString(SidebarTiles.KEY, SidebarTiles.parse(it).format()) }
                e.apply()
                // Font: "standard" = Inter, "eigene" = files the installer pushed to files/schrift-neu/ beforehand
                c.optString("font").takeIf { it.isNotBlank() }?.let { font -> importFont(context, dir, font)?.let { result = it } }
            }

            o.optJSONArray("favorites")?.let { a ->
                val order = (0 until a.length()).map { a.getString(it) }.filter { it.isNotBlank() }
                if (order.isNotEmpty()) context.getSharedPreferences("favorites", Context.MODE_PRIVATE).edit()
                    .putString("order", order.joinToString(",")).apply()
            }

            // Jellyfin login from Quick Connect on the PC. device_id belongs to the token, so take it along.
            o.optJSONObject("jellyfin")?.let { j ->
                val token = j.optString("token"); val user = j.optString("user_id"); val dev = j.optString("device_id")
                if (token.isNotBlank() && user.isNotBlank() && dev.isNotBlank()) {
                    val e = context.getSharedPreferences("jellyfin", Context.MODE_PRIVATE).edit()
                        .putString("token", token).putString("user_id", user).putString("device_id", dev)
                    j.optString("server_id").takeIf { it.isNotBlank() }?.let { e.putString("server_id", it) } ?: e.remove("server_id")
                    e.apply()
                }
            }

            // Seerr: only the session cookie, never the password (like SeerrClient.login).
            o.optJSONObject("seerr")?.let { s ->
                val cookie = s.optString("cookie"); val id = s.optInt("user_id", -1)
                if (cookie.startsWith("connect.sid=") && id >= 0) {
                    context.getSharedPreferences("seerr", Context.MODE_PRIVATE).edit()
                        .putString("cookie", cookie).putInt("user_id", id).apply()
                }
            }
            // Home Assistant: address + (OAuth: client_id and refresh_token) or long-lived token,
            // plus the selection for room and doorbell. All optional.
            o.optJSONObject("homeassistant")?.let { h ->
                val e = context.getSharedPreferences("ha", Context.MODE_PRIVATE).edit()
                val url = h.optString("url").trim().trimEnd('/')
                val refresh = h.optString("refresh_token"); val client = h.optString("client_id"); val token = h.optString("token")
                if (url.isNotBlank() && refresh.isNotBlank() && client.isNotBlank()) {
                    e.putString("url", url).putString("client_id", client).putString("refresh_token", refresh)
                        .remove("token").remove("access_token").remove("access_exp")
                } else if (url.isNotBlank() && token.isNotBlank()) {
                    e.putString("url", url).putString("token", token)
                        .remove("refresh_token").remove("client_id").remove("access_token").remove("access_exp")
                }
                for (k in listOf("media_player", "doorbell_event", "door_button", "default_room")) if (h.has(k)) e.putString(k, h.optString(k).trim())
                if (h.has("doorbell_popup")) e.putBoolean("doorbell_popup", h.optBoolean("doorbell_popup", true))
                // Receiver: music player and automatic on/off
                for (k in listOf("receiver", "receiver_power")) if (h.has(k)) e.putString(k, h.optString(k).trim()).remove(k + "_ref")
                if (h.has("receiver_source")) e.putString("receiver_source", h.optString("receiver_source").trim())
                if (h.has("receiver_auto")) e.putBoolean("receiver_auto", h.optBoolean("receiver_auto", false))
                if (h.has("ma_use")) e.putBoolean("ma_use", h.optBoolean("ma_use", false))
                e.apply()
            }
            // If something already runs with the old values (Home Assistant, AirPlay), restart it.
            if (o.has("homeassistant")) de.jellydroid.launcher.home.HomeAssistant.restart(context)
            runCatching { de.jellydroid.launcher.data.syncAirPlay(context) }
            Log.i(TAG, "Setup applied")
        } catch (e: Exception) {
            Log.w(TAG, "setup.json not readable", e)
            result = "fehler: " + (e.message ?: e.javaClass.simpleName).replace('\n', ' ')
        } finally {
            file.delete()
            File(dir, "schrift-neu").deleteRecursively()
            // Feedback for the installer (which reads and deletes the file)
            runCatching { File(dir, "setup-ergebnis.txt").writeText(result + "\n") }
        }
    }

    /** Applies the font choice. On problems returns an error message for setup-ergebnis.txt. */
    private fun importFont(context: Context, dir: File, font: String): String? {
        val target = de.jellydroid.launcher.ui.AppFonts.dir(context)
        var error: String? = null
        when (font) {
            "standard" -> target.deleteRecursively()
            "eigene" -> {
                val files = File(dir, "schrift-neu").listFiles()
                    ?.filter { de.jellydroid.launcher.ui.AppFonts.isFontFile(it) && it.length() in 1..40_000_000 }
                    ?.take(24).orEmpty()
                if (files.isEmpty()) error = "fehler: keine Schriftdatei gefunden"
                else {
                    target.deleteRecursively(); target.mkdirs()
                    files.forEach { it.copyTo(File(target, it.name.replace(Regex("[^A-Za-z0-9._-]"), "_")), overwrite = true) }
                }
            }
            else -> return null
        }
        de.jellydroid.launcher.ui.AppFonts.load(context)
        if (error == null && font == "eigene" && !de.jellydroid.launcher.ui.AppFonts.custom) {
            target.deleteRecursively(); de.jellydroid.launcher.ui.AppFonts.load(context)
            error = "fehler: Schriftdatei nicht lesbar"
        }
        return error
    }
}
