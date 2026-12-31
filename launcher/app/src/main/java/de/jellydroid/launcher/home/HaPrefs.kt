package de.jellydroid.launcher.home

import android.content.Context
import android.content.SharedPreferences
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Login data and selection for Home Assistant, private in the SharedPreferences "ha".
 * The address is only entered at runtime (phone or installer), never stored in the code.
 *
 * Two ways:
 *  - OAuth (login via phone/installer): client_id + refresh_token, the access token is renewed when needed.
 *  - Long-lived token from the HA profile: token.
 */
class HaPrefs(context: Context) {
    val p: SharedPreferences = context.applicationContext.getSharedPreferences("ha", Context.MODE_PRIVATE)

    val url get() = p.getString("url", "")!!
    val configured get() = url.isNotBlank() && (p.getString("token", "")!!.isNotBlank() || p.getString("refresh_token", "")!!.isNotBlank())
    val mediaPlayer get() = p.getString("media_player", "")!!
    val doorbellEvent get() = p.getString("doorbell_event", "")!!
    val doorButton get() = p.getString("door_button", "")!!
    /** Room selected in the sidebar (area_id); empty = room of the TV. */
    val room get() = p.getString("room", "")!!
    /** Default room from the launcher configuration (area_id); empty = keep the last selected room. */
    val defaultRoom get() = p.getString("default_room", "")!!
    val doorbellPopup get() = p.getBoolean("doorbell_popup", true)
    /** Music player in Jellydroid (V1.23): capsule and full screen; the source is the receiver player (HEOS). */
    val maUse get() = p.getBoolean("ma_use", false)
    val receiver get() = p.getString("receiver", "")!!
    /** Switch the receiver on and off with the TV (V1.27), plus its input for the TV. */
    val receiverAuto get() = p.getBoolean("receiver_auto", false)
    val receiverSource get() = p.getString("receiver_source", "")!!
    /** Manually selected media player with on/off; only counts if matching finds no unique one. */
    val receiverPower get() = p.getString("receiver_power", "")!!
    /** Selected receiver if the music player is on, otherwise empty. */
    val activeReceiver get() = if (maUse) receiver else ""

    fun set(key: String, value: String) = p.edit().putString(key, value).apply()
    /** Select a media player; HomeAssistant stores its stable identifier anew. */
    fun setPlayer(key: String, id: String) = p.edit().putString(key, id).remove(key + "_ref").apply()
    fun setPopup(v: Boolean) = p.edit().putBoolean("doorbell_popup", v).apply()
    fun setBool(key: String, v: Boolean) = p.edit().putBoolean(key, v).apply()

    fun saveOAuth(url: String, clientId: String, json: JSONObject) {
        p.edit()
            .putString("url", url.trim().trimEnd('/'))
            .putString("client_id", clientId)
            .putString("refresh_token", json.getString("refresh_token"))
            .putString("access_token", json.optString("access_token"))
            .putLong("access_exp", System.currentTimeMillis() + json.optLong("expires_in", 1800) * 1000)
            .remove("token")
            .apply()
    }

    fun saveToken(url: String, token: String) {
        p.edit()
            .putString("url", url.trim().trimEnd('/'))
            .putString("token", token.trim())
            .remove("refresh_token").remove("client_id").remove("access_token")
            .apply()
    }

    /** Log out: access gone, the selection (TV, doorbell) stays for connecting again. */
    fun logout() {
        p.edit().remove("url").remove("token").remove("refresh_token").remove("client_id")
            .remove("access_token").remove("access_exp").apply()
    }

    /**
     * Valid access token. Blocks (network), so never call it on the main thread.
     * null = not logged in or login expired.
     */
    fun accessToken(http: OkHttpClient, forceRefresh: Boolean = false): String? {
        p.getString("token", "")!!.takeIf { it.isNotBlank() }?.let { return it }
        val refresh = p.getString("refresh_token", "")!!.takeIf { it.isNotBlank() } ?: return null
        val cached = p.getString("access_token", "")!!
        if (!forceRefresh && cached.isNotBlank() && p.getLong("access_exp", 0) - 60_000 > System.currentTimeMillis()) return cached
        val body = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("refresh_token", refresh)
            .add("client_id", p.getString("client_id", "")!!)
            .build()
        http.newCall(Request.Builder().url("$url/auth/token").post(body).build()).execute().use { r ->
            if (r.code == 400 || r.code == 403) throw AuthExpired()
            if (!r.isSuccessful) throw java.io.IOException("HTTP ${r.code}")
            val j = JSONObject(r.body!!.string())
            val token = j.getString("access_token")
            p.edit().putString("access_token", token)
                .putLong("access_exp", System.currentTimeMillis() + j.optLong("expires_in", 1800) * 1000).apply()
            return token
        }
    }

    class AuthExpired : Exception("Anmeldung abgelaufen")

    companion object {
        val http: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .pingInterval(30, TimeUnit.SECONDS)
                .build()
        }

        /** Exchange the code from the OAuth flow for tokens. */
        fun exchangeCode(url: String, clientId: String, code: String): JSONObject {
            val body = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("client_id", clientId)
                .build()
            http.newCall(Request.Builder().url(url.trimEnd('/') + "/auth/token").post(body).build()).execute().use { r ->
                if (!r.isSuccessful) throw java.io.IOException("Home Assistant antwortet mit ${r.code}")
                return JSONObject(r.body!!.string())
            }
        }
    }
}
