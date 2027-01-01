package de.jellydroid.launcher.home

import org.json.JSONArray
import org.json.JSONObject

/** Media player from the Home Assistant registries, with the stable identifiers of entry and device. */
data class PlayerInfo(
    val id: String,
    val regId: String,
    val platform: String,
    val uniqueId: String,
    /** unique_id, device identifiers and connections (MAC, UPnP), lowercase. */
    val keys: Set<String>,
    val serial: String,
)

/**
 * Matches entries of the same device by stable identifiers, never by name or entity_id (both can be changed).
 * Same rules in the installer: installer/ui/app.js, section "Media player matching".
 */
object PlayerMatch {
    const val TURN_ON = 128L
    const val TURN_OFF = 256L
    const val SELECT_SOURCE = 2048L
    const val POWER = TURN_ON or TURN_OFF or SELECT_SOURCE

    fun parse(entities: JSONArray, devices: JSONArray): Map<String, PlayerInfo> {
        val byId = HashMap<String, JSONObject>()
        for (i in 0 until devices.length()) devices.getJSONObject(i).let { byId[it.optString("id")] = it }
        val out = LinkedHashMap<String, PlayerInfo>()
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val id = e.optString("entity_id")
            if (!id.startsWith("media_player.") || !e.isNull("disabled_by")) continue
            val dev = if (e.isNull("device_id")) null else byId[e.optString("device_id")]
            val unique = e.opt("unique_id")?.toString().orEmpty()
            val keys = LinkedHashSet<String>()
            fun add(s: String) { s.trim().lowercase().removePrefix("uuid:").takeIf { it.length >= 6 }?.let { keys += it } }
            add(unique)
            for (list in listOf("identifiers", "connections")) dev?.optJSONArray(list)?.let { a ->
                // [["heos", "123"], …]: the first value is the kind, the identifier follows
                for (k in 0 until a.length()) a.optJSONArray(k)?.let { p -> if (p.length() > 1) add(p.optString(1)) }
            }
            val serial = if (dev == null || dev.isNull("serial_number")) "" else dev.optString("serial_number").trim().lowercase()
            out[id] = PlayerInfo(id, e.optString("id"), e.optString("platform"), unique, keys, serial)
        }
        return out
    }

    /** Music Assistant entry of the same player: its unique_id is the player ID of the original integration. */
    fun musicAssistant(players: Map<String, PlayerInfo>, id: String): String? {
        val r = players[id] ?: return null
        if (r.platform == "music_assistant") return id
        return players.values.filter { it.platform == "music_assistant" && it.uniqueId.lowercase() in r.keys }.singleOrNull()?.id
    }

    /**
     * Media player that switches the device of [id] on and off and selects the input: the player itself if it
     * supports everything, otherwise the unique entry of the same device. null = no match or no unique match.
     */
    fun power(players: Map<String, PlayerInfo>, id: String, features: (String) -> Long): String? {
        if (canPower(features(id))) return id
        val r = players[id] ?: return null
        val hits = players.values.filter { it.id != id && canPower(features(it.id)) && sameDevice(r, it) }
        // Several zones of a receiver share the serial number: the main zone counts
        return (hits.singleOrNull() ?: hits.filter { it.uniqueId.endsWith("-Main") }.singleOrNull())?.id
    }

    fun canPower(features: Long) = features and POWER == POWER

    private fun sameDevice(a: PlayerInfo, b: PlayerInfo) =
        a.keys.any { it in b.keys } || hasSerial(b, a.serial) || hasSerial(a, b.serial)

    private fun hasSerial(p: PlayerInfo, serial: String): Boolean {
        if (serial.length < 6) return false
        // Some integrations only have the serial number in the identifier (Denon AVR: "model-serial-zone")
        val part = Regex("(^|[^a-z0-9])" + Regex.escape(serial) + "($|[^a-z0-9])")
        return p.serial == serial || p.keys.any { part.containsMatchIn(it) }
    }

    /** Stable identifier to store: survives renaming (registry ID) and re-adding (integration + unique_id). */
    fun ref(p: PlayerInfo): String = listOf(p.regId, p.platform, p.uniqueId).joinToString("|")

    /** Current entity_id for a stored identifier, null = no longer exists. */
    fun resolve(players: Map<String, PlayerInfo>, ref: String): String? {
        val (reg, platform, unique) = ref.split("|", limit = 3).takeIf { it.size == 3 } ?: return null
        return (players.values.firstOrNull { it.regId.isNotBlank() && it.regId == reg }
            ?: players.values.firstOrNull { unique.isNotBlank() && it.platform == platform && it.uniqueId == unique })?.id
    }
}
