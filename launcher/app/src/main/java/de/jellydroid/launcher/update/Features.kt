package de.jellydroid.launcher.update

import android.content.Context
import de.jellydroid.launcher.data.LauncherConfig
import de.jellydroid.launcher.data.SidebarTiles
import de.jellydroid.launcher.data.TvName
import de.jellydroid.launcher.home.HaPrefs
import de.jellydroid.launcher.home.HomeAssistant
import de.jellydroid.launcher.phone.PhoneRemote
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Einstellung einer Funktion. Fernseher und Jellydroid App zeichnen beide dieselbe Liste. */
sealed class Field(val id: String, val label: String) {
    class Toggle(id: String, label: String, val on: Boolean, val set: (Boolean) -> Unit) : Field(id, label)
    /** Auswahl aus (Kennung, Name). */
    class Choice(id: String, label: String, val options: List<Pair<String, String>>, val current: String, val set: (String) -> Unit) : Field(id, label)
    class Text(id: String, label: String, val value: String, val set: (String) -> Unit) : Field(id, label)
    /** Anmeldung bei Home Assistant: am Fernseher per QR-Code, in der App im Browser. */
    class Login(id: String, label: String) : Field(id, label)
    /** Geht nur am Fernseher, [page] = Seite der Launcher Konfiguration (leer = Menü-Taste). */
    class OnTv(id: String, label: String, val page: String) : Field(id, label)
}

class Feature(val key: String, val name: String, val done: Boolean, val fields: List<Field>)

/**
 * Funktionen, die eine Einrichtung brauchen, mit Schlüsseln wie in installer/daten/funktionen.tsv.
 * Neue Funktion mit Einstellungen: hier ergänzen, dann steht sie nach dem Update am Fernseher und in der App.
 */
object Features {
    /** Neueste zuerst. Nur im Hauptthread. */
    fun all(context: Context): List<Feature> {
        val cfg = LauncherConfig.live ?: LauncherConfig(context)
        val conf = context.getSharedPreferences("config", Context.MODE_PRIVATE)
        val p = HaPrefs(context)
        val ha = HomeAssistant
        // Was sich an den Werten nicht erkennen lässt, steht im Stand des Installers. Ohne Datei gilt es als eingerichtet.
        val stand = stand(context)
        fun known(key: String) = stand == null || key in stand
        fun pick(id: String, label: String, list: List<Pair<String, String>>, cur: String, none: String?, set: (String) -> Unit): Field {
            val l = (if (none != null) listOf("" to none) else emptyList()) + list
            return Field.Choice(id, label, if (cur.isNotBlank() && l.none { it.first == cur }) l + (cur to cur) else l, cur, set)
        }
        fun receiver() = pick("receiver", "Receiver", ha.mediaPlayers.filter { it.first != p.mediaPlayer }, p.receiver, if (p.receiver.isBlank()) "nicht gewählt" else null) { p.setPlayer("receiver", it) }

        val out = mutableListOf<Feature>()
        out += Feature("tvname", "Name des Fernsehers", conf.contains(TvName.KEY) || known("tvname"),
            listOf(Field.Text("name", "Name für AirPlay und Jellydroid App", TvName.get(context)) { cfg.updateTvName(it) }))
        out += Feature("handyapp", "Jellydroid App", PhoneRemote.phones.isNotEmpty(), listOf(Field.OnTv("pair", "Handy verbinden", "handy")))
        if (p.configured) {
            out += Feature("receiverauto", "Receiver automatisch ein/aus", p.receiverAuto && p.receiver.isNotBlank() && p.receiverSource.isNotBlank(), buildList {
                add(Field.Toggle("auto", "Receiver automatisch ein/aus", p.receiverAuto) { p.setBool("receiver_auto", it) })
                if (!p.receiverAuto) return@buildList
                add(receiver())
                if (p.receiver.isBlank()) return@buildList
                if (ha.matchedPower(p.receiver) == null)
                    add(pick("power", "Ein/Aus über", ha.powerPlayers().filter { it.first != p.mediaPlayer }, p.receiverPower, if (p.receiverPower.isBlank()) "nicht gewählt" else null) { p.setPlayer("receiver_power", it) })
                ha.powerPlayer(p)?.let { pw ->
                    add(pick("source", "Eingang des Fernsehers", ha.sourcesOf(pw).map { it to it }, p.receiverSource, if (p.receiverSource.isBlank()) "nicht gewählt" else null) { p.set("receiver_source", it) })
                }
            })
            out += Feature("musikplayer", "Musikplayer", p.maUse && p.receiver.isNotBlank(), buildList {
                add(Field.Toggle("use", "Musikplayer in Jellydroid", p.maUse) { p.setBool("ma_use", it) })
                if (p.maUse) add(receiver())
            })
        }
        val tiles = SidebarTiles.load(context)
        out += Feature("sidebarkacheln", "Kacheln der Sidebar", conf.contains(SidebarTiles.KEY) || known("sidebarkacheln"), SidebarTiles.IDS.map { id ->
            Field.Choice(id, SidebarTiles.NAMES.getValue(id), SidebarTiles.SIZES.map { it to SidebarTiles.sizeLabel(it) }, tiles.size.getValue(id)) { z -> SidebarTiles.save(context, SidebarTiles.load(context).withSize(id, z)) }
        })
        out += Feature("sidebartaste", "Taste für die Sidebar", conf.getInt("sidebar_key", -1) > 0 || conf.getString("sidebar_window", null) != null || known("sidebartaste"),
            listOf(Field.OnTv("key", "Menü-Taste anlernen", "")))
        out += Feature("homeassistant", "Home Assistant", p.configured, if (!p.configured) listOf(Field.Login("login", "Anmelden")) else buildList {
            add(pick("tv", "Fernseher in Home Assistant", ha.mediaPlayers, p.mediaPlayer, if (p.mediaPlayer.isBlank()) "nicht gewählt" else null) { p.set("media_player", it); ha.restart(context) })
            add(pick("room", "Standardraum in der Sidebar", ha.rooms, p.defaultRoom, "zuletzt gewählter") { p.set("default_room", it) })
            add(Field.Toggle("bell", "Hinweis, wenn es klingelt", p.doorbellPopup) { p.setPopup(it) })
            if (p.doorbellPopup) {
                add(pick("event", "Klingel (Ereignis)", ha.doorbellEvents, p.doorbellEvent, "keine") { p.set("doorbell_event", it) })
                add(pick("door", "Türöffner", ha.doorOpeners, p.doorButton, "keiner") { p.set("door_button", it) })
            }
        })
        out += Feature("airplay", "AirPlay", cfg.airplayEnabled, buildList {
            add(Field.Toggle("on", "AirPlay-Empfänger", cfg.airplayEnabled) { cfg.updateAirplayEnabled(it) })
            if (cfg.airplayEnabled) add(Field.Toggle("pin", "Code beim Verbinden verlangen", cfg.airplayPin) { cfg.updateAirplayPin(it) })
        })
        return out
    }

