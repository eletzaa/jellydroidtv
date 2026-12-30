package de.jellydroid.launcher.phone

import android.content.Context
import android.os.Build
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject

data class PairedPhone(val id: String, val name: String, val key: ByteArray) {
    override fun equals(other: Any?) = other is PairedPhone && other.id == id && other.name == name && other.key.contentEquals(key)
    override fun hashCode() = id.hashCode()
}

/** Gekoppelte Handys und Kennung des Fernsehers (Prefs "phone"). */
class PhonePrefs(context: Context) {
    private val app = context.applicationContext
    private val p = app.getSharedPreferences("phone", Context.MODE_PRIVATE)

    val tvId: String
        get() = p.getString("tv_id", null) ?: PhoneCrypto.randomBytes(12).joinToString("") { "%02x".format(it) }.also { p.edit().putString("tv_id", it).commit() }

    /** An, solange nicht ausgeschaltet (Launcher Konfiguration › Handy verbinden). */
    var enabled: Boolean
        get() = p.getBoolean("enabled", true)
        set(v) { p.edit().putBoolean("enabled", v).apply() }

    /** Name in der Handy-App. Ohne eigenen Namen der Gerätename aus den Android-Einstellungen. */
    var name: String
        get() = p.getString("name", null)?.ifBlank { null }
            ?: Settings.Global.getString(app.contentResolver, "device_name")?.ifBlank { null } ?: Build.MODEL ?: "Fernseher"
        set(v) { p.edit().putString("name", v.trim().take(40)).apply() }

    fun phones(): List<PairedPhone> = runCatching {
        val a = JSONArray(p.getString("phones", "[]"))
        (0 until a.length()).map { a.getJSONObject(it) }.map { PairedPhone(it.getString("id"), it.getString("name"), PhoneCrypto.unb64(it.getString("key"))) }
    }.getOrDefault(emptyList())

    @Synchronized fun add(phone: PairedPhone) = save(phones().filter { it.id != phone.id } + phone)
    @Synchronized fun remove(id: String) = save(phones().filter { it.id != id })

    private fun save(l: List<PairedPhone>) {
        val a = JSONArray()
        l.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("key", PhoneCrypto.b64(it.key))) }
        p.edit().putString("phones", a.toString()).commit()
    }
}
