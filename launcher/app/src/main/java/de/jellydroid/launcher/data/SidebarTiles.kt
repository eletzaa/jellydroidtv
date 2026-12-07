package de.jellydroid.launcher.data

import android.content.Context

/**
 * Kacheln der Sidebar (V1.20): Reihenfolge und Größe, gespeichert in Prefs "config" unter
 * `sidebar_tiles` als "ha:2x2,src:2x2,net:1x2,audio:1x2,air:2x2" (Reihenfolge = Liste).
 * Größe "Reihen x Spalten" im 4-Spalten-Raster, "off" = ausgeblendet.
 */
data class SidebarTiles(val order: List<String>, val size: Map<String, String>) {
    val visible get() = order.filter { size[it] != OFF }
    val hidden get() = order.filter { size[it] == OFF }

    fun withSize(id: String, z: String) = copy(size = size + (id to z))
    /** Tauscht [id] mit der vorigen (-1) bzw. nächsten (+1) sichtbaren Kachel. */
    fun move(id: String, dir: Int): SidebarTiles {
        val v = visible
        val j = v.indexOf(id) + dir
        if (j !in v.indices) return this
        val o = order.toMutableList()
        val a = o.indexOf(id); val b = o.indexOf(v[j])
        o[a] = v[j]; o[b] = id
        return copy(order = o)
    }
    /** Nächste Größe für den Griff: 1×2 › 2×2 › 2×4 › 1×2. */
    fun nextSize(id: String) = withSize(id, CYCLE[(CYCLE.indexOf(size[id]) + 1) % CYCLE.size])

    fun format() = order.joinToString(",") { "$it:${size[it]}" }

    companion object {
        const val KEY = "sidebar_tiles"
        const val OFF = "off"
        val IDS = listOf("ha", "src", "net", "audio", "air")
        val SIZES = listOf(OFF, "1x2", "2x2", "2x4")
        private val CYCLE = listOf("1x2", "2x2", "2x4")
        val DEFAULT_SIZE = mapOf("ha" to "2x2", "src" to "2x2", "net" to "1x2", "audio" to "1x2", "air" to "2x2")
        val NAMES = mapOf("ha" to "Home Assistant", "src" to "Quelle", "net" to "WLAN", "audio" to "Audioausgang", "air" to "AirPlay")
        val DEFAULT = SidebarTiles(IDS, DEFAULT_SIZE)

        fun sizeLabel(z: String) = if (z == OFF) "Aus" else z.replace("x", " × ")

        /** Liest den gespeicherten Wert; unbekannte Kacheln fallen weg, neue kommen mit Standardgröße hinten dazu. */
        fun parse(s: String?): SidebarTiles {
            if (s.isNullOrBlank()) return DEFAULT
            val order = mutableListOf<String>()
            val size = mutableMapOf<String, String>()
            s.split(',').forEach { part ->
                val (id, z) = part.split(':').let { (it.getOrNull(0)?.trim() ?: "") to (it.getOrNull(1)?.trim() ?: "") }
                if (id in IDS && id !in order) {
                    order += id
                    size[id] = if (z in SIZES) z else DEFAULT_SIZE.getValue(id)
                }
            }
            IDS.filter { it !in order }.forEach { order += it; size[it] = DEFAULT_SIZE.getValue(it) }
            return SidebarTiles(order, size)
        }

        fun load(context: Context) =
            parse(context.getSharedPreferences("config", Context.MODE_PRIVATE).getString(KEY, null))

        fun save(context: Context, t: SidebarTiles) {
            context.getSharedPreferences("config", Context.MODE_PRIVATE).edit().putString(KEY, t.format()).apply()
        }
    }
}