    fun open(context: Context) = all(context).filter { !it.done }

    /** Nach einer Änderung: den Stand für den Installer nachführen, damit er nichts doppelt vorschlägt. */
    fun changed(context: Context, key: String) {
        // Beim Ändern gilt die Funktion als eingerichtet, außer ihre Werte sagen, dass sie aus ist
        val valued = setOf("airplay", "homeassistant", "musikplayer", "receiverauto", "handyapp")
        val done = key !in valued || all(context).firstOrNull { it.key == key }?.done == true
        write(context) { if (done) it + key else it - key }
    }

    fun markDone(context: Context, keys: List<String>) = write(context) { it + keys }

    // ---------- installer-stand.txt (installer/launcher-schnittstelle/SCHNITTSTELLE.md) ----------

    private fun file(context: Context) = File(context.getExternalFilesDir(null), "installer-stand.txt")
    private var cached: Pair<Long, Set<String>>? = null

    private fun stand(context: Context): Set<String>? {
        val f = file(context)
        val at = f.lastModified()
        if (at == 0L) return null
        cached?.let { if (it.first == at) return it.second }
        val line = runCatching { f.readLines() }.getOrNull()?.firstOrNull { it.startsWith("funktionen=") } ?: return null
        return line.removePrefix("funktionen=").split(' ').filter { it.isNotBlank() }.toSet().also { cached = at to it }
    }

    /** Fehlt die Datei, bleibt das so: dann gilt für den Installer alles bis zur installierten Version als eingerichtet. */
    private fun write(context: Context, change: (Set<String>) -> Set<String>) {
        val old = stand(context) ?: return
        val new = change(old)
        if (new == old) return
        // Die Datei gehört dem Installer (adb), ersetzen geht, hineinschreiben nicht immer
        runCatching { file(context).let { it.delete(); it.writeText("funktionen=" + new.joinToString(" ") + "\n") } }
            .onFailure { android.util.Log.w("JellydroidUpdate", "installer-stand.txt", it) }
        cached = null
    }

    // ---------- Jellydroid App ----------

    /** Ohne die Kopplung selbst: die ist mit der App schon erledigt. */
    fun json(context: Context): JSONArray = JSONArray(all(context).filter { it.key != "handyapp" }.map { f ->
        JSONObject().put("key", f.key).put("name", f.name).put("done", f.done).put("fields", JSONArray(f.fields.map { x ->
            val o = JSONObject().put("id", x.id).put("label", x.label)
            when (x) {
                is Field.Toggle -> o.put("type", "toggle").put("value", x.on)
                is Field.Choice -> o.put("type", "choice").put("value", x.current)
                    .put("options", JSONArray(x.options.map { (id, l) -> JSONObject().put("id", id).put("label", l) }))
                is Field.Text -> o.put("type", "text").put("value", x.value)
                is Field.Login -> o.put("type", "login")
                is Field.OnTv -> o.put("type", "tv")
            }
        }))
    })

    /** false = Feld oder Wert gibt es nicht. */
    fun set(context: Context, key: String, field: String, value: Any?): Boolean {
        when (val x = all(context).firstOrNull { it.key == key }?.fields?.firstOrNull { it.id == field }) {
            is Field.Toggle -> x.set(value as? Boolean ?: return false)
            is Field.Choice -> x.set((value as? String)?.takeIf { v -> x.options.any { it.first == v } } ?: return false)
            is Field.Text -> x.set(value as? String ?: return false)
            else -> return false
        }
        changed(context, key)
        return true
    }
}
