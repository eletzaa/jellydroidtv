package de.jellydroid.launcher.player

/** Ein Untertitel aus einer SRT-Datei. */
data class SubLine(val startMs: Long, val endMs: Long, val text: String)

/**
 * Liest SRT. Der Player zeichnet Text-Untertitel selbst, damit Größe und Verschiebung (±100 ms)
 * in beide Richtungen gehen, bei Direct Play wie beim Umrechnen.
 */
object Srt {
    private val time = Regex("""(\d+):(\d{2}):(\d{2})[,.](\d{1,3})\s*-->\s*(\d+):(\d{2}):(\d{2})[,.](\d{1,3})""")
    private val tags = Regex("""<[^>]+>|\{\\[^}]*\}""")

    fun parse(src: String): List<SubLine> {
        val out = ArrayList<SubLine>()
        val blocks = src.replace("\r\n", "\n").replace('\r', '\n').split(Regex("\n\\s*\n"))
        for (b in blocks) {
            val lines = b.trim('\n', ' ', '﻿').lines()
            val ti = lines.indexOfFirst { time.containsMatchIn(it) }
            if (ti < 0) continue
            val m = time.find(lines[ti]) ?: continue
            val g = m.groupValues
            fun ms(h: String, mi: String, s: String, f: String) = h.toLong() * 3_600_000 + mi.toLong() * 60_000 + s.toLong() * 1000 + f.padEnd(3, '0').toLong()
            val text = lines.drop(ti + 1).joinToString("\n") { it.replace(tags, "") }.trim()
            if (text.isNotEmpty()) out += SubLine(ms(g[1], g[2], g[3], g[4]), ms(g[5], g[6], g[7], g[8]), text)
        }
        out.sortBy { it.startMs }
        return out
    }

    /** Text, der zur Zeit [posMs] sichtbar ist (mehrere Zeilen untereinander). */
    fun at(list: List<SubLine>, posMs: Long): String? {
        if (list.isEmpty()) return null
        // Binärsuche auf den letzten Eintrag, der vor posMs beginnt, dann rückwärts überlappende sammeln
        var lo = 0; var hi = list.size - 1; var idx = -1
        while (lo <= hi) { val mid = (lo + hi) / 2; if (list[mid].startMs <= posMs) { idx = mid; lo = mid + 1 } else hi = mid - 1 }
        if (idx < 0) return null
        val hits = ArrayList<String>()
        var i = idx
        while (i >= 0 && idx - i < 8) { val l = list[i]; if (posMs < l.endMs) hits.add(0, l.text); i-- }
        return hits.joinToString("\n").ifEmpty { null }
    }
}
